/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * SPD Koop
 * Copyright (C) 2026 ceddie
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.coop.net;

import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopInput;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopRules;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopOverlay;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopState;
import com.shatteredpixel.shatteredpixeldungeon.coop.EarlyChoice;
import com.shatteredpixel.shatteredpixeldungeon.coop.NewGameSetup;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopUI;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.coop.TurnTimer;
import com.shatteredpixel.shatteredpixeldungeon.coop.bot.BotPartner;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.StateTree;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * The host side of an online game: runs the game, sends states and prompts, applies the clients' intents (4.1).
 *
 * Every hero but the first belongs to a Player: somebody with a device of their own, or a bot.
 */
public class NetHost {

	/** Somebody who plays a hero other than the one of this device. */
	public static class Player {

		//the number of their hero
		private volatile int seat;
		public final boolean bot;

		//null while they aren't connected
		private volatile NetSession.Channel channel;
		//tells the player's device from all others, a player who connects again gets their hero back
		private String token = "";
		//chosen in the lobby, -1 if none yet
		private int heroClass = -1;

		//the connection is lost: states, logs and prompts aren't queued until it is back
		private volatile boolean away = false;
		private long awaySince = 0;
		//their choice for long walks (CoopRules.fastForward)
		private volatile boolean fastForward = false;

		private int lastIntent = 0;
		private int[] sentPlans = null;
		//what they were told last about the new game, null nothing yet
		private String sentSetup = null;

		private Player( int seat, boolean bot ){
			this.seat = seat;
			this.bot = bot;
		}

		public int seat(){
			return seat;
		}

		//the class chosen in the lobby, null if none yet
		public HeroClass heroClass(){
			return heroClass < 0 ? null : HeroClass.values()[heroClass];
		}

		public Hero hero(){
			return Party.get(seat);
		}

		//chat and signs, each for itself: many at once, then two a second, so that nobody can flood the others.
		//Nobody writes that fast by hand
		private static final int AT_ONCE = 20;
		private final long[] usedUntil = new long[2];

		private boolean maySend( boolean chat ){
			long now = System.currentTimeMillis();
			int i = chat ? 0 : 1;
			usedUntil[i] = Math.max(usedUntil[i], now);
			if (usedUntil[i] - now >= AT_ONCE * 500L) return false;
			usedUntil[i] += 500;
			return true;
		}

		//can be told something right now
		public boolean here(){
			return channel != null && !away;
		}

		private void send( Bundle b ){
			NetSession.Channel c = channel;
			if (c != null) c.send(b);
		}
	}

	//by the number of the hero, null: a seat nobody has taken. The first hero is always the one of this device.
	//Replaced as a whole, the actor thread and the network thread read it too
	private static volatile Player[] players = new Player[Party.MAX_HEROES];

	private static synchronized void seat( int seat, Player p ){
		Player[] next = players.clone();
		next[seat] = p;
		if (p != null) p.seat = seat;
		players = next;
		watchSeats();
	}

	public static Player player( int seat ){
		Player[] all = players;
		return seat > 0 && seat < all.length ? all[seat] : null;
	}

	private static Player player( Hero hero ){
		return player(Party.indexOf(hero));
	}

	private static Player player( NetSession.Channel channel ){
		for (Player p : players) if (p != null && p.channel == channel && channel != null) return p;
		return null;
	}

	//everybody with a seat, bots too
	public static ArrayList<Player> players(){
		ArrayList<Player> result = new ArrayList<>();
		for (Player p : players) if (p != null) result.add(p);
		return result;
	}

	/** True if a bot plays this hero. */
	public static boolean isBot( Hero hero ){
		if (!Net.isHost()) return false;
		Player p = player(hero);
		return p != null && p.bot;
	}

	/** The choice of this hero's player for long walks. */
	public static boolean fastForward( Hero hero ){
		Player p = player(hero);
		return p != null && p.fastForward;
	}

	/** True if somebody with another device is connected. */
	public static boolean anybodyHere(){
		for (Player p : players) if (p != null && p.channel != null) return true;
		return false;
	}

	//somebody sees this game right now
	public static boolean anybodyWatching(){
		if (!inGame()) return false;
		for (Player p : players) if (p != null && p.here()) return true;
		return false;
	}

	/** Lobby: everybody who has joined has chosen a hero, and there is at least one other player. */
	public static boolean everybodyChose(){
		int count = 0;
		for (Player p : players){
			if (p == null) continue;
			if (p.heroClass < 0 || !p.bot && !p.here()) return false;
			count++;
		}
		return count > 0;
	}

	//seats which can still be taken
	private static int seats(){
		return inGame() ? Math.max(1, Party.size()) : Party.MAX_HEROES;
	}

	public static boolean full(){
		Player[] all = players;
		for (int i = 1; i < seats(); i++) if (all[i] == null) return false;
		return true;
	}

	//nobody else is expected once every seat has its player: the public address needn't be kept alive then
	private static void watchSeats(){
		NetLink link = NetSession.link();
		if (link == null) return;
		boolean complete = true;
		Player[] all = players;
		for (int i = 1; i < seats(); i++) if (all[i] == null || all[i].bot || all[i].channel == null) complete = false;
		link.setComplete(complete);
	}

	//to everybody who is connected
	private static void sendAll( Bundle b ){
		for (Player p : players) if (p != null && p.here()) p.send(b);
	}

	private static void sendOthers( Player but, Bundle b ){
		for (Player p : players) if (p != null && p != but && p.here()) p.send(b);
	}

	/** The clocks of the players who have to choose (TurnTimer). */
	public static void tellClock( Bundle b ){
		if (!bot) sendAll(b);
	}

	/** True if the player of this hero is connected right now. */
	public static boolean isHere( Hero hero ){
		Player p = player(hero);
		return p != null && p.here();
	}

	/** Seconds until something shown to this player can come back as an answer. */
	public static float travelTime( Hero hero ){
		Player p = player(hero);
		NetSession.Channel c = p == null ? null : p.channel;
		return c == null ? 0 : 0.15f + Math.max(0, Math.min(1500, c.rtt())) / 1000f;
	}

	/** True if the game has asked the player of this hero something and they haven't answered yet. */
	public static boolean hasPrompt( Hero hero ){
		synchronized (NetHost.class) {
			for (Prompt p : prompts.values()) if (p.hero == hero) return true;
		}
		return false;
	}

	/** To the player of a hero. */
	public static void send( Hero hero, Bundle b ){
		Player p = player(hero);
		if (p != null) p.send(b);
	}

	/** Chat and signs of a player on this device. */
	static void tell( Bundle b, int player ){
		b.put("from", player);
		sendAll(b);
	}

	static void sendEvent( Bundle b ){
		for (Player p : players){
			if (p == null || !p.here()) continue;
			NetSession.Channel c = p.channel;
			if (c == null) continue;
			//the state the event follows, the client ignores events of states it has already replaced
			b.put("s", c.states.lastSentSeq());
			c.sendEvent(b);
		}
	}

	//the other players see what the host has chosen for the new game: difficulty, packs, rules and challenges
	public static void sendSetup(){
		if (inGame()) return;
		Bundle b = null;
		String text = null;
		for (Player p : players){
			if (p == null) continue;
			if (b == null){
				b = NewGameSetup.offered();
				text = b.toString();
			}
			//the class of a pack which is off now can't be played anymore, the player chooses again
			if (p.heroClass >= 0 && !PackClasses.available(p.heroClass())){
				p.heroClass = p.bot ? HeroClass.WARRIOR.ordinal() : -1;
				tellParty();
			}
			if (!p.here() || text.equals(p.sentSetup)) continue;
			p.sentSetup = text;
			Bundle m = NetSession.message("setup");
			m.put("s", b);
			p.send(m);
		}
	}

	//who is in the lobby with which hero: -2 an empty seat, -1 not chosen yet
	public static int[] party(){
		int[] result = new int[Party.MAX_HEROES];
		for (int i = 0; i < result.length; i++){
			Player p = player(i);
			result[i] = i == 0 ? HeroSelectScene.chosen() : p == null ? -2 : p.heroClass;
		}
		return result;
	}

	//seats of bots, for the lobby
	public static boolean[] partyBots(){
		boolean[] result = new boolean[Party.MAX_HEROES];
		for (Player p : players()) result[p.seat] = p.bot;
		return result;
	}

	public static void tellParty(){
		if (inGame()) return;
		Bundle b = NetSession.message("party");
		b.put("c", party());
		b.put("b", partyBots());
		sendAll(b);
	}

	/** Lobby: a bot takes the first free seat. */
	public static void addBot( HeroClass cl ){
		Player[] all = players;
		for (int i = 1; i < all.length; i++){
			if (all[i] != null) continue;
			Player p = new Player(i, true);
			p.heroClass = cl.ordinal();
			seat(i, p);
			tellParty();
			return;
		}
	}

	/** Lobby: the bot plays another hero. */
	public static void setBotClass( Player p, HeroClass cl ){
		if (player(p.seat) != p || !p.bot) return;
		p.heroClass = cl.ordinal();
		tellParty();
	}

	/** Lobby: takes a bot, or a player who isn't wanted, out of the game. */
	public static void remove( Player p ){
		if (player(p.seat) != p) return;
		if (p.channel != null){
			Bundle r = NetSession.message("reject");
			r.put("reason", NetLink.REASON_FULL);
			p.send(r);
			p.channel.dismiss();
			p.channel = null;
		}
		seat(p.seat, null);
		tellParty();
	}

	/** The game begins with everybody who is here now: no seat between two players stays empty. Their heroes' classes. */
	public static ArrayList<HeroClass> closeRanks(){
		ArrayList<HeroClass> classes = new ArrayList<>();
		Player[] next = new Player[Party.MAX_HEROES];
		for (Player p : players()){
			classes.add(p.heroClass());
			p.seat = classes.size();
			next[p.seat] = p;
		}
		players = next;
		return classes;
	}

	private static final String BOT = "bot";

	/**
	 * A game is shown on this device, a new one or a saved one: who plays which hero? Everybody gets the hero they
	 * had before in this game, the others take what is left.
	 */
	public static void onGameShown(){
		gameEnded = false;
		if (!Net.isHost() || !Party.isCoop()) return;
		int size = Party.size();
		String[] owners = CoopState.owners(size);
		Player[] next = new Player[Party.MAX_HEROES];
		ArrayList<Player> rest = new ArrayList<>();
		for (Player p : players()){
			int seat = 0;
			for (int i = 1; i < size; i++) if (!p.bot && next[i] == null && !p.token.isEmpty() && p.token.equals(owners[i])) seat = i;
			if (seat > 0) next[seat] = p;
			else rest.add(p);
		}
		for (Player p : rest){
			int seat = 0;
			//a hero without an owner, or else one whose owner isn't here
			for (int i = size - 1; i > 0; i--) if (next[i] == null) seat = i;
			for (int i = size - 1; i > 0; i--) if (next[i] == null && (p.bot ? BOT : "").equals(owners[i])) seat = i;
			if (seat > 0) next[seat] = p;
			else if (!p.bot) reject(p.channel, NetLink.REASON_FULL);
		}
		for (int i = 1; i < size; i++){
			if (next[i] == null && (bot || BOT.equals(owners[i]))) next[i] = new Player(i, true);
			if (next[i] == null) continue;
			next[i].seat = i;
			owners[i] = next[i].bot ? BOT : next[i].token;
		}
		players = next;
		watchSeats();
		for (Player p : players()) tellSeat(p);
	}

	private static void tellSeat( Player p ){
		if (p.bot) return;
		Bundle b = NetSession.message("seat");
		b.put("hero", p.seat);
		p.send(b);
	}

	private static void reject( NetSession.Channel channel, int reason ){
		if (channel == null) return;
		Bundle r = NetSession.message("reject");
		r.put("reason", reason);
		channel.send(r);
		channel.dismiss();
	}

	//true once a game was running during this session
	public static boolean gameStarted = false;
	//false if the port couldn't be opened
	public static boolean listening = false;

	//set when the state changed and should be sent
	private static volatile boolean dirty = false;
	//the marks of the heroes' actions go to the clients as soon as they change, a state can be far off:
	//it is only captured while the game waits, and not at all for a goal set in the partner's turn.
	//The version keeps a state which was captured earlier from replacing a newer mark
	private static volatile int plansVersion = 0;
	//increased whenever a hero starts waiting for input, intents must name the current turn (docs/networking.md, 2.5)
	private static volatile int turn = 0;
	private static int lastDepth = -1, lastBranch = -1;
	private static long lastCapture = 0;
	private static final Object captureLock = new Object();

	private static float windowCheck = 0;

	private static int nextPromptId = 1;
	private static final LinkedHashMap<Integer, Prompt> prompts = new LinkedHashMap<>();

	private static WndOptions lostWindow;
	private static String lostNames = "";
	private static long noPartnerSince = 0;

	private static abstract class Prompt {
		Hero hero;
		abstract Bundle encode( int id );
	}

	private static class CellPrompt extends Prompt {
		CellSelector.Listener listener;
		@Override
		Bundle encode( int id ) {
			Bundle b = NetSession.message("pcell");
			b.put("id", id);
			String text = listener.prompt();
			b.put("text", text == null ? "" : text);
			return b;
		}
	}

	private static class ItemPrompt extends Prompt {
		WndBag.ItemSelector selector;
		@Override
		Bundle encode( int id ) {
			Bundle b = NetSession.message("pitem");
			b.put("id", id);
			String text = selector.textPrompt();
			b.put("text", text == null ? "" : text);
			ArrayList<Integer> ids = new ArrayList<>();
			for (Item i : hero.belongings){
				if (selector.itemSelectable(i)) ids.add(i.itemId());
			}
			int[] arr = new int[ids.size()];
			for (int i = 0; i < arr.length; i++) arr[i] = ids.get(i);
			b.put("ids", arr);
			return b;
		}
	}

	private static class WindowPrompt extends Prompt {
		Window wnd;
		String last = "";
		WindowCodec.Result shown;
		//how far the player has scrolled the lists of the window
		final HashMap<ScrollPane, Float> scrolls = new HashMap<>();
		@Override
		Bundle encode( int id ) {
			WindowCodec.Result r = WindowCodec.encode(wnd, scrolls);
			shown = r;
			last = r.bundle.toString();
			Bundle b = NetSession.message("pwnd");
			b.put("id", id);
			b.put("wnd", r.bundle);
			return b;
		}
	}

	//a text the player types on their own device
	private static class TextPrompt extends Prompt {
		WndTextInput wnd;
		@Override
		Bundle encode( int id ) {
			Bundle b = NetSession.message("ptext");
			b.put("id", id);
			b.put("wnd", wnd.spec());
			return b;
		}
	}

	//what the game asks somebody who isn't on this device: a player over the network, or a bot
	private static final PlayerPrompt REMOTE = new PlayerPrompt() {
		@Override
		public void selectCell( Hero who, CellSelector.Listener listener ) {
			if (isBot(who)){
				BotPartner.PROMPT.selectCell(who, listener);
				return;
			}
			CellPrompt p = new CellPrompt();
			p.hero = who;
			p.listener = listener;
			addPrompt(p);
		}

		@Override
		public void selectItem( Hero who, WndBag.ItemSelector selector ) {
			if (isBot(who)){
				BotPartner.PROMPT.selectItem(who, selector);
				return;
			}
			ItemPrompt p = new ItemPrompt();
			p.hero = who;
			p.selector = selector;
			addPrompt(p);
		}

		@Override
		public void show( final Hero who, final Window wnd ) {
			if (isBot(who)){
				BotPartner.PROMPT.show(who, wnd);
				return;
			}
			//the window is never shown here, it only exists to run its logic
			wnd.active = false;
			Camera.remove(wnd.camera);
			KeyEvent.removeKeyListener(wnd);
			if (wnd instanceof WndTextInput && ((WndTextInput) wnd).spec() != null){
				TextPrompt t = new TextPrompt();
				t.hero = who;
				t.wnd = (WndTextInput) wnd;
				addPrompt(t);
				return;
			}
			WindowPrompt p = new WindowPrompt();
			p.hero = who;
			p.wnd = wnd;
			addPrompt(p);
		}
	};

	private static synchronized void addPrompt( final Prompt p ){
		final int id = nextPromptId++;
		//prompts are encoded and sent on the render thread, like windows would be shown
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				synchronized (NetHost.class) {
					prompts.put(id, p);
				}
				//the state the prompt refers to goes first, the reliable channel keeps the order.
				//While the player is away, the prompt waits and is sent when they are back.
				Player player = player(p.hero);
				if (player != null && player.here()){
					captureIfIdle();
					player.send(p.encode(id));
				}
			}
		});
	}

	//all other players are bots of this device (BotPartner): the game runs as for an online game, but without a network
	public static boolean bot = false;

	public static void startBot(){
		if (Net.isOnline()) Net.stopAll();
		reset();
		bot = true;
		PlayerPrompts.install();
		PlayerPrompts.setRemote(REMOTE);
	}

	private static void reset(){
		Net.mode = Net.Mode.HOST;
		Net.localHeroIndex = 0;
		players = new Player[Party.MAX_HEROES];
		BotPartner.reset();
		gameStarted = false;
		lostWindow = null;
		choice = -1;
		synchronized (NetHost.class) {
			prompts.clear();
		}
	}

	public static void start( int port ){
		reset();
		bot = false;
		PlayerPrompts.install();
		PlayerPrompts.setRemote(REMOTE);
		NetEvents.install();
		NetSession.setHandler(new NetSession.Handler() {
			@Override
			public void onMessage( NetSession.Channel from, Bundle msg ) {
				NetHost.onMessage(from, msg);
			}

			@Override
			public void onState( StateSync.Update update ) {
				//the host never receives states
			}
		});
		listening = NetSession.host(port);
	}

	//ends the online game, everything which was waiting for the other players is shown here instead
	public static void stop(){
		//stopped on purpose, there is nothing to host again
		SPDSettings.coopHostSlot(-1);
		NetSession.send(NetSession.message("bye"));
		NetSession.close();
		Net.mode = Net.Mode.NONE;
		bot = false;
		players = new Player[Party.MAX_HEROES];
		PlayerPrompts.setRemote(null);
		listening = false;
		resolvePromptsLocally();
	}

	//the invite with all current addresses of this device, null if not hosting
	public static CoopInvite invite(){
		NetLink link = NetSession.link();
		if (link == null || !link.isHost()) return null;
		//the brokers the host is really on, even if the player changed the list since hosting started
		return CoopInvite.host(link.candidates(), link.relayUrls());
	}

	//true once the public address is known (or can't be found), so the invite is complete
	public static boolean inviteReady(){
		NetLink link = NetSession.link();
		return link != null && link.publicCandidate() != null;
	}

	//makes all shared invites useless and starts hosting again with a new one
	public static void renewInvite(){
		CoopInvite.renewHostKey();
		if (Net.isHost()){
			stop();
			start(Net.DEFAULT_PORT);
		}
	}

	//the client couldn't reach us and sent its addresses back, both sides now open their NATs
	public static boolean receiveAnswer( String text ){
		NetLink link = NetSession.link();
		if (link == null || !link.isHost()) return false;
		ArrayList<String> candidates = link.invite().decodeAnswer(text);
		if (candidates == null || candidates.isEmpty()) return false;
		Net.debug("punching towards " + candidates);
		link.punch(candidates);
		return true;
	}

	private static void resolvePromptsLocally(){
		ArrayList<Prompt> open;
		synchronized (NetHost.class) {
			open = new ArrayList<>(prompts.values());
			prompts.clear();
		}
		for (Prompt p : open){
			if (p instanceof CellPrompt){
				GameScene.selectCellLocal(((CellPrompt) p).listener);
			} else if (p instanceof ItemPrompt){
				GameScene.selectItemLocal(((ItemPrompt) p).selector);
			} else if (p instanceof WindowPrompt){
				Window w = ((WindowPrompt) p).wnd;
				if (w.isDestroyed()) continue;
				w.active = true;
				Camera.add(w.camera);
				KeyEvent.addKeyListener(w);
				GameScene.showLocal(w);
			} else if (p instanceof TextPrompt){
				((TextPrompt) p).wnd.hide();
			}
		}
	}

	public static boolean inGame(){
		return !gameEnded && Party.inRun() && ShatteredPixelDungeon.scene() instanceof GameScene;
	}

	//after a game over the scene still shows the run: a client joining then waits in the lobby
	//until the host has loaded the last save or started a new game (GameScene.create)
	public static boolean gameEnded = false;

	//what the host chose in the hosting window: -1 nothing yet, 0 a new game, 1 continue a saved one
	public static int choice = -1;

	//player 2 learns whether a saved game is continued (heroes fixed) or a new one started
	public static void tellContinuing( boolean continuing ){
		choice = continuing ? 1 : 0;
		Bundle b = NetSession.message("cont");
		b.put("on", continuing);
		sendAll(b);
	}

	/**
	 * The seat for somebody who says hello: the one they had before, else a free one, else the hero of somebody
	 * who is gone, else the hero of a bot. Null if the game is full.
	 */
	private static Player welcome( String token ){
		for (Player p : players) if (p != null && !p.bot && p.token.equals(token)) return p;

		boolean game = inGame();
		int size = seats();
		String[] owners = game ? CoopState.owners(size) : null;
		Player[] all = players;
		int seat = 0;
		for (int i = size - 1; i > 0; i--) if (all[i] != null && all[i].bot) seat = i;
		for (int i = size - 1; i > 0; i--) if (game && all[i] != null && !all[i].bot && all[i].channel == null) seat = i;
		for (int i = size - 1; i > 0; i--) if (all[i] == null) seat = i;
		for (int i = size - 1; i > 0; i--) if (game && all[i] == null && owners[i].isEmpty()) seat = i;
		for (int i = size - 1; i > 0; i--) if (game && owners[i].equals(token) && (all[i] == null || all[i].channel == null)) seat = i;
		//in the lobby a bot stays where the host has put it
		if (seat == 0 || !game && all[seat] != null) return null;

		Player p = new Player(seat, false);
		p.token = token;
		seat(seat, p);
		if (game) owners[seat] = token;
		return p;
	}

	private static void onMessage( NetSession.Channel from, Bundle m ){
		String type = m.getString(NetSession.TYPE);
		if ("hello".equals(type)){
			hello(from, m);
			return;
		}
		//a new session which hasn't said hello yet, or one which was replaced
		Player p = player(from);
		if (p == null) return;
		switch (type){
			case "lobby":
				int cls = m.getInt("cls");
				p.heroClass = cls >= 0 && cls < HeroClass.values().length
						&& PackClasses.available(HeroClass.values()[cls]) ? cls : -1;
				tellParty();
				break;
			case "ff":
				p.fastForward = m.getBoolean("on");
				break;
			case "resync":
				//the client's copy of the state is broken, it gets the whole state again
				if (m.contains("land")) PlayerPrompts.setLandscape(p.seat, m.getBoolean("land"));
				from.states.requestKeyframe();
				dirty = true;
				captureIfIdle();
				//a rebuilt scene also lost the windows which wait for the client
				if (m.getBoolean("scene")) resendPrompts(p);
				break;
			case "intent":
				handleIntent(p, m.getBundle("i"));
				break;
			case "answer":
				handleAnswer(p, m);
				afterRemoteInput();
				break;
			case "chat": case "ping": case "bag":
				//everybody else hears it from here, only what belongs to it is passed on
				if (!"bag".equals(type) && !p.maySend("chat".equals(type))) break;
				Bundle said = NetSession.message(type);
				said.put("from", p.seat);
				if ("chat".equals(type)) said.put("text", NetChat.clean(m.getString("text")));
				else if ("ping".equals(type)) said.put("cell", m.getInt("cell"));
				else said.put("open", m.getBoolean("open"));
				sendOthers(p, said);
				NetChat.receive(said);
				break;
			case NetSession.DEGRADED:
				if (inGame() && !NetSession.newerStateWaiting(from)) GLog.w(CoopUI.systemLog(Messages.get(NetHost.class, "degraded", CoopUI.logName(p.seat))));
				break;
			case NetSession.RESTORED:
				if (inGame() && !NetSession.newerStateWaiting(from)) GLog.p(CoopUI.systemLog(Messages.get(NetHost.class, "restored", CoopUI.logName(p.seat))));
				if (p.away) back(p);
				break;
			case "bye":
			case NetSession.DISCONNECTED:
				boolean left = "bye".equals(type) || m.getInt("reason") == NetLink.REASON_LEFT || m.getBoolean("closed");
				lost(p, left);
				break;
		}
	}

	private static void hello( NetSession.Channel from, Bundle m ){
		if (m.getInt("version") != Game.versionCode){
			reject(from, NetLink.REASON_VERSION);
			return;
		}
		String token = m.getString("token");
		Player p = token.isEmpty() || token.length() > 64 ? null : welcome(token);
		if (p == null){
			reject(from, NetLink.REASON_FULL);
			return;
		}
		if (p.channel != null && p.channel != from) p.channel.drop();
		boolean again = p.awaySince > 0;
		p.channel = from;
		p.away = false;
		p.awaySince = 0;
		p.lastIntent = 0;
		p.sentSetup = null;
		p.sentPlans = null;
		watchSeats();
		NetBag.reset(p.seat);
		PlayerPrompts.setLandscape(p.seat, m.getBoolean("land"));

		Bundle w = NetSession.message("welcome");
		w.put("hero", p.seat);
		w.put("ingame", inGame());
		p.send(w);
		if (!inGame()){
			//joined before the game: they wait for the host's choice, or learn it right away
			if (choice >= 0){
				Bundle b = NetSession.message("cont");
				b.put("on", choice == 1);
				p.send(b);
			}
			tellParty();
		}
		//the host must not miss it, maybe they are still in the messenger
		CoopUI.announce(Messages.get(NetHost.class, inGame() && again ? "player_back" : "player_joined", CoopUI.name(p.seat)), CoopUI.logColor(p.seat));
		Game.platform.setOnlineSession(true, Messages.get(Net.class, "service_title"),
				Messages.get(NetHost.class, "service_connected"));
		if (inGame()){
			//the player gets the current state and everything which is waiting for them
			GLog.p(CoopUI.systemLog(Messages.get(NetHost.class, again ? "reconnected" : "player_joined", CoopUI.logName(p.seat))));
			back(p);
		}
	}

	//nothing was sent while the player was away, they get everything again
	private static void back( Player p ){
		p.away = false;
		p.awaySince = 0;
		checkLostWindow();
		if (p.channel == null) return;
		p.channel.states.requestKeyframe();
		p.sentPlans = null;
		dirty = true;
		captureIfIdle();
		resendPrompts(p);
	}

	//the connection to a player broke, left: on purpose, or it can't come back by itself
	private static void lost( Player p, boolean left ){
		if (left) p.channel = null;
		p.away = true;
		if (p.awaySince == 0) p.awaySince = System.currentTimeMillis();
		NetBag.reset(p.seat);
		watchSeats();
		dirty = true;
		if (inGame()){
			if (left) GLog.w(CoopUI.systemLog(Messages.get(NetHost.class, "left", CoopUI.logName(p.seat))));
			showLostWindow();
		} else if (left){
			//the seat is free for somebody else
			seat(p.seat, null);
			tellParty();
		}
	}

	//applies an intent of a client, if it belongs to the current turn, and always answers it
	private static void handleIntent( Player p, Bundle intent ){
		int iid = intent.getInt(CoopInput.IID);
		//a copy of an intent which was already handled
		if (iid != 0 && iid <= p.lastIntent) return;
		if (iid != 0) p.lastIntent = iid;

		Hero h = p.hero();
		boolean takesTurn = CoopInput.takesTurn(intent.getString(CoopInput.TYPE));
		boolean ok = inGame() && h != null;
		boolean asked = Actor.currentActor() == h && h != null && h.ready && Actor.threadWaiting();
		//chosen before the game asked this hero, maybe it does by now
		boolean early = ok && takesTurn && !asked && intent.getBoolean(CoopInput.EARLY);
		if (early){
			ok = EarlyChoice.open(h) && CoopInput.valid(h, intent);
			if (ok) EarlyChoice.choose(h, intent);
		} else if (ok && takesTurn && intent.getBoolean(CoopInput.EARLY)){
			//(everybody with their turn at the same time may have been asked in between)
			ok = turn - intent.getInt(CoopInput.TURN) < Math.max(2, Party.size());
		} else if (ok && takesTurn){
			ok = intent.getInt(CoopInput.TURN) == turn && Actor.currentActor() == h && h.ready && Actor.threadWaiting();
		}
		//the time to think was over while the choice was on its way: not lost, it is for the next turn
		boolean late = !ok && takesTurn && inGame() && h != null && (TurnTimer.justOver(h) || TurnTimer.mode() != TurnTimer.Mode.OFF && turn - intent.getInt(CoopInput.TURN) <= 1)
				&& CoopInput.valid(h, intent);
		if (late){
			EarlyChoice.late(h, intent);
			ok = early = true;
		}
		int promptsBefore;
		synchronized (NetHost.class){ promptsBefore = nextPromptId; }
		if (ok && !early){
			PlayerPrompts.beginIntent(h);
			try {
				CoopInput.applyRemote(h, intent);
			} finally {
				PlayerPrompts.endIntent();
			}
			afterRemoteInput();
		} else if (!ok){
			Net.debug("intent " + iid + " rejected, turn " + intent.getInt(CoopInput.TURN) + " is " + turn);
		}

		if (iid != 0){
			Bundle r = NetSession.message("ir");
			r.put("iid", iid);
			r.put("ok", ok);
			//true if the hero still waits for input, e.g. because the target couldn't be reached
			r.put("again", h != null && Actor.currentActor() == h && h.ready);
			r.put("turn", turn);
			//the points the hero really has now, the client shows nothing before
			if (ok && CoopInput.T_TALENT.equals(intent.getString(CoopInput.TYPE))){
				r.put("points", h.pointsInTalent(intent.getEnum(CoopInput.TALENT, Talent.class)));
			}
			//the intent opened a prompt (e.g. the target of a wand), which follows this answer
			synchronized (NetHost.class){ r.put("prompt", nextPromptId != promptsBefore); }
			captureIfIdle();
			sendPlans();
			p.send(r);
		}
	}

	private static void resendPrompts( Player p ){
		ArrayList<Map.Entry<Integer, Prompt>> open;
		synchronized (NetHost.class) {
			open = new ArrayList<>(prompts.entrySet());
		}
		for (Map.Entry<Integer, Prompt> e : open){
			if (e.getValue().hero == p.hero()) p.send(e.getValue().encode(e.getKey()));
		}
	}

	//no text field of the game takes more
	private static final int MAX_TEXT = 2000;

	private static void handleAnswer( Player player, Bundle m ){
		int id = m.getInt("id");
		Prompt p;
		synchronized (NetHost.class) {
			p = prompts.get(id);
			if (p == null || p.hero != player.hero()) return;
			if (!(p instanceof WindowPrompt)) prompts.remove(id);
		}
		PlayerPrompts.beginIntent(p.hero);
		try {
			if (p instanceof CellPrompt){
				((CellPrompt) p).listener.onSelect(m.contains("cell") ? m.getInt("cell") : null);
			} else if (p instanceof ItemPrompt){
				ItemPrompt ip = (ItemPrompt) p;
				Item item = m.contains("item") ? CoopInput.findItem(p.hero, m.getInt("item")) : null;
				if (item != null && !ip.selector.itemSelectable(item)) item = null;
				ip.selector.onSelect(item);
			} else if (p instanceof TextPrompt){
				WndTextInput input = ((TextPrompt) p).wnd;
				String text = m.contains("text") ? m.getString("text") : "";
				input.onSelect(m.getBoolean("yes"), text.length() > MAX_TEXT ? text.substring(0, MAX_TEXT) : text);
				input.hide();
			} else {
				WindowPrompt wp = (WindowPrompt) p;
				if (!wp.wnd.isDestroyed()) windowInput(wp, m);
			}
		} finally {
			PlayerPrompts.endIntent();
		}
	}

	//what the player did with a window on their device
	private static void windowInput( WindowPrompt wp, Bundle m ){
		WindowCodec.Result shown = wp.shown;
		if (shown == null) return;
		float[] scrolls = m.contains("sc") ? m.getFloatArray("sc") : new float[0];
		for (int i = 0; i < scrolls.length && i < shown.panes.size(); i++){
			ScrollPane pane = shown.panes.get(i);
			pane.scrollTo(0, scrolls[i]);
			wp.scrolls.put(pane, pane.content().camera.scroll.y);
		}

		int[] v = m.contains("v") ? m.getIntArray("v") : new int[0];
		int index = v.length > 0 ? v[0] : -1;
		switch (m.getString("do")){
			case "btn": case "hold":
				if (index < 0 || index >= shown.buttons.size() || !shown.buttons.get(index).active) return;
				if ("btn".equals(m.getString("do"))) shown.buttons.get(index).remoteClick();
				else shown.buttons.get(index).remoteLongClick();
				break;
			case "tap":
				if (index < 0 || index >= shown.panes.size() || v.length < 3) return;
				shown.panes.get(index).onClick(v[1] / 10f, v[2] / 10f);
				break;
			case "slide":
				if (index < 0 || index >= shown.sliders.size() || v.length < 2 || !shown.sliders.get(index).active) return;
				shown.sliders.get(index).remoteChange(v[1]);
				break;
			case "area":
				if (index < 0 || index >= shown.areas.size() || !shown.areas.get(index).active) return;
				shown.areas.get(index).remoteClick();
				break;
			case "back":
				wp.wnd.onBackPressed();
				break;
			default:
				break;
		}
	}

	//windows of the other player aren't part of the scene here, but their clocks have to run
	private static void updateWindows(){
		ArrayList<Prompt> open;
		synchronized (NetHost.class) {
			open = new ArrayList<>(prompts.values());
		}
		for (Prompt p : open){
			if (!(p instanceof WindowPrompt) || ((WindowPrompt) p).wnd.isDestroyed()) continue;
			PlayerPrompts.beginIntent(p.hero);
			try {
				((WindowPrompt) p).wnd.update();
			} finally {
				PlayerPrompts.endIntent();
			}
		}
	}

	private static void afterRemoteInput(){
		dirty = true;
		checkWindows();
	}

	//sends changed windows again and tells the client about closed ones
	private static void checkWindows(){
		ArrayList<Map.Entry<Integer, Prompt>> open;
		synchronized (NetHost.class) {
			open = new ArrayList<>(prompts.entrySet());
		}
		for (Map.Entry<Integer, Prompt> e : open){
			if (!(e.getValue() instanceof WindowPrompt)) continue;
			WindowPrompt wp = (WindowPrompt) e.getValue();
			if (wp.wnd.isDestroyed()){
				synchronized (NetHost.class) {
					prompts.remove(e.getKey());
				}
				Bundle b = NetSession.message("pclose");
				b.put("id", e.getKey());
				send(wp.hero, b);
			} else {
				Player p = player(wp.hero);
				if (p == null || !p.here()) continue;
				String before = wp.last;
				Bundle b = wp.encode(e.getKey());
				if (!wp.last.equals(before)) p.send(b);
			}
		}
	}

	//render thread
	private static void sendPlans(){
		if (!anybodyWatching() || !Party.isCoop()) return;
		int[] current = CoopOverlay.plans();
		Bundle b = null;
		for (Player p : players){
			if (p == null || !p.here() || Arrays.equals(current, p.sentPlans)) continue;
			p.sentPlans = current;
			if (b == null){
				b = NetSession.message("plans");
				b.put("p", current);
				b.put("v", ++plansVersion);
			}
			p.send(b);
		}
	}

	//called on the actor thread when a hero starts waiting for input
	public static void onHeroReady( Hero hero ){
		turn++;
		dirty = true;
	}

	public static void markDirty(){
		dirty = true;
	}

	//the hero the game waits for, if the actor thread is really idle. Only then nothing changes the state.
	private static Hero idleHero(){
		Actor cur = Actor.currentActor();
		if (cur instanceof Hero && ((Hero) cur).ready && Actor.threadWaiting()) return (Hero) cur;
		return null;
	}

	//render thread: sends the state right away if the game waits for input
	private static void captureIfIdle(){
		if (!anybodyWatching() || !Party.isCoop()) return;
		Hero waiting = idleHero();
		if (waiting == null) return;
		dirty = false;
		capture(waiting);
	}

	/**
	 * Called on the actor thread between two turns. While the game is busy for a while
	 * (resting, walking, monsters acting), the client gets an intermediate state once per second.
	 */
	public static void betweenActs(){
		CoopRules.applyPendingPlans();
		if (!anybodyWatching() || !Party.isCoop()) return;
		long now = System.currentTimeMillis();
		if (now - lastCapture < 1000) return;
		capture(null);
	}

	private static void capture( Hero waiting ){
		synchronized (captureLock){
			long start = System.nanoTime();
			lastCapture = System.currentTimeMillis();
			try {
				Bundle game = Dungeon.gameBundle();
				//changes every time and means nothing to the client
				game.remove("last_played");
				//nobody's business but the host's
				game.remove(CoopState.OWNERS);
				TreeMap<String, StateTree.Node> m = new TreeMap<>();
				m.put("g", game.toTree());
				m.put("l", Dungeon.levelBundle().toTree());

				Bundle meta = new Bundle();
				meta.put("turn", waiting != null ? turn : -1);
				meta.put("wait", waiting != null ? Party.indexOf(waiting) : -1);
				meta.put("early", waiting != null ? EarlyChoice.openIndices() : new int[0]);
				meta.put("depth", Dungeon.depth);
				meta.put("branch", Dungeon.branch);
				String[] actions = new String[Party.size()];
				for (int i = 0; i < actions.length; i++){
					ActionIndicator.Action a = ActionIndicator.actionOf(Party.get(i));
					actions[i] = a == null ? "" : a.getClass().getName();
				}
				meta.put("actions", actions);
				meta.put("away", awaySeats());
				meta.put("plans", CoopOverlay.plans());
				meta.put("pv", plansVersion);
				//an interrupted walk which can be continued (resume button), it isn't part of the save
				boolean[] resumable = new boolean[Party.size()];
				for (int i = 0; i < resumable.length; i++) resumable[i] = Party.get(i).lastAction != null;
				meta.put("resumable", resumable);

				//what the monsters look like, see CharSprite.pose()
				ArrayList<String> poses = new ArrayList<>();
				for (Mob mob : Dungeon.level.mobs){
					CharSprite s = mob.sprite;
					if (s != null) poses.add(mob.id() + ":" + s.pose() + ":" + (s.flipHorizontal ? 1 : 0));
				}
				meta.put("poses", poses.toArray(new String[0]));

				long built = System.nanoTime();
				boolean levelChanged = Dungeon.depth != lastDepth || Dungeon.branch != lastBranch;
				lastDepth = Dungeon.depth;
				lastBranch = Dungeon.branch;
				StateSync.Snapshot state = new StateSync.Snapshot(StateTree.Obj.of(m), meta);
				for (Player p : players){
					NetSession.Channel c = p == null || !p.here() ? null : p.channel;
					if (c != null) c.states.send(state, levelChanged);
				}
				Net.debug("captured in " + (System.nanoTime() - start) / 1000000 + " ms (bundles " + (built - start) / 1000000 + " ms)" + (waiting == null ? " (busy)" : ""));
			} catch (Exception e){
				//e.g. the state changed while it was read. It is sent again with the next chance.
				dirty = true;
				Net.debug("capture failed: " + e);
				Game.reportException(e);
			}
		}
	}

	//called every frame on the render thread
	//the game is saved every 30 s, so that a crash of the host loses little (normally it is only
	//saved on a new floor or when the app pauses)
	private static final long AUTOSAVE_INTERVAL = 30000;
	private static long lastAutosave = 0;

	private static void autosave(){
		long now = System.currentTimeMillis();
		if (lastAutosave == 0) lastAutosave = now;
		//only while nothing in the game moves: the actor thread waits for a hero
		//(the thread alone is not enough: it counts as waiting for a moment after it was woken up)
		if (now - lastAutosave < AUTOSAVE_INTERVAL || idleHero() == null) return;
		lastAutosave = now;
		try {
			Dungeon.saveAll();
			Net.debug("autosave");
		} catch (Exception e){
			Game.reportException(e);
		}
	}

	public static void update(){
		if (!inGame()) return;
		if (!gameStarted || SPDSettings.coopHostSlot() != GamesInProgress.curSlot){
			//remembered, so that the game can be hosted again after a crash
			SPDSettings.coopHostSlot(GamesInProgress.curSlot);
			SPDSettings.coopHostBot(bot);
		}
		gameStarted = true;
		autosave();
		if (!bot) EarlyChoice.update();
		TurnTimer.update();
		for (Player p : players) if (p != null && p.bot) BotPartner.update(p.hero());
		if (bot) return;

		//the game waits for somebody who isn't connected (e.g. hosted again after a crash): after a while
		//the host gets the choice what to do
		Hero asked = idleHero();
		Player missing = asked == null || !Party.isRemote(asked) ? null : player(asked);
		if (asked != null && Party.isRemote(asked) && (missing == null || !missing.bot && !missing.here())){
			long now = System.currentTimeMillis();
			if (noPartnerSince == 0) noPartnerSince = now;
			else if (now - noPartnerSince > 20000) showLostWindow();
		} else {
			noPartnerSince = 0;
		}
		checkLostWindow();
		if (!anybodyHere()) return;

		updateWindows();
		windowCheck -= Game.elapsed;
		if (windowCheck <= 0){
			windowCheck = 0.25f;
			checkWindows();
		}

		//the state is only sent while the game waits for a hero, so it can't change while it is read
		if (dirty && Party.isCoop()) captureIfIdle();
		sendPlans();
	}

	public static void forwardLog( String text ){
		if (!anybodyWatching()) return;
		Bundle b = NetSession.message("log");
		b.put("text", text);
		sendAll(b);
	}

	//a line of the game log only for the player of this hero
	public static void tell( Hero hero, String text ){
		Player p = player( hero );
		if (p == null || p.bot || p.away || p.channel == null) return;
		Bundle b = NetSession.message("log");
		b.put("text", text);
		p.channel.send(b);
	}

	public static void forwardBadge( Badges.Badge badge ){
		if (!anybodyHere()) return;
		Bundle b = NetSession.message("badge");
		b.put("name", badge.name());
		sendAll(b);
	}

	public static void gameOver(){
		gameOver(false);
	}

	public static void gameOver( boolean won ){
		SPDSettings.coopHostSlot(-1);
		if (!anybodyHere()){
			gameEnded = true;
			return;
		}
		//the clients see the final state first (the reliable channel keeps the order)
		if (inGame() && Party.isCoop()) capture(null);
		gameEnded = true;
		Bundle b = NetSession.message("gameover");
		b.put("won", won);
		//they leave now, that is no lost connection
		for (Player p : players()){
			if (p.bot || p.channel == null) continue;
			p.send(b);
			p.channel.dismiss();
			seat(p.seat, null);
		}
	}

	public static void onPause(){
		sendAll(NetSession.message("pause"));
	}

	public static void onResume(){
		sendAll(NetSession.message("resume"));
	}

	/** The heroes whose players have lost their connection. */
	public static int[] awaySeats(){
		ArrayList<Integer> missing = missing();
		int[] result = new int[missing.size()];
		for (int i = 0; i < result.length; i++) result[i] = missing.get(i);
		return result;
	}

	//the players the game can't go on without right now
	private static ArrayList<Integer> missing(){
		ArrayList<Integer> result = new ArrayList<>();
		for (int i = 1; i < Party.size(); i++){
			Player p = player(i);
			if (p == null || !p.bot && !p.here()) result.add(i);
		}
		return result;
	}

	private static String names( ArrayList<Integer> seats ){
		StringBuilder sb = new StringBuilder();
		for (int i : seats) sb.append(sb.length() > 0 ? ", " : "").append(CoopUI.name(i));
		return sb.toString();
	}

	//the window goes once everybody is back, and names who is still missing
	private static void checkLostWindow(){
		if (lostWindow == null) return;
		ArrayList<Integer> missing = missing();
		if (!missing.isEmpty() && names(missing).equals(lostNames)) return;
		lostWindow.hide();
		lostWindow = null;
		if (!missing.isEmpty()) showLostWindow();
	}

	private static void showLostWindow(){
		if (lostWindow != null) return;
		final ArrayList<Integer> missing = missing();
		if (missing.isEmpty()) return;
		lostNames = names(missing);
		lostWindow = new WndOptions(
				Messages.get(NetHost.class, "lost_title"),
				Messages.get(NetHost.class, missing.size() == 1 ? "lost" : "lost_many", lostNames),
				Messages.get(NetHost.class, "wait"),
				Messages.get(NetHost.class, missing.size() == 1 ? "bot_plays" : "bots_play"),
				Messages.get(NetHost.class, "save_quit")){
			@Override
			protected void onSelect( int index ) {
				lostWindow = null;
				//waiting: asked again after the next 20 s without the player
				noPartnerSince = System.currentTimeMillis();
				if (index == 1){
					for (int seat : missing()) botTakesOver(seat);
				} else if (index == 2){
					//coop fork, online only: no playing on with all heroes on this device. The run is saved,
					//the title screen ends hosting; the host continues it later from "Online-Spiel hosten".
					try {
						Dungeon.saveAll();
					} catch (IOException e) {
						ShatteredPixelDungeon.reportException(e);
					}
					stop();
					ShatteredPixelDungeon.switchNoFade(TitleScene.class);
				}
			}

			@Override
			public void onBackPressed() {
				//a choice is needed
			}
		};
		GameScene.showLocal(lostWindow);
	}

	/** A bot plays the hero of somebody who is gone. They get their hero back as soon as they connect again. */
	private static void botTakesOver( int seat ){
		Player p = player(seat);
		if (p != null && p.here()) return;
		ArrayList<Prompt> open = new ArrayList<>();
		synchronized (NetHost.class) {
			for (Integer id : prompts.keySet().toArray(new Integer[0])){
				if (prompts.get(id).hero == Party.get(seat)) open.add(prompts.remove(id));
			}
		}
		seat(seat, new Player(seat, true));
		GLog.i(CoopUI.systemLog(Messages.get(NetHost.class, "bot_took_over", CoopUI.logName(seat))));
		//what the game has asked the player
		for (Prompt q : open){
			if (q instanceof CellPrompt) REMOTE.selectCell(q.hero, ((CellPrompt) q).listener);
			else if (q instanceof ItemPrompt) REMOTE.selectItem(q.hero, ((ItemPrompt) q).selector);
			else if (q instanceof WindowPrompt) REMOTE.show(q.hero, ((WindowPrompt) q).wnd);
			else if (q instanceof TextPrompt) ((TextPrompt) q).wnd.hide();
		}
	}
}

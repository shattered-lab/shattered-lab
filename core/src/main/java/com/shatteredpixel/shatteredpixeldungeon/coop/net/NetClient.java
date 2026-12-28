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

import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopOverlay;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopInput;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopAlchemy;
import java.util.LinkedHashMap;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopUI;
import com.shatteredpixel.shatteredpixeldungeon.coop.DebugLog;
import com.shatteredpixel.shatteredpixeldungeon.coop.NewGameSetup;
import com.shatteredpixel.shatteredpixeldungeon.coop.TurnTimer;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndNetJoin;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.StateTree;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

/**
 * The client side of an online game: shows the host's game and sends intents (4.1).
 */
public class NetClient {

	public enum State {
		IDLE, CONNECTING, LOBBY, WAITING, IN_GAME, FAILED, REJECTED
	}

	public static State state = State.IDLE;
	//why the host refused the connection (NetLink.REASON_...)
	public static int rejectReason = NetLink.REASON_NONE;
	public static CoopInvite invite;
	public static long connectingSince = 0;

	//the turn of the last state and the hero it waits for (-1 while the host is busy)
	private static int lastTurn = -1;
	private static int lastWait = -2;
	private static int appliedSeq = -1;

	//the intent which still waits for an answer of the host (docs/networking.md, 2.5)
	private static int nextIntent = 1;
	private static int pendingIntent = 0;
	//the pending intent uses an item, which may ask for a target (a wand, a thrown item)
	private static boolean pendingItem = false;
	//since when a prompt of the host is announced but not here yet, 0 if none
	private static long promptAnnounced = 0;
	//a tap made before the announced target prompt arrived, it becomes the answer to the prompt
	private static int heldCell = -1;
	private static long heldAt = 0;

	/**
	 * A tap on the map while the host is about to ask for a target, e.g. a quick tap on an enemy right after the
	 * wand. It would otherwise move the hero, so it is kept for the prompt. Returns true if the tap was kept.
	 */
	public static boolean holdTap( int cell ){
		if (!Net.isClient() || !inGame() || cell < 0) return false;
		if (!(pendingIntent != 0 && pendingItem) && promptAnnounced == 0) return false;
		heldCell = cell;
		heldAt = System.currentTimeMillis();
		return true;
	}

	private static void dropHeldTap(){
		heldCell = -1;
		promptAnnounced = 0;
	}
	private static int pendingTurn = -1;
	private static long pendingSince = 0;
	private static long lastResync = 0;

	//what the heroes are doing according to the last state, see CoopOverlay.plans()
	private static int[] plans;

	//the own hero may choose although the host still asks somebody else (EarlyChoice)
	private static boolean early = false;
	//everybody who may
	private static int[] mayChoose = null;

	//whose connection is lost, see NetHost.awaySeats()
	private static int[] away = null;

	public static boolean isAway( int player ){
		if (away != null) for (int i : away) if (i == player) return true;
		return false;
	}

	public static boolean mayChoose( int player ){
		if (mayChoose != null) for (int i : mayChoose) if (i == player) return true;
		return false;
	}

	public static boolean mayChooseEarly( Hero hero ){
		return early && Party.indexOf( hero ) == Net.localHeroIndex && lastWait != Net.localHeroIndex
				&& pendingIntent == 0 && state == State.IN_GAME && Party.isStanding( hero );
	}

	//true if this hero has chosen already while the host waits for the other one. The marks come after the plans
	public static boolean chosen( int hero ){
		int at = 2 * Party.size() + hero;
		return plans != null && hero >= 0 && at < plans.length && plans[at] == 1 && lastWait != hero;
	}

	//a choice before the own turn: nothing waits for the answer, the host shows the mark as soon as it has it
	public static void submitEarly( Bundle intent ){
		intent.put( CoopInput.EARLY, true );
		submitIntent( intent, false );
	}

	public static int[] plans(){
		//the own goal shows right away, until the host has answered
		if (predictedIntent == 0 || plans == null || 2*Net.localHeroIndex+1 >= plans.length) return plans;
		int[] result = plans.clone();
		result[2*Net.localHeroIndex] = predictedKind;
		result[2*Net.localHeroIndex+1] = predictedCell;
		return result;
	}

	//the mark which comes with a state is older than a mark which was already received separately
	private static int plansVersion = 0;
	private static int predictedIntent = 0;
	private static int predictedKind = CoopOverlay.PLAN_NONE;
	private static int predictedCell = -1;

	private static void predictPlan( int iid, int cell ){
		Hero own = Party.get(Net.localHeroIndex);
		if (own == null || Dungeon.level == null) return;
		Char ch = Actor.findChar(cell);
		predictedIntent = iid;
		predictedCell = cell;
		if (cell == own.pos){
			predictedKind = CoopOverlay.PLAN_NONE;
			predictedCell = -1;
		} else if (ch == null){
			predictedKind = CoopOverlay.PLAN_MOVE;
		} else if (ch.alignment == Char.Alignment.ENEMY){
			predictedKind = CoopOverlay.PLAN_ATTACK;
		} else {
			predictedKind = CoopOverlay.PLAN_INTERACT;
		}
	}

	//true if the own hero's walk was interrupted and can be continued
	private static boolean canResume = false;

	public static boolean canResume(){
		return canResume;
	}

	//the floor whose arrival message was shown last (GameScene), 0 before the first one
	public static int arrivalShownDepth = 0;
	//joined a game which was already running (or is continued): the first floor is a return, not a descent
	public static boolean joinedRunning = false;

	//the host continues a saved game: the heroes are fixed there, there is nothing to choose
	public static volatile boolean hostContinues = false;
	//the host chose a new game: player 2 chooses their hero
	public static volatile boolean hostNewGame = false;

	//index of the hero the host is waiting for, -1 while the host is busy
	public static int currentTurn(){
		return lastWait;
	}

	private static final HashMap<Integer, WndRemote> windows = new HashMap<>();
	private static WndOptions pausedWindow;
	private static WndOptions lostWindow;
	//the connection was lost while the alchemy scene was open
	private static boolean lostInAlchemy;
	//what the window about the lost host says: it left, it is silent, or it doesn't answer a new attempt
	private static String lostText = "";

	public static void join( CoopInvite inv ){
		arrivalShownDepth = 0;
		invite = inv;
		SPDSettings.coopLastInvite(inv.encode());
		Net.mode = Net.Mode.CLIENT;
		Net.localHeroIndex = 1;
		state = State.CONNECTING;
		rejectReason = NetLink.REASON_NONE;
		connectingSince = System.currentTimeMillis();
		lastTurn = -1;
		lastWait = -2;
		early = false;
		appliedSeq = -1;
		pendingIntent = 0;
		lostWindow = null;
		windows.clear();
		answered.clear();
		lostInAlchemy = false;
		NetEvents.install();
		NetSession.setHandler(new NetSession.Handler() {
			@Override
			public void onMessage( NetSession.Channel from, Bundle msg ) {
				NetClient.onMessage(from, msg);
			}

			@Override
			public void onState( StateSync.Update update ) {
				if (state == State.IN_GAME || state == State.WAITING || state == State.LOBBY){
					applyState(update);
					//the host has the game open again
					if (reconnecting) closeLostWindow();
				}
			}
		});
		if (!NetSession.join(inv)) state = State.FAILED;
	}

	//the host runs the game, it needs to know whether this player's walks go on by themselves
	public static void sendFastForward(){
		Bundle b = NetSession.message("ff");
		b.put("on", SPDSettings.coopFastForward());
		NetSession.send(b);
	}

	public static void leave(){
		//left on purpose, there is nothing to join again
		SPDSettings.coopRejoin(false);
		NetSession.send(NetSession.message("bye"));
		NetSession.close();
		StateReuse.forget();
		StateDiff.applied(null, null);
		Net.mode = Net.Mode.NONE;
		state = State.IDLE;
		windows.clear();
	}

	//the addresses of this device, signed for the host. Null if not connecting.
	public static String createAnswer(){
		NetLink link = NetSession.link();
		if (link == null || link.isHost() || invite == null) return null;
		return invite.encodeAnswer(link.candidates());
	}

	//true once this device knows its public address, so an answer is complete
	public static boolean answerReady(){
		NetLink link = NetSession.link();
		return link != null && link.publicCandidate() != null;
	}

	//what the host has chosen for the new game so far, null if not known yet
	public static NewGameSetup hostSetup = null;

	//the heroes everybody in the lobby has chosen, see NetHost.party(). Null if not known yet
	public static int[] party = null;
	public static boolean[] partyBots = null;

	public static void chooseClass( int heroClass ){
		Bundle b = NetSession.message("lobby");
		b.put("cls", heroClass);
		NetSession.send(b);
		state = State.WAITING;
	}

	//the hero chosen in the lobby can't be played anymore
	public static void unready(){
		if (state == State.WAITING) state = State.LOBBY;
	}

	//sends an intent to the host. One that takes a turn blocks the input until the host answered.
	public static void submitIntent( Bundle intent, boolean takesTurn ){
		Hero local = Party.local();
		if (takesTurn){
			if (pendingIntent != 0 || local == null || !local.ready) return;
			local.ready = false;
		}
		if (local != null && local.sprite != null) local.sprite.forgetPlan();
		//e.g. a quickslot shows its new item before the host knows about it
		if (!takesTurn) StateDiff.touched = true;
		int iid = nextIntent++;
		intent.put(CoopInput.IID, iid);
		intent.put(CoopInput.TURN, lastTurn);
		String type = intent.getString(CoopInput.TYPE);
		if (CoopInput.T_CELL.equals(type) || CoopInput.T_PLAN.equals(type)){
			if (local == null || !intent.getBoolean(CoopInput.EARLY) || intent.getInt(CoopInput.CELL) != local.pos) predictPlan(iid, intent.getInt(CoopInput.CELL));
		}
		if (takesTurn){
			pendingItem = CoopInput.T_ITEM.equals(type);
			dropHeldTap();
			pendingIntent = iid;
			pendingTurn = lastTurn;
			pendingSince = System.currentTimeMillis();
			if (CoopInput.T_CELL.equals(type) && !intent.getBoolean(CoopInput.EARLY) && inGame() && local.sprite != null){
				local.sprite.predictWalk(local.pos, local.likelyWay(intent.getInt(CoopInput.CELL)));
			}
		}
		NetSession.sendIntent(intent);
	}

	//the talent point which waits for the host's confirmation, only one at a time
	private static int talentIntent;
	private static Talent pendingTalent;
	private static long talentSince;

	public static void requestTalent( Bundle intent ){
		talentIntent = nextIntent;
		pendingTalent = intent.getEnum( CoopInput.TALENT, Talent.class );
		talentSince = System.currentTimeMillis();
		submitIntent( intent, false );
	}

	//null if no talent point is waiting for the host. Gives up after a while, so a lost answer doesn't lock the talents
	public static Talent pendingTalent(){
		return talentIntent != 0 && System.currentTimeMillis() - talentSince < 10000 ? pendingTalent : null;
	}

	//the host's answer: the hero gets exactly the points the host has, side effects come with the next state
	private static void confirmTalent( Bundle answer ){
		talentIntent = 0;
		Hero local = Party.local();
		if (local == null || !answer.getBoolean("ok") || !answer.contains("points")) return;
		for (LinkedHashMap<Talent, Integer> tier : local.talents){
			StateDiff.touched = true;
			if (tier.containsKey(pendingTalent)) tier.put(pendingTalent, answer.getInt("points"));
		}
	}

	private static void setLocalReady(){
		Hero local = Party.local();
		if (local == null || !(inGame() || inAlchemy())) return;
		local.ready = true;
		if (inGame()) GameScene.clientReady();
	}

	//called every frame on the render thread
	//a direct way is often found a moment after joining over a relay, so the news waits for it. 0 if there is none
	private static long tellRelayAt = 0;

	public static void update(){
		if (lostInAlchemy && inGame()){
			lostInAlchemy = false;
			showLostWindow();
		}
		if (state != State.IN_GAME) return;
		long now = System.currentTimeMillis();
		if (tellRelayAt != 0 && now >= tellRelayAt){
			tellRelayAt = 0;
			NetLink link = NetSession.link();
			if (link != null && link.viaRelay()) GLog.i(CoopUI.systemLog(Messages.get(NetClient.class, "via_relay")));
		}
		if (pendingIntent == 0) return;
		//the host should answer within a moment, if not something got lost. A keyframe repairs everything.
		if (now - pendingSince > 4000 && now - lastResync > 4000 && NetSession.connected()){
			lastResync = now;
			Net.debug("no answer to intent " + pendingIntent + ", asking for the state");
			NetSession.send(NetSession.message("resync"));
		}
		if (now - pendingSince > 10000){
			pendingIntent = 0;
			if (lastWait == Net.localHeroIndex) setLocalReady();
		}
	}

	private static void onMessage( NetSession.Channel from, Bundle m ){
		switch (m.getString(NetSession.TYPE)){
			case NetSession.CONNECTED:
				//a new session: the host knows nothing about us yet and expects a hello
				pendingIntent = 0;
				talentIntent = 0;
				Bundle hello = NetSession.message("hello");
				hello.put("version", Game.versionCode);
				//the host knows this device again and gives it the same hero
				hello.put("token", SPDSettings.coopToken());
				hello.put("land", PixelScene.landscape());
				NetSession.send(hello);
				break;
			case "clock":
				TurnTimer.received(m);
				break;
			case "alchemy": {
				if (!inGame()) break;
				alchemyDepth = Dungeon.depth;
				alchemyToolkit = m.getInt("toolkit");
				AlchemistsToolkit toolkit = CoopAlchemy.findToolkit(Party.local(), alchemyToolkit);
				if (toolkit != null) AlchemyScene.assignToolkit(toolkit);
				else AlchemyScene.clearToolkit();
				ShatteredPixelDungeon.switchScene(AlchemyScene.class);
				break;
			}
			case "alchres":
				if (inAlchemy()){
					((AlchemyScene) ShatteredPixelDungeon.scene()).hostResult(
							m.contains("item") ? (Item) m.get("item") : null, m.getBoolean("energy"));
				}
				break;
			case "setup":
				hostSetup = new NewGameSetup(m.getBundle("s"));
				hostSetup.show();
				break;
			case "cont":
				hostContinues = m.getBoolean("on");
				hostNewGame = !hostContinues;
				break;
			case "welcome":
				TurnTimer.clearShown();
				NetBag.reset();
				plansVersion = 0;
				predictedIntent = 0;
				hostContinues = hostNewGame = false;
				hostSetup = null;
				party = null;
				joinedRunning = m.getBoolean("ingame");
				Net.localHeroIndex = m.getInt("hero");
				sendFastForward();
				answered.clear();
				if (state != State.IN_GAME){
					//joining a running game: the host sends the state right away
					state = m.getBoolean("ingame") ? State.WAITING : State.LOBBY;
				}
				closeLostWindow();
				break;
			case "reject":
				rejectReason = m.getInt("reason");
				NetSession.close();
				if (state == State.IN_GAME){
					showLostWindow();
				} else {
					state = State.REJECTED;
				}
				break;
			case "seat":
				//which hero this player has in the game which starts now
				Net.localHeroIndex = m.getInt("hero");
				break;
			case "party":
				party = m.getIntArray("c");
				partyBots = m.getBooleanArray("b");
				break;
			case NetSession.REJECTED:
				rejectReason = m.getInt("reason");
				if (state == State.IN_GAME){
					lostText = rejectReason == NetLink.REASON_UNREACHABLE ? Messages.get(NetClient.class, "lost_again")
							: rejectReason == NetLink.REASON_FULL ? Messages.get(WndNetJoin.class, "rejected_full") : Messages.get(WndNetJoin.class, "rejected");
					showLostWindow();
				} else {
					state = State.REJECTED;
				}
				break;
			case "plans":
				if (m.getInt("v") >= plansVersion){
					plansVersion = m.getInt("v");
					plans = m.getIntArray("p");
				}
				break;
			case "ir":
				if (talentIntent != 0 && m.getInt("iid") == talentIntent) confirmTalent(m);
				if (m.getInt("iid") == predictedIntent) predictedIntent = 0;
				if (m.getInt("iid") == pendingIntent){
					recordTurnTime((int) (System.currentTimeMillis() - pendingSince));
					pendingIntent = 0;
					if (m.getBoolean("ok") && m.getBoolean("prompt")){
						promptAnnounced = System.currentTimeMillis();
					} else {
						dropHeldTap();
					}
					if (!m.getBoolean("ok") || m.getBoolean("again")){
						Hero own = Party.local();
						if (own != null && own.sprite != null) own.sprite.predictionFailed();
					}
					//rejected, or the action didn't use the turn: the hero waits for input again
					if ((!m.getBoolean("ok") || m.getBoolean("again"))
							&& lastWait == Net.localHeroIndex && m.getInt("turn") == lastTurn){
						setLocalReady();
					}
				}
				break;
			case "badge":
				try {
					Badges.unlockFromHost(Badges.Badge.valueOf(m.getString("name")));
				} catch (IllegalArgumentException e){
					//unknown badge, can't happen with matching versions
				}
				break;
			case "ev":
				//events of an older state are already part of the current one
				if (inGame() && m.getInt("s") == appliedSeq) NetEvents.apply(m);
				break;
			case "log":
				if (inGame()){
					DebugLog.gameLog(m.getString("text"));
					GLog.update.dispatch(m.getString("text"));
				}
				break;
			case "pcell":
				if (heldCell >= 0 && System.currentTimeMillis() - heldAt < 3000){
					//the player already tapped the target
					Bundle a = answerTo(m.getInt("id"));
					a.put("cell", heldCell);
					dropHeldTap();
					answer(a);
				} else {
					dropHeldTap();
					showCellPrompt(m.getInt("id"), m.getString("text"));
				}
				break;
			case "pitem":
				dropHeldTap();
				showItemPrompt(m.getInt("id"), m.getString("text"), m.getIntArray("ids"));
				break;
			case "pwnd":
				dropHeldTap();
				showWindow(m.getInt("id"), m.getBundle("wnd"));
				break;
			case "ptext":
				dropHeldTap();
				showTextPrompt(m.getInt("id"), m.getBundle("wnd"));
				break;
			case "pclose":
				WndRemote w = windows.remove(m.getInt("id"));
				if (w != null) w.hide();
				break;
			case "pause":
				if (inGame() && pausedWindow == null){
					pausedWindow = new WndOptions(Messages.get(NetClient.class, "paused_title"),
							Messages.get(NetClient.class, "paused")){
						@Override
						public void onBackPressed() {
							//stays open until the host is back
						}
					};
					GameScene.showLocal(pausedWindow);
				}
				break;
			case "resume":
				if (pausedWindow != null){
					pausedWindow.hide();
					pausedWindow = null;
				}
				break;
			case "gameover":
				if (inGame()) {
					//the scene keeps showing the own hero until the player leaves (Net.stopAll)
					NetSession.close();
					state = State.IDLE;
					boolean won = m.getBoolean("won");
					if (!won){
						//the same game over screen as on the host
						GameScene.clientGameOver();
					} else {
						GameScene.showLocal(new WndOptions(Messages.get(NetClient.class, "won_title"),
								Messages.get(NetClient.class, "won"),
								Messages.get(NetClient.class, "to_title")){
							@Override
							protected void onSelect( int index ) {
								Net.stopAll();
								ShatteredPixelDungeon.switchNoFade(TitleScene.class);
							}
						});
					}
				}
				break;
			case "chat": case "ping": case "bag":
				NetChat.receive(m);
				break;
			case NetSession.DEGRADED:
				if (inGame() && !NetSession.newerStateWaiting(from)) GLog.w(CoopUI.systemLog(Messages.get(NetClient.class, "degraded")));
				break;
			case NetSession.RESTORED:
				if (inGame() && !NetSession.newerStateWaiting(from)) GLog.p(CoopUI.systemLog(Messages.get(NetClient.class, "restored")));
				closeLostWindow();
				break;
			case "bye":
			case NetSession.DISCONNECTED:
				if (m.getString(NetSession.TYPE).equals("bye") || m.getInt("reason") == NetLink.REASON_LEFT) lostText = Messages.get(NetClient.class, "lost_left");
				else lostText = Messages.get(NetClient.class, "lost");
				if (inAlchemy()){
					//the window belongs to the game scene, update() shows it there
					lostInAlchemy = true;
					Game.switchScene(GameScene.class);
				} else if (state == State.IN_GAME){
					showLostWindow();
				} else if (state != State.REJECTED && state != State.IDLE){
					state = State.FAILED;
				}
				break;
		}
	}

	public static boolean inGame(){
		return state == State.IN_GAME && ShatteredPixelDungeon.scene() instanceof GameScene;
	}

	private static boolean inAlchemy(){
		return state == State.IN_GAME && ShatteredPixelDungeon.scene() instanceof AlchemyScene;
	}

	private static boolean reconnecting = false;

	//the host may take a while to come back: the player sees that the game is trying, and can leave
	private static void showReconnecting(){
		lostWindow = new WndOptions(Messages.get(NetClient.class, "lost_title"),
				Messages.get(NetClient.class, "reconnecting"),
				Messages.get(NetClient.class, "to_title")){
			@Override
			protected void onSelect( int index ) {
				lostWindow = null;
				reconnecting = false;
				leave();
				ShatteredPixelDungeon.switchNoFade(TitleScene.class);
			}

			@Override
			public void onBackPressed() {
				//closes by itself once the host answers
			}
		};
		reconnecting = true;
		GameScene.showLocal(lostWindow);
	}

	//testing: the autopilot waits in front of this window
	public static boolean waitsForHost( com.shatteredpixel.shatteredpixeldungeon.ui.Window w ){
		return reconnecting && w == lostWindow;
	}

	private static void closeLostWindow(){
		lostInAlchemy = false;
		reconnecting = false;
		if (lostWindow != null){
			lostWindow.hide();
			lostWindow = null;
		}
	}

	private static void showLostWindow(){
		if (reconnecting) closeLostWindow();
		if (lostWindow != null && !lostWindow.isDestroyed() || !(ShatteredPixelDungeon.scene() instanceof GameScene)) return;
		lostWindow = new WndOptions(Messages.get(NetClient.class, "lost_title"),
				lostText,
				Messages.get(NetClient.class, "reconnect"),
				Messages.get(NetClient.class, "to_title")){
			@Override
			protected void onSelect( int index ) {
				lostWindow = null;
				if (index == 0){
					//a fresh connection, the host sends everything again
					CoopInvite inv = invite;
					for (WndRemote w : windows.values()) w.hide();
					windows.clear();
					join(inv);
					//without network the socket can't even be opened, the player gets the choice again
					if (state == State.FAILED){
						showLostWindow();
					} else {
						state = State.IN_GAME;
						showReconnecting();
					}
				} else {
					leave();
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

	//how long the host took to answer an own turn (network and host), for NetGraph
	private static final int[] turnTimes = new int[64];
	private static int turnTimeCount = 0;

	private static void recordTurnTime( int ms ){
		synchronized (turnTimes){
			if (turnTimeCount < turnTimes.length) turnTimes[turnTimeCount++] = ms;
		}
	}

	public static int[] takeTurnTimes(){
		synchronized (turnTimes){
			int[] result = java.util.Arrays.copyOf(turnTimes, turnTimeCount);
			turnTimeCount = 0;
			return result;
		}
	}

	//asks the host for the whole state, at most every 2 s: a state which keeps failing must not
	//turn into a stream of keyframes over the relays
	private static void askForKeyframe(){
		long now = System.currentTimeMillis();
		if (now - lastResync < 2000) return;
		lastResync = now;
		NetSession.send(NetSession.message("resync"));
	}

	//the game was left because a state couldn't be loaded, the title screen offers the log
	public static boolean failedOut = false;

	//states in a row which couldn't be applied
	private static int applyFailures = 0;
	private static WndOptions applyFailedWindow;

	//floor on which the alchemy scene was opened
	private static int alchemyDepth;
	public static int alchemyToolkit = -1;

	private static void applyState( StateSync.Update u ){
		long start = System.nanoTime();
		try {
			applyStateInner(u);
			applyFailures = 0;
		} catch (RuntimeException e){
			Game.reportException(e);
			Net.debug("state " + u.seq + " could not be applied: " + e);
			//the whole state again, a broken base can be the reason
			askForKeyframe();
			//loading broke off half way and left no heroes: the game screen can't go on like that
			if (Party.size() == 0 && ShatteredPixelDungeon.scene() instanceof GameScene){
				failedOut = true;
				leave();
				ShatteredPixelDungeon.switchNoFade(TitleScene.class);
				return;
			}
			//it keeps failing: the player gets told instead of waiting forever, with the log for a report
			if (++applyFailures >= 3 && applyFailedWindow == null && ShatteredPixelDungeon.scene() != null){
				applyFailedWindow = new WndOptions(Messages.get(NetClient.class, "apply_failed_title"),
						Messages.get(NetClient.class, "apply_failed"),
						Messages.get(DebugLog.class, "share"),
						Messages.get(NetClient.class, "leave")){
					@Override
					protected void onSelect( int index ) {
						applyFailedWindow = null;
						if (index == 0){
							DebugLog.share();
						} else {
							leave();
							ShatteredPixelDungeon.switchNoFade(TitleScene.class);
						}
					}
				};
				ShatteredPixelDungeon.scene().addToFront(applyFailedWindow);
			}
			return;
		}
		Net.debug("state " + u.seq + (u.keyframe ? " (keyframe)" : "") + " applied in " + (System.nanoTime() - start) / 1000000 + " ms");
	}

	//after the sprites are linked to the new state: monsters look like on the host
	//also called by a new GameScene (first state, new floor), whose sprites don't exist before
	private static String[] lastPoses;

	public static void applyPoses(){
		String[] poses = lastPoses;
		if (poses == null || !(Game.scene() instanceof GameScene)) return;
		for (String entry : poses){
			String[] p = entry.split(":", -1);
			Actor a = Actor.findById(Integer.parseInt(p[0]));
			if (a instanceof Mob && ((Mob) a).sprite != null) ((Mob) a).sprite.applyPose(p[1], p[2].equals("1"));
		}
	}

	private static void applyStateInner( StateSync.Update u ){
		StateTree.Node gameTree = u.tree.get("g");
		StateTree.Node levelTree = u.tree.get("l");
		if (gameTree == null || levelTree == null) return;
		long t0 = System.nanoTime();
		Bundle meta = u.meta;

		int wait = meta.getInt("wait");
		//a scene which is still being replaced by a new one for an earlier state (e.g. a new floor) has the size of the
		//old floor; the state goes into the new scene instead (log of 01.11.2026, entering the mine)
		boolean inScene = !sceneFromState && ShatteredPixelDungeon.scene() instanceof GameScene && Party.inRun() && Dungeon.level != null;
		boolean sameLevel = inScene && Dungeon.depth == meta.getInt("depth") && Dungeon.branch == meta.getInt("branch");
		int oldLength = Dungeon.level != null ? Dungeon.level.length() : -1;
		int oldWidth = Dungeon.level != null ? Dungeon.level.width() : -1;
		long t2 = 0, t3 = 0;

		//what is drawn right now, null if the scene is built again
		Level shown = sameLevel ? Dungeon.level : null;
		ArrayList<Char> old = new ArrayList<>();
		if (sameLevel){
			old.addAll(Party.heroes);
			old.addAll(Dungeon.level.mobs);
		}

		StateDiff.Kind kind = shown == null ? StateDiff.Kind.ALL : StateDiff.compare(gameTree, levelTree);
		boolean[][] seen = shown == null ? null : new boolean[][]{shown.heroFOV.clone(), shown.visited, shown.mapped};
		//until everything is shown
		StateDiff.applied(null, null);
		try {
			ActionIndicator.resetAll();
			if (kind == StateDiff.Kind.ALL){
				Dungeon.loadGame(Bundle.fromTree(gameTree), true);
				t2 = System.nanoTime();
				Level level;
				//as while loading a level: the objects of the floor must not look at the old one
				Dungeon.level = null;
				try {
					level = Dungeon.levelFromBundle(Bundle.fromTreeToRead(StateReuse.prepare(levelTree)));
				} finally {
					StateReuse.done();
				}
				t3 = System.nanoTime();
				Dungeon.applyClientLevel(level);
			} else if (kind == StateDiff.Kind.CHARS){
				StateDiff.applyChars(gameTree, levelTree);
			}
		} catch (IOException e) {
			Game.reportException(e);
			askForKeyframe();
			return;
		}

		//the action buttons the heroes had on the host
		String[] actions = meta.getStringArray("actions");
		for (int i = 0; actions != null && i < actions.length && i < Party.size(); i++){
			if (actions[i] == null || actions[i].isEmpty()) continue;
			for (Buff b : Party.get(i).buffs()){
				if (b.getClass().getName().equals(actions[i]) && b instanceof ActionIndicator.Action){
					ActionIndicator.setAction((ActionIndicator.Action) b);
				}
			}
		}

		if (Net.localHeroIndex >= Party.size()){
			//the host loaded a game without a second hero
			leave();
			ShatteredPixelDungeon.switchNoFade(TitleScene.class);
			return;
		}

		int turn = meta.getInt("turn");
		mayChoose = meta.getIntArray("early");
		away = meta.getIntArray("away");
		early = mayChoose(Net.localHeroIndex);
		//an intent for an older turn is answered by the host anyway, a new turn makes it obsolete
		if (pendingIntent != 0 && turn != pendingTurn && wait >= 0) pendingIntent = 0;
		boolean localReady = wait == Net.localHeroIndex && pendingIntent == 0;
		for (Hero h : Party.heroes){
			h.ready = Party.indexOf(h) == Net.localHeroIndex && localReady;
		}

		boolean firstState = state != State.IN_GAME;
		state = State.IN_GAME;
		if (firstState) HeroSelectScene.endOnlineClientSetup();
		long t4 = System.nanoTime();
		if (inAlchemy() && meta.getInt("depth") == alchemyDepth && Dungeon.level.length() == oldLength){
			//the alchemy scene stays open, the game scene is built from this state when it is left
			((AlchemyScene) ShatteredPixelDungeon.scene()).stateApplied();
		} else if (sameLevel && Dungeon.level.length() == oldLength && Dungeon.level.width() == oldWidth){
			if (kind != StateDiff.Kind.NOTHING) GameScene.rebindSnapshot(old, shown, seen);
			//keys are journal notes, their display is only refreshed where the game logic runs
			GameScene.updateKeyDisplay();
			Net.debug("timing us: " + kind + ", game " + (t2 == 0 ? 0 : (t2-t0)/1000) + ", level " + (t2 == 0 ? 0 : (t3-t2)/1000)
					+ ", before rebind " + (t4-t0)/1000 + ", all " + (System.nanoTime()-t0)/1000);
			if (wait != lastWait && wait >= 0 && Party.get(wait) != null){
				GameScene.showTurnBanner(Party.get(wait));
			}
		} else {
			for (WndRemote w : windows.values()) w.hide();
			windows.clear();
			InterlevelScene.mode = InterlevelScene.Mode.NONE;
			sceneFromState = true;
			ShatteredPixelDungeon.switchNoFade(GameScene.class);
		}
		if (meta.getInt("pv") >= plansVersion){
			plansVersion = meta.getInt("pv");
			plans = meta.getIntArray("plans");
		}
		lastPoses = meta.getStringArray("poses");
		applyPoses();
		StateDiff.applied(gameTree, levelTree);

		boolean[] resumable = meta.getBooleanArray("resumable");
		canResume = resumable != null && Net.localHeroIndex < resumable.length && resumable[Net.localHeroIndex];
		lastWait = wait;
		lastTurn = turn;
		appliedSeq = u.seq;
		//the attack button needs the enemies the own hero sees (a new scene does this when it is created)
		if (sameLevel && Dungeon.level.length() == oldLength){
			Party.local().refreshVisibleEnemies();
			AttackIndicator.updateState();
		}

		if (Party.local().ready && inGame()){
			//asked for the next command: the walk is over, wherever the picture is
			if (Party.local().sprite != null) Party.local().sprite.predictionFailed();
			GameScene.clientReady();
		}
		if (firstState){
			SPDSettings.coopRejoin(true);
			com.shatteredpixel.shatteredpixeldungeon.hacks.HackStats.joined();
			GLog.p(CoopUI.systemLog(Messages.get(NetClient.class, "joined", CoopUI.logName(Party.local()))));
			tellRelayAt = System.currentTimeMillis() + 25000;
		}
	}

	//every prompt is answered only once, later calls (e.g. a cancel after the selection) are ignored
	private static final HashSet<Integer> answered = new HashSet<>();

	private static void answer( Bundle b ){
		int id = b.getInt("id");
		if (!b.contains("do")){
			if (answered.contains(id)) return;
			answered.add(id);
		}
		NetSession.send(b);
	}

	private static Bundle answerTo( int id ){
		Bundle b = NetSession.message("answer");
		b.put("id", id);
		return b;
	}

	private static void showCellPrompt( final int id, final String text ){
		if (!inGame()) return;
		GameScene.selectCellLocal(new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				Bundle b = answerTo(id);
				if (cell != null) b.put("cell", (int) cell);
				answer(b);
			}

			@Override
			public String prompt() {
				return text;
			}
		});
	}

	private static void showItemPrompt( final int id, final String text, int[] ids ){
		if (!inGame()) return;
		final HashSet<Integer> selectable = new HashSet<>();
		if (ids != null) for (int i : ids) selectable.add(i);
		GameScene.selectItemLocal(new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return text;
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return selectable.contains(item.itemId());
			}

			@Override
			public void onSelect( Item item ) {
				Bundle b = answerTo(id);
				if (item != null) b.put("item", item.itemId());
				answer(b);
			}
		});
	}

	private static void showWindow( int id, Bundle wnd ){
		if (!inGame()) return;
		WndRemote old = windows.get(id);
		if (old != null && !old.isDestroyed() && old.parent != null){
			old.show(wnd);
			return;
		}
		WndRemote w = new WndRemote(id, wnd);
		windows.put(id, w);
		GameScene.showLocal(w);
	}

	//true while the game scene is rebuilt because of a new state, the scene then already shows that state
	private static boolean sceneFromState = false;

	//the scene was rebuilt (e.g. after resizing the window), the host sends everything again
	public static void requestResync(){
		if (sceneFromState){
			sceneFromState = false;
			return;
		}
		if (state == State.IN_GAME){
			Bundle b = NetSession.message("resync");
			b.put("scene", true);
			b.put("land", PixelScene.landscape());
			NetSession.send(b);
		}
	}

	//what the player did with a window which runs on the host
	public static void windowInput( int id, String what, int[] values, float[] scrolls ){
		Bundle b = answerTo(id);
		b.put("do", what);
		if (values.length > 0) b.put("v", values);
		if (scrolls.length > 0) b.put("sc", scrolls);
		answer(b);
	}

	//the host's game asks this player for a text
	private static void showTextPrompt( final int id, Bundle spec ){
		if (!inGame()) return;
		GameScene.showLocal(new WndTextInput(text(spec, "title"), text(spec, "body"), text(spec, "initial"), spec.getInt("max"),
				spec.getBoolean("lines"), text(spec, "yes"), text(spec, "no")){
			@Override
			public void onSelect( boolean positive, String text ) {
				Bundle b = answerTo(id);
				b.put("yes", positive);
				b.put("text", text);
				answer(b);
			}
		});
	}

	private static String text( Bundle b, String key ){
		return b.contains(key) ? b.getString(key) : null;
	}
}

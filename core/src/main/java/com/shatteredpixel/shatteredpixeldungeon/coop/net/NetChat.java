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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopUI;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.coop.bot.BotPartner;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.PingMark;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.utils.Bundle;

/**
 * Simple chat and pointing at cells for online games (4.6).
 */
public class NetChat {

	public static void sendChat( String text ){
		if (text == null || text.trim().isEmpty() || !Net.isOnline()) return;
		Bundle b = NetSession.message("chat");
		b.put("text", text.trim());
		send(b);
		show(text.trim(), Net.localHeroIndex);
	}

	public static void sendPing( int cell ){
		if (!Net.isOnline()) return;
		Bundle b = NetSession.message("ping");
		b.put("cell", cell);
		send(b);
		pinged(cell, Net.localHeroIndex);
	}

	/** Host: a bot says something, everybody hears it. */
	public static void say( String text, int player ){
		Bundle b = NetSession.message("chat");
		b.put("text", text);
		NetHost.tell(b, player);
		received(text, player);
	}

	//to all other players: a client's words go through the host
	static void send( Bundle b ){
		if (Net.isHost()) NetHost.tell(b, Net.localHeroIndex);
		else NetSession.send(b);
	}

	/** Something another player says or shows. */
	static void receive( Bundle m ){
		int player = m.getInt("from");
		switch (m.getString(NetSession.TYPE)){
			case "chat":
				received(clean(m.getString("text")), player);
				break;
			case "ping":
				pinged(m.getInt("cell"), player);
				break;
			case "bag":
				NetBag.received(player, m.getBoolean("open"));
				break;
		}
	}

	public static final int MAX_LENGTH = 120;

	//plain text of a sensible length, without the marks the log uses for names and colours
	static String clean( String text ){
		StringBuilder sb = new StringBuilder();
		//(a bot's greeting is longer than what a player can type)
		for (int i = 0; i < text.length() && sb.length() < 4 * MAX_LENGTH; i++){
			if (!Character.isISOControl( text.charAt( i ) )) sb.append( text.charAt( i ) );
		}
		return sb.toString();
	}

	//player is the index of the hero of whoever wrote the message
	public static void received( String text, int player ){
		show(text, player);
	}

	private static void show( String text, int player ){
		if (Party.get(player) == null) return;
		GLog.update.dispatch(GLog.NEW_LINE);
		GLog.update.dispatch(GLog.HIGHLIGHT + CoopUI.systemLog(CoopUI.logName(Party.get(player)) + ": " + text));
	}

	public static void pinged( int cell, int player ){
		if (Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length() || Party.get(player) == null) return;
		if (Net.isHost()) BotPartner.pinged(cell);
		//one mark per player, a new ping moves it
		if (marks[player] != null) marks[player].killAndErase();
		marks[player] = PingMark.show(cell, CoopUI.color(Party.get(player)));
		if (player != Net.localHeroIndex) lastPing = player;
		//the other device plays its own sound
		NetEvents.muted = true;
		Sample.INSTANCE.play(Assets.Sounds.BEACON);
		NetEvents.muted = false;
		if (player != Net.localHeroIndex){
			GLog.update.dispatch(GLog.NEW_LINE);
			GLog.update.dispatch(GLog.HIGHLIGHT + Messages.get(NetChat.class, "pinged", CoopUI.name(Party.get(player))));
		}
	}

	//the marks stay until this player has made their own turn, indexed by the player who pinged
	private static final PingMark[] marks = new PingMark[Party.MAX_HEROES];
	//by index: the client gets new hero objects with every state from the host
	private static int lastTurn = -1;

	//render thread, whenever the turn passes to a hero (GameScene.showTurnBanner)
	public static void onTurn( Hero hero ){
		int turn = Party.indexOf( hero );
		if (lastTurn == Net.localHeroIndex && turn != lastTurn) clearPings();
		lastTurn = turn;
	}

	//a new game scene starts without marks
	public static void clearPings(){
		for (int i = 0; i < marks.length; i++){
			if (marks[i] != null) marks[i].killAndErase();
			marks[i] = null;
		}
	}

	//who of the others has pointed at something last
	private static int lastPing = -1;

	/** The other player whose mark is still shown, the newest one. -1 if there is none. */
	public static int pinging(){
		if (lastPing >= 0 && marks[lastPing] != null && marks[lastPing].alive) return lastPing;
		for (int i = 0; i < marks.length; i++){
			if (i != Net.localHeroIndex && marks[i] != null && marks[i].alive) return i;
		}
		return -1;
	}

	//the cell of that mark, -1 if there is none
	public static int partnerPing(){
		int player = pinging();
		return player < 0 ? -1 : marks[player].cell;
	}
}

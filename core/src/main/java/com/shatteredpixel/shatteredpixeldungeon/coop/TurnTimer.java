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
package com.shatteredpixel.shatteredpixeldungeon.coop;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetBag;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetHost;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetSession;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuickBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem;
import com.watabou.utils.Bundle;

/**
 * Coop: a player who takes too long waits one turn, so that the others can go on. The host chooses how strict it is.
 * In the first two modes the clock of a player only runs while somebody waits for them. In real time it always
 * runs, the monsters go on whether somebody has chosen or not.
 *
 * The host counts on its render thread and tells the others which clocks run, they only show them.
 */
public class TurnTimer {

	public enum Mode {
		OFF, CALM, ALWAYS, REALTIME;

		public String title(){
			return Messages.get( TurnTimer.class, name().toLowerCase( java.util.Locale.ENGLISH ) );
		}

		//what it means with this number of seconds
		public String info( int seconds ){
			return Messages.get( TurnTimer.class, name().toLowerCase( java.util.Locale.ENGLISH ) + "_info",
					seconds, inFight( seconds ), whenWeak( seconds ) );
		}
	}

	//enough to look around on a new floor, and to find something in the backpack
	private static final float ARRIVAL = 10, BACKPACK = 20;
	private static final float SAME_TIME = 0.01f;

	private static int inFight( int seconds ){
		return Math.max( 8, Math.min( 60, seconds * 3 ) );
	}

	private static int whenWeak( int seconds ){
		return Math.max( 12, Math.min( 90, seconds * 5 ) );
	}

	public static Mode mode(){
		return Mode.values()[ BalanceParam.TURN_TIMER.get() ];
	}

	/** One line for buttons and lists: the mode, and the seconds if there are any. */
	public static String describe( Mode mode, int seconds ){
		return mode == Mode.OFF ? mode.title() : Messages.get( TurnTimer.class, "with_seconds", mode.title(), seconds );
	}

	private static class Clock {
		//seconds. The limit includes the way to a player far away and back, they don't see that part
		float passed, limit, travel;
		//the moment in the game which this choice is for
		float moment;
		boolean running;
	}

	private static final Clock[] clocks = new Clock[Party.MAX_HEROES];
	private static final int[] seenFloor = new int[Party.MAX_HEROES];
	//when the time of the last choice was over, 0 if the player has chosen since
	private static final long[] overAt = new long[Party.MAX_HEROES];
	private static long last;
	private static String told = "";

	public static void reset(){
		java.util.Arrays.fill( clocks, null );
		java.util.Arrays.fill( seenFloor, -1 );
		java.util.Arrays.fill( overAt, 0 );
		last = 0;
		told = "";
	}

	private static float moment( Hero h ){
		return Statistics.duration + Actor.now() + h.cooldown();
	}

	private static int floor(){
		return Dungeon.depth * 100 + Dungeon.branch;
	}

	//somebody plays this hero and can choose
	private static boolean plays( Hero h ){
		return Party.isStanding( h ) && !NetHost.isBot( h ) && (!Party.isRemote( h ) || NetHost.isHere( h ));
	}

	private static float limit( Hero h, int seat ){
		int seconds = BalanceParam.TURN_SECONDS.get();
		float result = seconds;
		if (mode() != Mode.REALTIME){
			if (h.visibleEnemies() > 0) result = inFight( seconds );
			if (h.HP * 10 < h.HT * 3)   result = whenWeak( seconds );
			boolean bag = Party.isRemote( h ) ? NetBag.isOpen( seat )
					: GameScene.showingWindow( WndBag.class ) || GameScene.showingWindow( WndQuickBag.class ) || GameScene.showingWindow( WndUseItem.class );
			if (bag) result = Math.max( result, BACKPACK );
		}
		if (seenFloor[seat] != floor()) result = Math.max( result, ARRIVAL );
		return result;
	}

	//the game has asked this player something, e.g. for a target or an item. That must be answered first
	private static boolean question( Hero h ){
		if (Party.isRemote( h )) return NetHost.hasPrompt( h );
		if (GameScene.cellPromptActive()) return true;
		if (NetHost.bot && GameScene.showingWindow()) return true;
		if (!GameScene.showingWindow()) return false;
		return WndBag.choosing() || !GameScene.showingWindow( WndBag.class ) && !GameScene.showingWindow( WndQuickBag.class );
	}

	/** host, every frame, after EarlyChoice.update() */
	public static void update(){
		long now = System.nanoTime();
		//a game which was left for a while doesn't count that time
		float passed = last == 0 ? 0 : Math.min( 0.25f, (now - last) / 1e9f );
		last = now;

		Mode mode = mode();
		if (mode == Mode.OFF || !Party.isCoop() || !Party.inRun()){
			for (int i = 0; i < clocks.length; i++) clocks[i] = null;
			tell();
			return;
		}

		Actor current = Actor.currentActor();
		Hero asked = current instanceof Hero && ((Hero) current).ready && Actor.threadWaiting() ? (Hero) current : null;
		//something moves: the clocks stand still until the game asks again
		if (asked == null) return;

		boolean[] thinks = new boolean[clocks.length];
		boolean somebodyWaits = false;
		for (int i = 0; i < Party.size(); i++){
			Hero h = Party.get( i );
			if (!plays( h )) continue;
			thinks[i] = h == asked || EarlyChoice.open( h ) && !EarlyChoice.chosen( h );
			if (!thinks[i]) somebodyWaits = true;
		}

		for (int i = 0; i < clocks.length; i++){
			if (!thinks[i]){
				if (i < Party.size() && clocks[i] != null){
					seenFloor[i] = floor();
					overAt[i] = 0;
				}
				clocks[i] = null;
				continue;
			}
			Hero h = Party.get( i );
			float moment = moment( h );
			Clock c = clocks[i];
			if (c == null || Math.abs( c.moment - moment ) > SAME_TIME){
				if (c != null){
					//chosen in time
					seenFloor[i] = floor();
					overAt[i] = 0;
				}
				c = clocks[i] = new Clock();
				c.moment = moment;
				//real time goes on while the monsters act, but there is always some time left to choose
				if (mode == Mode.REALTIME && overAt[i] != 0){
					c.passed = Math.min( (now - overAt[i]) / 1e9f, BalanceParam.TURN_SECONDS.get() * 0.5f );
				}
			}
			c.travel = NetHost.travelTime( h );
			float limit = limit( h, i );
			//the backpack was closed or the enemy is gone: there is still time to choose
			if (limit < c.limit) c.passed = Math.min( c.passed, limit * 0.4f );
			c.limit = limit;
			c.running = (mode == Mode.REALTIME || somebodyWaits) && !question( h )
					&& (mode != Mode.CALM || h.visibleEnemies() == 0 && h.HP * 10 >= h.HT * 3);
			if (c.running) c.passed += passed;
			if (c.passed >= c.limit + c.travel){
				seenFloor[i] = floor();
				overAt[i] = now - (long) ((c.passed - c.limit) * 1e9f);
				clocks[i] = null;
				Net.debug( "hero " + i + " took too long: waits a turn" );
				if (h == asked) EarlyChoice.waitTurn( h );
				else            EarlyChoice.choose( h, CoopInput.waitIntent() );
				//one after the other: the next one may be asked now
				break;
			}
		}
		tell();
	}

	/** host: true if the time of this player was over a moment ago, their choice may still be on its way */
	public static boolean justOver( Hero h ){
		int seat = Party.indexOf( h );
		return mode() != Mode.OFF && seat >= 0 && overAt[seat] != 0 && System.nanoTime() - overAt[seat] < 1500000000L;
	}

	/*
	 * What the players see, on every device
	 */

	private static final float[] shownLeft = new float[Party.MAX_HEROES];
	private static final float[] shownTotal = new float[Party.MAX_HEROES];
	private static long shownAt;

	private static void tell(){
		StringBuilder key = new StringBuilder();
		float[] left = new float[clocks.length], total = new float[clocks.length];
		for (int i = 0; i < clocks.length; i++){
			Clock c = clocks[i];
			if (c == null || !c.running) continue;
			total[i] = c.limit;
			left[i] = Math.max( 0.01f, c.limit - c.passed );
			key.append( i ).append( ':' ).append( c.moment ).append( ':' ).append( c.limit ).append( ' ' );
		}
		show( left, total );
		if (key.toString().equals( told )) return;
		told = key.toString();
		Bundle b = NetSession.message( "clock" );
		b.put( "left", left );
		b.put( "total", total );
		NetHost.tellClock( b );
	}

	/** client: the host's clocks */
	public static void received( Bundle b ){
		float[] left = b.getFloatArray( "left" ), total = b.getFloatArray( "total" );
		if (left == null || total == null || left.length != shownLeft.length || total.length != shownTotal.length) return;
		show( left, total );
	}

	private static void show( float[] left, float[] total ){
		System.arraycopy( left, 0, shownLeft, 0, left.length );
		System.arraycopy( total, 0, shownTotal, 0, total.length );
		shownAt = System.nanoTime();
	}

	public static void clearShown(){
		java.util.Arrays.fill( shownTotal, 0 );
	}

	/** seconds this player still has, -1 if their clock doesn't run */
	public static float left( int seat ){
		if (seat < 0 || seat >= shownTotal.length || shownTotal[seat] <= 0) return -1;
		return Math.max( 0, shownLeft[seat] - (System.nanoTime() - shownAt) / 1e9f );
	}

	public static float total( int seat ){
		return shownTotal[seat];
	}
}

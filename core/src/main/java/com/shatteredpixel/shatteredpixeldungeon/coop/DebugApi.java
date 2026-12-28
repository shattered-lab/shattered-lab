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

import com.shatteredpixel.shatteredpixeldungeon.coop.net.WndRemote;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetEvents;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.watabou.utils.PointF;
import com.watabou.noosa.Camera;
import com.watabou.utils.Point;
import com.watabou.input.PointerEvent;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGameLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndCoopBalance;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetHost;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetBag;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetChat;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetClient;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.PingButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Group;
import com.watabou.noosa.RenderedText;
import com.watabou.noosa.Visual;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Testing only: drives the game from a script instead of clicking on the screen. Off unless the desktop
 * build is started with -Dspd.coop.debugport=PORT, then it listens on 127.0.0.1 only. One command per
 * line, one answer line each (e.g. with "nc 127.0.0.1 PORT"):
 *   state                  heroes, turn, actions, ping and backpack as one line
 *   buttons                the labels of all clickable buttons on the screen, equal ones numbered (#1, #2 ...)
 *   click TEXT[#N]         clicks the first (or N-th) button whose label contains TEXT
 *   touch X Y              a tap on a point of the screen in pixels, e.g. on the entries of a list
 *   tap CELL | rel DX DY   a tap on a cell, or relative to the own hero
 *   ping CELL | chat TEXT  point at a cell / write to the partner, like the buttons do
 *   ff on|off | resume     fast forward, the resume button
 *   info                   the own hero's surroundings: entrance, exit, nearest enemy, item, unexplored cell (for scripts
 *                          which play, see tools/coop-test/play_level.py)
 *   skip CELL              leaves a target out of "info" for a minute
 *   hero N | world         one hero in detail / depth, gold, energy, time, boss phase and all mobs
 *   lastlog [N]            the last N game log lines (default 5), separated by " | "
 * Host only, while the game waits for input (to set up test situations):
 *   sethp N HP | place N CELL | down N   a hero's health / position / knocks it down
 *   give N CLASS [QTY]     an item for hero N, CLASS relative to ...items (e.g. potions.PotionOfHealing)
 *   spawn CLASS CELL       a mob, CLASS relative to ...actors.mobs (e.g. Rat)
 *   timebubble N TURNS     time stops for TURNS turns, like a swiftthistle under hero N
 *   clearmobs              removes all enemies of the level, so a test only meets the ones it spawns
 *   mobhp CELL HP [HT]     health (and maximum, default HP) of the mob on a cell, e.g. so that both heroes can hit it
 *   damage CELL DMG        hits the mob on a cell through its own damage(), bosses change their phase as usual
 *   gold N | energy N | descend [DEPTH]   sets the party's gold / alchemy energy / both heroes to the next (or given) depth
 *   item ID [ACTION]       uses an item of the own hero like its menu does (also on the client)
 *   answer | rest | restfull   answers the window in front like the autopilot / waits a turn / rests until healed
 *   type TEXT              fills the text field of the window in front
 *   hold X Y MS            a finger which stays on a point of the screen
 *   wtap PANE X Y | wscroll PANE Y    taps into / scrolls a list of the host's window (client)
 *   bag | close            opens the backpack / closes all windows like the back key
 *   shot FILE              the screen as a png file
 *   talents | talent NAME  the talents with free points / puts one into a talent
 *   look [RX RY] | items | read | slot ID | search    what a player sees around the own hero, the own backpack with
 *                          the actions, the texts of the window in front (lines end with \\u0001), picks an item in a window
 */
public class DebugApi {

	public static void startIfEnabled(){
		int port = Integer.getInteger( "spd.coop.debugport", 0 );
		if (port <= 0) return;
		Thread t = new Thread( () -> {
			try (ServerSocket server = new ServerSocket( port, 4, InetAddress.getLoopbackAddress() )){
				while (true){
					//one thread per connection, a script may keep its connection open while others ask
					Socket s = server.accept();
					Thread c = new Thread( () -> serve( s ), "debug api client" );
					c.setDaemon( true );
					c.start();
				}
			} catch (Exception e){
				Net.debug( "debug api stopped: " + e );
			}
		}, "debug api" );
		t.setDaemon( true );
		t.start();
	}

	private static void serve( Socket s ){
		try (Socket socket = s){
			BufferedReader in = new BufferedReader( new InputStreamReader( socket.getInputStream(), StandardCharsets.UTF_8 ) );
			PrintWriter out = new PrintWriter( socket.getOutputStream(), true );
			String line;
			while ((line = in.readLine()) != null){
				out.println( run( line.trim() ) );
			}
		} catch (Exception e){
			Net.debug( "debug api: " + e );
		}
	}

	//runs a command on the render thread, where the game's input normally happens
	private static String run( String line ){
		if (line.isEmpty()) return "";
		final String[] result = { "timeout" };
		CountDownLatch done = new CountDownLatch( 1 );
		Game.runOnRenderThread( () -> {
			try {
				result[0] = execute( line );
			} catch (Exception e){
				result[0] = "error " + e;
			}
			done.countDown();
		} );
		try {
			done.await( 5, TimeUnit.SECONDS );
		} catch (InterruptedException e){
			return "interrupted";
		}
		return result[0];
	}

	private static String execute( String line ){
		String[] w = line.split( "\\s+", 2 );
		String cmd = w[0].toLowerCase( Locale.ROOT );
		String arg = w.length > 1 ? w[1] : "";
		switch (cmd){
			case "auto":
				AutoPilot.human = arg.trim().equals( "human" );
				AutoPilot.on = AutoPilot.human || arg.trim().equals( "on" );
				return "ok";
			case "party":
				return java.util.Arrays.toString( Net.isHost() ? NetHost.party() : NetClient.party ) + "|"
						+ java.util.Arrays.toString( Net.isHost() ? NetHost.partyBots() : NetClient.partyBots );
			case "state":
				return state();
			case "touch":
				//a tap on a point of the screen, for parts which are no buttons (lists)
				String[] pt = arg.trim().split( "\\s+" );
				int tx = Integer.parseInt( pt[0] ), ty = Integer.parseInt( pt[1] );
				PointerEvent.addPointerEvent( new PointerEvent( tx, ty, 0, PointerEvent.Type.DOWN ) );
				PointerEvent.addPointerEvent( new PointerEvent( tx, ty, 0, PointerEvent.Type.UP ) );
				return "ok";
			case "hold":
				String[] hp = arg.trim().split( "\\s+" );
				final int hx = Integer.parseInt( hp[0] ), hy = Integer.parseInt( hp[1] ), ms = Integer.parseInt( hp[2] );
				PointerEvent.addPointerEvent( new PointerEvent( hx, hy, 0, PointerEvent.Type.DOWN ) );
				new Thread( () -> {
					try { Thread.sleep( ms ); } catch (InterruptedException e) { }
					Game.runOnRenderThread( () -> PointerEvent.addPointerEvent( new PointerEvent( hx, hy, 0, PointerEvent.Type.UP ) ) );
				} ).start();
				return "ok";
			case "type": case "wtap": case "wscroll":
				for (Gizmo g : ShatteredPixelDungeon.scene().membersCopy()){
					String[] wa = arg.trim().split( "\\s+" );
					if (cmd.equals( "type" ) && g instanceof WndTextInput){
						((WndTextInput) g).type( arg );
						return "ok";
					} else if (cmd.equals( "wtap" ) && g instanceof WndRemote){
						((WndRemote) g).tapPane( Integer.parseInt( wa[0] ), Float.parseFloat( wa[1] ), Float.parseFloat( wa[2] ) );
						return "ok";
					} else if (cmd.equals( "wscroll" ) && g instanceof WndRemote){
						((WndRemote) g).scrollPane( Integer.parseInt( wa[0] ), Float.parseFloat( wa[1] ) );
						return "ok";
					}
				}
				return "no window";
			case "buttons":
				StringBuilder sb = new StringBuilder();
				ArrayList<String> seen = new ArrayList<>();
				for (Button b : buttons()){
					String l = label( b );
					int n = 0;
					for (String s : seen) if (s.equals( l )) n++;
					seen.add( l );
					sb.append( l ).append( n > 0 || count( l ) > 1 ? "#" + n : "" ).append( " | " );
				}
				return sb.toString();
			case "click":
				int nth = 0;
				int hash = arg.lastIndexOf( '#' );
				if (hash >= 0 && arg.substring( hash + 1 ).matches( "\\d+" )){
					nth = Integer.parseInt( arg.substring( hash + 1 ) );
					arg = arg.substring( 0, hash );
				}
				for (Button b : buttons()){
					if (label( b ).toLowerCase( Locale.ROOT ).contains( arg.toLowerCase( Locale.ROOT ) ) && nth-- == 0){
						click( b );
						return "ok " + label( b );
					}
				}
				return "no button " + arg;
			case "tap":
				GameScene.handleCell( Integer.parseInt( arg ) );
				return "ok";
			case "rel":
				String[] d = arg.split( "\\s+" );
				Hero me = Party.viewer();
				int cell = me.pos + Integer.parseInt( d[0] ) + Integer.parseInt( d[1] ) * Dungeon.level.width();
				GameScene.handleCell( cell );
				return "ok " + cell;
			case "ping":
				PingButton.choose();
				GameScene.handleCell( Integer.parseInt( arg ) );
				return "ok";
			case "chat":
				NetChat.sendChat( arg );
				return "ok";
			case "ff":
				CoopRules.setFastForward( arg.equals( "on" ) );
				return "ok";
			case "resume":
				CoopInput.resume();
				return "ok";
			case "info":
				return info();
			case "skip":
				AutoPilot.skip( Integer.parseInt( arg ) );
				return "ok";
			case "answer":
				return AutoPilot.answerWindows( Party.viewer() ) ? "answered" : "none";
			case "rest":
				CoopInput.rest( false );
				return "ok";
			case "waitpick":
				CoopInput.waitOrPickup();
				return "ok";
			case "restfull":
				CoopInput.rest( true );
				return "ok";
			case "outdated":
				return GameScene.outdated();
			case "sprite": {
				//where the picture of a hero is, in cells: to measure how evenly it walks
				Hero drawn = Party.get( Integer.parseInt( arg.trim() ) );
				if (drawn == null || drawn.sprite == null) return "none";
				float size = com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.SIZE;
				return drawn.sprite.center().x / size + " " + drawn.sprite.center().y / size + " " + drawn.pos;
			}
			case "hero":
				return hero( Party.get( Integer.parseInt( arg.trim() ) ) );
			case "world":
				return world();
			case "lastlog":
				return DebugLog.lastGameLog( arg.trim().isEmpty() ? 5 : Integer.parseInt( arg.trim() ) );
			case "item":
				String[] ia = arg.trim().split( "\\s+" );
				Item it = CoopInput.findItem( Party.viewer(), Integer.parseInt( ia[0] ) );
				if (it == null) return "no item " + ia[0];
				CoopInput.item( it, ia.length > 1 ? ia[1] : null );
				return "ok " + it.getClass().getSimpleName();
			case "sethp": case "place": case "down": case "give": case "spawn": case "mobhp": case "damage": case "clearmobs": case "kill": case "pot": case "timebubble": case "gold": case "energy": case "descend": case "testlevel":
				if (!Net.isHost() && Net.isOnline()) return "host only";
				if (!Actor.threadWaiting()) return "busy";
				//the thread also sleeps during an attack animation, a target which vanishes then never ends the turn
				if (!cmd.equals( "sethp" ) && !cmd.equals( "descend" )
						&& !(Actor.currentActor() instanceof Hero && ((Hero) Actor.currentActor()).ready)) return "busy";
				String r = setup( cmd, arg.trim().split( "\\s+" ) );
				for (Hero h : Party.heroes) h.refreshVisibleEnemies();
				Dungeon.observe();
				GameScene.updateFog();
				if (Net.isHost()) NetHost.markDirty();
				return r;
			case "balance":
				//the values of the running game, or the one given
				StringBuilder bal = new StringBuilder();
				for (BalanceParam p : BalanceParam.values()){
					if (arg.isEmpty() || p.key().contains( arg.trim().toLowerCase() )){
						bal.append( p.key() ).append( '=' ).append( p.get() ).append( ' ' );
					}
				}
				return bal.toString();
			case "evstats":
				synchronized (NetEvents.applied){
					return NetEvents.applied.toString();
				}
			case "size":
				//like turning the phone
				String[] wh = arg.trim().split( "\\s+" );
				com.badlogic.gdx.Gdx.graphics.setWindowedMode( Integer.parseInt( wh[0] ), Integer.parseInt( wh[1] ) );
				return "ok";
			case "background": {
				//like leaving the app on a phone: nothing is drawn meanwhile, the other threads go on
				final int away = Integer.parseInt( arg.trim() );
				Game.runOnRenderThread( () -> {
					com.badlogic.gdx.Gdx.app.getApplicationListener().pause();
					try { Thread.sleep( away * 1000L ); } catch (InterruptedException e) { }
					com.badlogic.gdx.Gdx.app.getApplicationListener().resume();
				} );
				return "ok";
			}
			case "look":
				return look( arg.trim() );
			case "items":
				return items( Party.viewer() );
			case "read":
				return texts();
			case "timer": {
				//timer <mode 0-3> <seconds>: like the window of the host. Without arguments: the clocks
				String[] t = arg.trim().split( " " );
				if (t.length == 2){
					BalanceParam.TURN_TIMER.set( Integer.parseInt( t[0] ) );
					BalanceParam.TURN_SECONDS.set( Integer.parseInt( t[1] ) );
				}
				StringBuilder c = new StringBuilder( TurnTimer.describe( TurnTimer.mode(), BalanceParam.TURN_SECONDS.get() ) );
				for (int i = 0; i < Party.size(); i++) c.append( String.format( java.util.Locale.ENGLISH, " | %d %.2f/%.2f", i, TurnTimer.left( i ), TurnTimer.total( i ) ) );
				return c.append( " | time " ).append( com.shatteredpixel.shatteredpixeldungeon.Statistics.duration + com.shatteredpixel.shatteredpixeldungeon.actors.Actor.now() ).toString();
			}
			case "slot":
				for (Button b : buttons()){
					if (b instanceof ItemSlot && inWindow( b ) && ((ItemSlot) b).item() != null
							&& ((ItemSlot) b).item().itemId() == Integer.parseInt( arg.trim() )){
						click( b );
						return "ok " + ((ItemSlot) b).item().name();
					}
				}
				return "no slot " + arg;
			case "talents":
				return talents( Party.viewer(), null );
			case "talent":
				return talents( Party.viewer(), arg.trim() );
			case "search":
				CoopInput.search();
				return "ok";
			case "shot": {
				//the screen as a png file, also while the window is hidden
				int sw = com.badlogic.gdx.Gdx.graphics.getBackBufferWidth(), sh = com.badlogic.gdx.Gdx.graphics.getBackBufferHeight();
				com.badlogic.gdx.graphics.glutils.FrameBuffer fbo = new com.badlogic.gdx.graphics.glutils.FrameBuffer(
						com.badlogic.gdx.graphics.Pixmap.Format.RGB888, sw, sh, false );
				fbo.begin();
				com.badlogic.gdx.Gdx.gl.glScissor( 0, 0, sw, sh );
				com.badlogic.gdx.Gdx.gl.glClear( com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT );
				ShatteredPixelDungeon.scene().draw();
				com.badlogic.gdx.graphics.Pixmap shot = com.badlogic.gdx.graphics.Pixmap.createFromFrameBuffer( 0, 0, sw, sh );
				fbo.end();
				com.badlogic.gdx.graphics.PixmapIO.writePNG( com.badlogic.gdx.Gdx.files.absolute( arg.trim() ), shot, -1, true );
				shot.dispose();
				fbo.dispose();
				return "ok " + sw + "x" + sh;
			}
			case "invite":
				//the own invitation, or remembers one for the button "last invite"
				if (arg.isEmpty()) return NetHost.invite().encode();
				SPDSettings.coopLastInvite( arg.trim() );
				return "ok";
			case "camera":
				//where the camera looks, and whether the player moved it by hand
				return "scroll=" + Math.round( Camera.main.scroll.x ) + "," + Math.round( Camera.main.scroll.y )
						+ " userMoved=" + Camera.main.userMoved;
			case "shift":
				//like dragging the map with a finger
				String[] sa = arg.trim().split( "\\s+" );
				Camera.main.shift( new PointF( Float.parseFloat( sa[0] ), Float.parseFloat( sa[1] ) ) );
				return "ok";
			case "inscribe": {
				//inscribe N GLYPH: a glyph on the armor of hero N (relative to items.armor.glyphs)
				if (!Net.isHost() && Net.isOnline()) return "host only";
				String[] ia2 = arg.trim().split( "\\s+" );
				Hero ih = Party.get( Integer.parseInt( ia2[0] ) );
				Object glyph = Reflection.newInstance( Reflection.forName( "com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs." + ia2[1] ) );
				if (ih == null || ih.belongings.armor() == null || !(glyph instanceof Armor.Glyph)) return "no";
				ih.belongings.armor().inscribe( (Armor.Glyph) glyph );
				if (Net.isHost()) NetHost.markDirty();
				return "ok";
			}
			case "freeze":
				//stops the drawing for some seconds, to test HangWatch
				final int seconds = Integer.parseInt( arg.trim() );
				Game.runOnRenderThread( () -> {
					try { Thread.sleep( seconds * 1000L ); } catch (InterruptedException e) { }
				} );
				return "ok";
			case "dew": {
				//dew N [DROPS]: the dew in hero N's waterskin, filled with DROPS first
				String[] da = arg.trim().split( "\\s+" );
				Waterskin skin = Party.get( Integer.parseInt( da[0] ) ).belongings.getItem( Waterskin.class );
				if (skin == null) return "no waterskin";
				if (da.length > 1){
					skin.addDew( Integer.parseInt( da[1] ) );
					if (Net.isHost()) NetHost.markDirty();
				}
				return "dew=" + skin.volume();
			}
			case "recipes": {
				//how many pages of the alchemy guide this device knows
				int read = 0;
				for (String page : Document.ALCHEMY_GUIDE.pageNames()){
					if (Document.ALCHEMY_GUIDE.isPageRead( page )) read++;
				}
				return read + "/" + Document.ALCHEMY_GUIDE.pageNames().size();
			}
			case "ballog":
				//the last lines of the balance log, or those of one kind
				return BalanceLog.lastLines( arg.trim() );
			case "taplog":
				//a real tap on the game log, through the input queue
				Point point = GameScene.logTapPoint();
				if (point == null) return "no log";
				PointerEvent.addPointerEvent( new PointerEvent( point.x, point.y, 90, PointerEvent.Type.DOWN ) );
				PointerEvent.addPointerEvent( new PointerEvent( point.x, point.y, 90, PointerEvent.Type.UP ) );
				return "ok";
			case "wnd":
				//windows without a way through the buttons of a scene
				Window wnd = arg.trim().equals( "log" ) ? new WndGameLog() : arg.trim().equals( "timer" ) ? new com.shatteredpixel.shatteredpixeldungeon.windows.WndTurnTimer( Party.inRun() ) : new WndCoopBalance();
				ShatteredPixelDungeon.scene().addToFront( wnd );
				return "ok";
			case "bag":
				GameScene.show( new WndBag( Party.viewer().belongings.backpack ) );
				return "ok";
			case "close":
				for (Gizmo g : ShatteredPixelDungeon.scene().membersCopy()){
					//like the back key: a window of the host is closed there too
					if (g instanceof Window) ((Window) g).onBackPressed();
				}
				return "ok";
			default:
				return "unknown " + cmd;
		}
	}

	private static String state(){
		StringBuilder sb = new StringBuilder();
		sb.append( "scene=" ).append( ShatteredPixelDungeon.scene().getClass().getSimpleName() );
		sb.append( " net=" ).append( Net.mode ).append( " me=" ).append( Net.localHeroIndex );
		if (Net.isClient()) sb.append( " turn=" ).append( NetClient.currentTurn() );
		sb.append( " partnerTurn=" ).append( Net.partnerTurn() );
		sb.append( " ff=" ).append( SPDSettings.coopFastForward() );
		if (Party.inRun() && Dungeon.level != null){
			sb.append( " depth=" ).append( Dungeon.depth ).append( " w=" ).append( Dungeon.level.width() );
			sb.append( " ping=" ).append( NetChat.partnerPing() ).append( " partnerBag=" ).append( NetBag.partnerOpen() );
			for (Hero h : Party.heroes){
				sb.append( " | h" ).append( Party.indexOf( h ) ).append( ' ' ).append( h.heroClass )
						.append( " pos=" ).append( h.pos ).append( " hp=" ).append( h.HP ).append( '/' ).append( h.HT )
						.append( " lvl=" ).append( h.lvl ).append( " exp=" ).append( h.exp )
						.append( " ready=" ).append( h.ready ).append( " downed=" ).append( h.isDowned() )
						.append( " act=" ).append( action( h.curAction ) ).append( " last=" ).append( action( h.lastAction ) );
			}
		}
		if (GameScene.cellPromptActive()) sb.append( " | prompt=cell" );
		StringBuilder wnd = new StringBuilder();
		for (Gizmo g : ShatteredPixelDungeon.scene().membersCopy()){
			if (g instanceof Window) wnd.append( g.getClass().getSimpleName().isEmpty() ? g.getClass().getSuperclass().getSimpleName() : g.getClass().getSimpleName() ).append( ',' );
		}
		if (wnd.length() > 0) sb.append( " | windows=" ).append( wnd );
		return sb.toString();
	}

	private static String info(){
		if (!Party.inRun() || Dungeon.level == null || !(ShatteredPixelDungeon.scene() instanceof GameScene)) return "none";
		Hero me = Party.viewer();
		Hero partner = Party.partnerNear( me );
		int[] dist = AutoPilot.distances( me );
		LevelTransition exit = Dungeon.level.getTransition( LevelTransition.Type.REGULAR_EXIT );
		int exitCell = exit != null ? exit.cell() : -1;
		LevelTransition entrance = Dungeon.level.getTransition( LevelTransition.Type.REGULAR_ENTRANCE );
		Mob seen = AutoPilot.nearestEnemy( me, true );
		Mob any = AutoPilot.nearestEnemy( me, false );
		int heap = AutoPilot.nearestHeap( me );
		return "depth=" + Dungeon.depth + " pos=" + me.pos + " hp=" + me.HP + "/" + me.HT
				+ " entrance=" + (entrance != null ? entrance.cell() : -1)
				+ " exit=" + exitCell + " exitDist=" + (exitCell >= 0 ? dist[exitCell] : -1)
				+ " enemy=" + mob( seen ) + " enemyAny=" + mob( any )
				+ " heap=" + heap + " unexplored=" + AutoPilot.nearestUnexplored( me )
				+ " partner=" + (partner != null ? partner.pos : -1)
				+ " partnerDowned=" + (partner != null && partner.isDowned())
				+ " partnerExitDist=" + (partner != null && exitCell >= 0 ? Dungeon.level.distance( partner.pos, exitCell ) : -1);
	}

	private static String setup( String cmd, String[] a ){
		switch (cmd){
			case "sethp":
				Party.get( Integer.parseInt( a[0] ) ).HP = Integer.parseInt( a[1] );
				return "ok";
			case "place":
				//the cell itself if it's free and walkable, otherwise the nearest one which is
				Hero ph = Party.get( Integer.parseInt( a[0] ) );
				int cell = Integer.parseInt( a[1] );
				if (!Dungeon.level.passable[cell] || (Actor.findChar( cell ) != null && Actor.findChar( cell ) != ph)){
					cell = CoopLevels.cellNear( Dungeon.level, cell, ph );
				}
				ScrollOfTeleportation.appear( ph, cell );
				return "ok " + cell;
			case "down":
				Hero h = Party.get( Integer.parseInt( a[0] ) );
				h.HP = 0;
				h.die( DebugApi.class );
				return "ok";
			case "give":
				Item item = (Item) Reflection.newInstance( Reflection.forName(
						"com.shatteredpixel.shatteredpixeldungeon." + (a[1].startsWith( "plants." ) ? "" : "items.") + a[1] ) );
				if (item == null) return "no item " + a[1];
				if (a.length > 2) item.quantity( Integer.parseInt( a[2] ) );
				//"raw": as found, unidentified and cursed
				if (a.length > 3 && a[3].equals( "raw" )) item.cursed = true;
				else item.identify();
				item.collect( Party.get( Integer.parseInt( a[0] ) ).belongings.backpack );
				Item.updateQuickslot();
				return "ok " + item.itemId();
			case "spawn":
				Mob m = (Mob) Reflection.newInstance( Reflection.forName(
						"com.shatteredpixel.shatteredpixeldungeon.actors.mobs." + a[0] ) );
				if (m == null) return "no mob " + a[0];
				int at = Integer.parseInt( a[1] );
				if (!Dungeon.level.passable[at] || Actor.findChar( at ) != null) at = CoopLevels.cellNear( Dungeon.level, at, null );
				m.pos = at;
				GameScene.add( m );
				return "ok " + m.id();
			case "timebubble":
				Buff.affect( Party.get( Integer.parseInt( a[0] ) ), Swiftthistle.TimeBubble.class ).reset( Integer.parseInt( a[1] ) );
				return "ok";
			case "clearmobs":
				int n = 0;
				for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
					if (mob.alignment != Char.Alignment.ENEMY) continue;
					mob.destroy();
					if (mob.sprite != null) mob.sprite.killAndErase();
					n++;
				}
				return "ok " + n;
			case "mobhp":
				Char ch = Actor.findChar( Integer.parseInt( a[0] ) );
				if (!(ch instanceof Mob)) return "no mob";
				ch.HP = Integer.parseInt( a[1] );
				ch.HT = a.length > 2 ? Integer.parseInt( a[2] ) : ch.HP;
				return "ok";
			case "kill":
				Char dying = Actor.findChar( Integer.parseInt( a[0] ) );
				if (!(dying instanceof Mob)) return "no mob";
				dying.HP = 0;
				dying.die( DebugApi.class );
				return "ok";
			case "damage":
				//through the mob's own damage(), so bosses change their phase like after a hit
				Char victim = Actor.findChar( Integer.parseInt( a[0] ) );
				if (!(victim instanceof Mob)) return "no mob";
				victim.damage( Integer.parseInt( a[1] ), DebugApi.class );
				return "ok " + victim.HP;
			case "gold":
				Dungeon.gold = Integer.parseInt( a[0] );
				return "ok";
			case "energy":
				Dungeon.energy = Integer.parseInt( a[0] );
				return "ok";
			case "pot": {
				int potCell = Integer.parseInt( a[0] );
				Level.set( potCell, Terrain.ALCHEMY );
				GameScene.updateMap( potCell );
				return "ok";
			}
			case "descend":
				LevelTransition exit = Dungeon.level.getTransition( LevelTransition.Type.REGULAR_EXIT );
				//optionally straight to a deeper floor, e.g. a boss floor; also from floors without a usable exit
				//(a boss arena): the transition starts where the hero stands
				if ((a.length > 0 && !a[0].isEmpty()) || exit == null){
					int depth = a.length > 0 && !a[0].isEmpty() ? Integer.parseInt( a[0] ) : Dungeon.depth + 1;
					//a second number is the branch, e.g. "descend 11 1" for the mine of the blacksmith
					int branch = a.length > 1 ? Integer.parseInt( a[1] ) : 0;
					exit = new LevelTransition( Dungeon.level, exit != null ? exit.cell() : Party.viewer().pos,
							LevelTransition.Type.REGULAR_EXIT, depth, branch, LevelTransition.Type.REGULAR_ENTRANCE );
				}
				Level.beforeTransition();
				Party.transitionLeader = Party.viewer();
				InterlevelScene.curTransition = exit;
				InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
				Game.switchScene( InterlevelScene.class );
				return "ok";
		}
		return "unknown " + cmd;
	}

	private static String hero( Hero h ){
		if (h == null) return "none";
		StringBuilder sb = new StringBuilder( "h" + Party.indexOf( h ) + " " + h.heroClass + " pos=" + h.pos
				+ " hp=" + h.HP + "/" + h.HT + " shield=" + h.shielding() + " lvl=" + h.lvl + " exp=" + h.exp
				+ " str=" + h.STR() + " alive=" + h.isAlive() + " downed=" + h.isDowned() + " ready=" + h.ready
				+ " time=" + h.cooldown() + " buffs=" );
		for (Buff b : h.buffs()) sb.append( b.getClass().getSimpleName() ).append( ',' );
		sb.append( " items=" );
		for (Item i : h.belongings) sb.append( i.getClass().getSimpleName() ).append( 'x' ).append( i.quantity() )
				.append( '#' ).append( i.itemId() ).append( ',' );
		return sb.toString();
	}

	private static String world(){
		if (!Party.inRun() || Dungeon.level == null) return "none";
		StringBuilder sb = new StringBuilder( "depth=" + Dungeon.depth + " gold=" + Dungeon.gold + " energy=" + Dungeon.energy
				//game time: saving moves the actors' time into Statistics.duration
				+ " now=" + Actor.now() + " time=" + (Statistics.duration + Actor.now())
				+ " current=" + (Actor.currentActor() == null ? "-" : Actor.currentActor().getClass().getSimpleName())
				+ (Dungeon.level instanceof PrisonBossLevel ? " boss=" + ((PrisonBossLevel) Dungeon.level).state() : "")
				+ " mobs=" );
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			sb.append( m.getClass().getSimpleName() ).append( '@' ).append( m.pos ).append( ':' ).append( m.HP )
					.append( '/' ).append( m.HT ).append( ':' ).append( m.alignment ).append( '[' );
			for (Buff b : m.buffs()) sb.append( b.getClass().getSimpleName() ).append( ';' );
			sb.append( "]" );
			if (m.sprite != null) sb.append( "pose=" ).append( m.sprite.pose() ).append( m.sprite.flipHorizontal ? "<" : ">" );
			sb.append( "," );
		}
		return sb.toString();
	}

	private static final char LINE = '\u0001';

	//only what the player can see on the screen too: no secrets, nobody outside of the view
	private static String look( String arg ){
		if (!Party.inRun() || Dungeon.level == null || !(ShatteredPixelDungeon.scene() instanceof GameScene)) return "none";
		Level l = Dungeon.level;
		int w = l.width();
		Hero me = Party.viewer();
		String[] a = arg.split( "\\s+" );
		int rx = a.length > 1 ? Integer.parseInt( a[0] ) : 14, ry = a.length > 1 ? Integer.parseInt( a[1] ) : 9;
		int mx = me.pos % w, my = me.pos / w;
		int x0 = Math.max( 0, mx - rx ), x1 = Math.min( w - 1, mx + rx );
		int y0 = Math.max( 0, my - ry ), y1 = Math.min( l.height() - 1, my + ry );
		StringBuilder sb = new StringBuilder(), list = new StringBuilder();
		sb.append( "w=" ).append( w ).append( " depth=" ).append( Dungeon.depth ).append( " gold=" ).append( Dungeon.gold ).append( LINE );
		sb.append( "map x=" ).append( x0 ).append( ".." ).append( x1 ).append( " y=" ).append( y0 ).append( ".." ).append( y1 ).append( LINE );
		char next = 'a';
		for (int y = y0; y <= y1; y++){
			for (int x = x0; x <= x1; x++){
				int c = x + y * w;
				Char ch = Actor.findChar( c );
				Heap heap = l.heaps.get( c );
				Trap trap = l.traps.get( c );
				if (ch instanceof Hero){
					sb.append( ch == me ? '@' : (char) ('1' + Party.indexOf( (Hero) ch )) );
				} else if (ch != null && l.heroFOV[c] && ch.invisible <= 0){
					sb.append( next );
					list.append( next ).append( " = " ).append( ch.name() ).append( " (" ).append( x ).append( ',' ).append( y ).append( ") hp " )
							.append( ch.HP ).append( '/' ).append( ch.HT ).append( ' ' ).append( ch.alignment )
							.append( ch instanceof Mob && ((Mob) ch).state == ((Mob) ch).SLEEPING ? " asleep" : "" ).append( LINE );
					next = next == 'z' ? 'A' : (char) (next + 1);
				} else if (!l.visited[c] && !l.mapped[c]) sb.append( ' ' );
				else if (heap != null && (heap.seen || l.heroFOV[c])){
					sb.append( '!' );
					list.append( "! = " ).append( heap.title() ).append( " (" ).append( x ).append( ',' ).append( y ).append( ") " )
							.append( heap.type ).append( LINE );
				} else if (l.plants.get( c ) != null){
					sb.append( '*' );
					list.append( "* = " ).append( l.plants.get( c ).name() ).append( " (" ).append( x ).append( ',' ).append( y ).append( ')' ).append( LINE );
				} else if (trap != null && trap.visible && trap.active){
					sb.append( '^' );
					list.append( "^ = " ).append( trap.name() ).append( " (" ).append( x ).append( ',' ).append( y ).append( ')' ).append( LINE );
				} else sb.append( tile( l.map[c] ) );
			}
			sb.append( LINE );
		}
		return sb.append( "things:" ).append( LINE ).append( list ).toString();
	}

	private static char tile( int t ){
		switch (t){
			case Terrain.WALL: case Terrain.WALL_DECO: case Terrain.SECRET_DOOR: return '#';
			case Terrain.DOOR: case Terrain.OPEN_DOOR: return '+';
			case Terrain.LOCKED_DOOR: case Terrain.CRYSTAL_DOOR: case Terrain.HERO_LKD_DR: return 'L';
			case Terrain.ENTRANCE: case Terrain.ENTRANCE_SP: return '<';
			case Terrain.EXIT: case Terrain.UNLOCKED_EXIT: return '>';
			case Terrain.LOCKED_EXIT: return 'X';
			case Terrain.WATER: return '~';
			case Terrain.HIGH_GRASS: case Terrain.FURROWED_GRASS: return '"';
			case Terrain.CHASM: return ':';
			case Terrain.BARRICADE: return 'B';
			case Terrain.WELL: return 'W';
			case Terrain.ALCHEMY: return 'P';
			case Terrain.SECRET_TRAP: return '.';
			default: return (Terrain.flags[t] & Terrain.PASSABLE) != 0 ? '.' : '%';
		}
	}

	private static String items( Hero h ){
		StringBuilder sb = new StringBuilder();
		for (Item i : h.belongings){
			sb.append( '#' ).append( i.itemId() ).append( ' ' ).append( i.title() );
			if (i.isEquipped( h )) sb.append( " [on]" );
			sb.append( " : " ).append( i.actions( h ) ).append( LINE );
		}
		return sb.toString();
	}

	//lists the talents, or puts a point into the one with this name
	private static String talents( Hero h, String pick ){
		StringBuilder sb = new StringBuilder();
		for (int t = 0; t < h.talents.size(); t++){
			int points = h.talentPointsAvailable( t + 1 );
			if (pick == null && points <= 0) continue;
			sb.append( "tier " ).append( t + 1 ).append( ", free points: " ).append( points ).append( LINE );
			for (java.util.Map.Entry<Talent, Integer> e : h.talents.get( t ).entrySet()){
				Talent talent = e.getKey();
				if (talent.name().equals( pick )){
					if (points <= 0 || e.getValue() >= talent.maxPoints()) return "no free point";
					CoopInput.talent( h, talent );
					return "ok";
				}
				sb.append( "  " ).append( talent.name() ).append( " = " ).append( talent.title() ).append( ' ' ).append( e.getValue() )
						.append( '/' ).append( talent.maxPoints() ).append( ": " ).append( talent.desc( false ).replace( '\n', ' ' ) ).append( LINE );
			}
		}
		return pick != null ? "no such talent" : sb.length() == 0 ? "no free points" : sb.toString();
	}

	private static String texts(){
		StringBuilder sb = new StringBuilder();
		for (Gizmo g : ShatteredPixelDungeon.scene().membersCopy()){
			if (g instanceof Window) texts( (Group) g, sb );
		}
		return sb.length() == 0 ? "no window" : sb.toString();
	}

	private static void texts( Group g, StringBuilder sb ){
		for (Gizmo m : g.membersCopy()){
			if (m == null || !m.visible) continue;
			if (m instanceof RenderedTextBlock && ((RenderedTextBlock) m).text() != null) sb.append( ((RenderedTextBlock) m).text().replace( '\n', LINE ) ).append( LINE );
			else if (m instanceof RenderedText) sb.append( ((RenderedText) m).text() ).append( ' ' );
			else if (m instanceof BitmapText) sb.append( ((BitmapText) m).text() ).append( ' ' );
			else if (m instanceof Group) texts( (Group) m, sb );
		}
	}

	private static String mob( Mob m ){
		return m == null ? "-" : m.pos + ":" + m.HP + ":" + m.getClass().getSimpleName();
	}

	private static String action( HeroAction a ){
		return a == null ? "-" : a.getClass().getSimpleName() + "@" + a.dst;
	}

	private static ArrayList<Button> buttons(){
		ArrayList<Button> result = new ArrayList<>();
		collect( ShatteredPixelDungeon.scene(), result );
		//windows in front first
		ArrayList<Button> front = new ArrayList<>();
		for (Button b : result) if (inWindow( b )) front.add( b );
		result.removeAll( front );
		front.addAll( result );
		return front;
	}

	private static void collect( Group g, ArrayList<Button> into ){
		for (Gizmo m : g.membersCopy()){
			if (m == null || !m.visible || !m.active) continue;
			if (m instanceof Button) into.add( (Button) m );
			if (m instanceof Group) collect( (Group) m, into );
		}
	}

	private static int count( String label ){
		int n = 0;
		for (Button b : buttons()) if (label( b ).equals( label )) n++;
		return n;
	}

	private static boolean inWindow( Gizmo g ){
		for (Group p = g.parent; p != null; p = p.parent){
			if (p instanceof Window) return true;
		}
		return false;
	}

	//the texts a remote window draws where the button is
	private static void textsOn( Group g, Button b, StringBuilder sb ){
		for (Gizmo m : g.membersCopy()){
			if (m instanceof RenderedText || m instanceof BitmapText){
				Visual v = (Visual) m;
				float x = v.x + v.width() / 2, y = v.y + v.height() / 2;
				if (x < b.left() || x > b.right() || y < b.top() || y > b.bottom()) continue;
				sb.append( sb.length() > 0 ? " " : "" ).append( m instanceof RenderedText ? ((RenderedText) m).text() : ((BitmapText) m).text() );
			} else if (m instanceof Group) textsOn( (Group) m, b, sb );
		}
	}

	private static String label( Button b ){
		if (b.parent != null && b.parent.parent instanceof WndRemote){
			StringBuilder sb = new StringBuilder();
			textsOn( (Group) b.parent.parent, b, sb );
			if (sb.length() > 0) return sb.toString();
		}
		if (b instanceof StyledButton && !((StyledButton) b).text().isEmpty()) return ((StyledButton) b).text();
		return b.getClass().getSimpleName().isEmpty() ? b.getClass().getSuperclass().getSimpleName() : b.getClass().getSimpleName();
	}

	private static void click( Button b ) {
		try {
			Method m = Button.class.getDeclaredMethod( "onClick" );
			m.setAccessible( true );
			m.invoke( b );
		} catch (Exception e){
			throw new RuntimeException( e );
		}
	}
}

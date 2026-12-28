/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * rule "Dew Draw", the fork's dew game (F Dungeon.dewDraw and Dungeon.pars, F Statistics.prevfloormoves,
 * F Level.cleared and currentmoves, F Mob.originalgen, explodeDew and explodeDewHigh, F HighGrass dew).
 *
 * With the rule, as in the fork:
 * - floor 1 holds the dew vial, the berries and a toadstool, and floor 2 the tinkerer (Tinkerer1), who takes
 *   the toadstool for one of two vial upgrades: WATER, or Dew Draw (SproutedState.dewWater, dewDraw);
 * - high grass gives dew one time in 3 (1/(3 - naturalism)), and with the sandals of nature also coloured dew.
 * Once the hero chose Dew Draw:
 * - each main dungeon floor has a move goal (sewers 500 + 50 x depth + 50 x secret doors, prison 500 + 50d + 20s,
 *   caves 400 + 50d + 20s, city 200 + 50d + 20s, halls 300 + 50d + 20s) and counts the hero's moves;
 * - when the last of the monsters a floor was made with dies (floors 3 to 24, not the boss floors), the floor is
 *   cleared and the moves left under the goal are kept; taking the stairs down from a floor not cleared keeps none;
 * - a new floor below 25 (not 21, not a boss floor) charges the hero with dew for 50 + those moves (at least 1);
 * - while charged, every kill bursts into dew on the 9 cells around it (violet 1 in 8, else red 1 in 2); the key
 *   monsters always shed a little (red 1 in 10, else yellow 1 in 3);
 * - floors get no new monsters until they are cleared (MobSpawner.act);
 * - BLESS upgrades one chosen item (DewVial), and the vial's description shows the moves, goal and charge.
 * Level.create, HighGrass.trample and MobSpawner.act handle floor creation, grass and respawns.
 * SproutedHooks handles enemy deaths, floor changes and hero turns.
 * Port notes: no warning window on the stairs and no dew drying up when the hero leaves (the fork's WndDescend);
 * the charge message shows only when a charge is given; a floor whose first monsters are all gone without
 * dying (turned into sheep, or made allies) counts as cleared at the hero's next move.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.AlbinoPiranha;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.GoldThief;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.KeyHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.GnollArcher;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.MossySkeleton;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.RedWraith;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blackberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blueberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Cloudberry;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Banner;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DewDraw extends ModRule {

	public static final String ID = "sprouted_dew_draw";

	@Override
	public String id() {
		return ID;
	}

	//the rule is on in this run and its pack is on
	public static boolean on() {
		return ModRules.on( ID ) && SproutedDew.on();
	}

	//the hero chose Dew Draw from the tinkerer (F Dungeon.dewDraw)
	public static boolean drawing() {
		if (!on()) return false;
		SproutedState s = SproutedState.peek();
		return s != null && s.dewDraw;
	}

	//what the tinkerer gives for Dew Draw (F WndTinkerer.selectUpgrade): a head start of 500 moves
	public static final int HEAD_START = 500;

	// ===== the floors =====

	//once-per-run placements on the first floors
	public static final String START = "dew_start", TINKERER = "dew_tinkerer";

	//the move goal of a floor (F SewerLevel/PrisonLevel/CavesLevel/CityLevel/HallsLevel.setPar)
	public static int goal( int depth, int secretDoors ) {
		if (depth <= 5)  return 500 + 50 * depth + 50 * secretDoors;
		if (depth <= 10) return 500 + 50 * depth + 20 * secretDoors;
		if (depth <= 15) return 400 + 50 * depth + 20 * secretDoors;
		if (depth <= 20) return 200 + 50 * depth + 20 * secretDoors;
		return 300 + 50 * depth + 20 * secretDoors;
	}

	public static int secretDoors( Level level ) {
		int n = 0;
		for (int i = 0; i < level.length(); i++) if (level.map[i] == Terrain.SECRET_DOOR) n++;
		return n;
	}

	//a floor of the main dungeon below the Library, not a boss floor and not a floor of the Boss Rush
	static boolean mainFloor( Level level ) {
		return Dungeon.branch == 0 && !(level instanceof LibraryLevel) && Dungeon.depth >= 1 && Dungeon.depth <= 24
				&& !Dungeon.bossLevel() && !BossRush.rushFloor();
	}

	//floors that can be cleared (F Mob.die: depth > 2, depth < 25, not a boss floor)
	public static boolean clearable( int depth ) {
		return depth >= 3 && depth <= 24 && !Dungeon.bossLevel( depth );
	}

	//new floors that charge the hero (F Dungeon.newLevel: depth < 25, not 21, not a boss floor)
	public static boolean chargeable( int depth ) {
		return depth < 25 && depth != 21 && !Dungeon.bossLevel( depth );
	}

	//the record of the floor the hero is on, or null
	public static SproutedState.Floor floorHere() {
		SproutedState s = SproutedState.peek();
		if (s == null || Dungeon.branch != 0 || Dungeon.level instanceof LibraryLevel || BossRush.rushFloor()) return null;
		return s.drawFloors.get( Dungeon.depth );
	}

	//the fork's regular monsters (F RegularLevel.createMobs marks them originalgen): hostile ones, not the piranhas,
	//statues and mimics that rooms place, not NPCs, bosses, minibosses or the rooted quest monsters
	public static boolean regular( Mob m ) {
		return m.alignment == Char.Alignment.ENEMY && !(m instanceof NPC) && !(m instanceof Mimic)
				&& !(m instanceof Statue) && !(m instanceof Piranha)
				&& !Char.hasProp( m, Char.Property.BOSS ) && !Char.hasProp( m, Char.Property.MINIBOSS )
				&& !Char.hasProp( m, Char.Property.IMMOVABLE );
	}

	// Floor creation (Level.create)

	public static void postCreate( Level level ) {
		if (!ModRules.on( ID )) return;
		if (Dungeon.hero() == null || !mainFloor( level )) return;
		SproutedState s = SproutedState.get();

		//the floor's goal and its own monsters, before anything else is placed on it (F setPar, originalgen)
		SproutedState.Floor f = new SproutedState.Floor();
		f.depth = Dungeon.depth;
		f.goal = goal( Dungeon.depth, secretDoors( level ) );
		ArrayList<Integer> ids = new ArrayList<>();
		for (Mob m : level.mobs) if (regular( m )) ids.add( m.id() );
		f.originals = new int[ids.size()];
		for (int i = 0; i < ids.size(); i++) f.originals[i] = ids.get( i );
		s.drawFloors.put( f.depth, f );

		//F SewerLevel.createItems: the vial and four berries (the moonberry once sprouted_items is in the game) and a
		//toadstool on floor 1, the tinkerer on floor 2
		if (Dungeon.depth == 1 && s.drop( START )) {
			ArrayList<Item> items = new ArrayList<>();
			items.add( new DewVial() );
			Item moon = KeyHooks.later( "items.Moonberry" );
			if (moon != null) items.add( moon );
			items.add( new Blueberry() );
			items.add( new Cloudberry() );
			items.add( new Blackberry() );
			items.add( new Toadstool() );
			for (Item it : items) {
				int cell = freeCell( level, false );
				if (cell != -1) level.drop( it, cell );
			}
		} else if (Dungeon.depth == 2 && s.drop( TINKERER )) {
			Tinkerer1 npc = new Tinkerer1();
			npc.pos = freeCell( level, true );
			if (npc.pos == -1) npc.pos = freeCell( level, false );
			if (npc.pos != -1) level.mobs.add( npc );
		}
	}

	//a free floor cell the hero can walk to from the entrance with no key and no searching (the fork's items land in
	//the floor's rooms); open asks for 8 neighbours that can be walked too, so a creature there blocks no way
	static int freeCell( Level level, boolean open ) {
		PathFinder.setMapSize( level.width(), level.height() );
		PathFinder.buildDistanceMap( level.entrance(), level.passable );
		int c = freeCell( level, open, true );
		//a floor with no stairs up to walk from: any free cell
		return c != -1 ? c : freeCell( level, open, false );
	}

	private static int freeCell( Level level, boolean open, boolean reachable ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < level.length(); i++) {
			if ((reachable && PathFinder.distance[i] == Integer.MAX_VALUE) || !free( level, i, open )) continue;
			if (open) {
				boolean room = true;
				for (int n : PathFinder.NEIGHBOURS8) {
					int c = i + n;
					room &= c >= 0 && c < level.length() && level.passable[c] && !level.avoid[c] && level.findMob( c ) == null;
				}
				if (!room) continue;
			}
			cells.add( i );
		}
		return cells.isEmpty() ? -1 : Random.element( cells );
	}

	private static boolean free( Level level, int c, boolean open ) {
		if (!level.passable[c] || level.solid[c] || level.avoid[c] || level.pit[c]) return false;
		int t = level.map[c];
		boolean floor = t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMPTY_SP || t == Terrain.GRASS
				|| t == Terrain.EMBERS;
		if (!open) floor |= t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS || t == Terrain.WATER;
		return floor && !transition( level, c ) && level.heaps.get( c ) == null && level.findMob( c ) == null
				&& level.traps.get( c ) == null && level.plants.get( c ) == null;
	}

	//Level.getTransition reads Dungeon.level, which is not set yet while a floor is made
	private static boolean transition( Level level, int c ) {
		Point p = new Point( c % level.width(), c / level.width() );
		for (LevelTransition t : level.transitions) if (t.inside( p )) return true;
		return false;
	}

	// ===== arrival on a floor (Dungeon.switchLevel) =====

	public static void onLevelSwitch( Level level ) {
		if (!ModRules.on( ID )) return;
		SproutedState s = SproutedState.peek();
		if (s == null || Dungeon.hero() == null) return;

		//the stairs down from a floor not cleared: its moves are lost (F Hero.actDescend)
		if (s.dewDraw && InterlevelScene.mode == InterlevelScene.Mode.DESCEND && Dungeon.branch == 0
				&& s.drawLastDepth != -1 && s.drawLastDepth == Dungeon.depth - 1) {
			SproutedState.Floor prev = s.drawFloors.get( s.drawLastDepth );
			if (prev != null && clearable( prev.depth ) && !prev.cleared) {
				prev.cleared = true;
				s.drawSpare = 0;
			}
		}
		s.drawLastDepth = Dungeon.branch == 0 && !(level instanceof LibraryLevel) ? Dungeon.depth : -1;

		//the first arrival on a new floor is the fork's newLevel: it charges the hero with dew
		SproutedState.Floor f = floorHere();
		if (f != null && !f.visited) {
			f.visited = true;
			if (s.dewDraw && chargeable( f.depth )) {
				for (Hero h : Party.heroes) Buff.prolong( h, Dewcharge.class, Dewcharge.DURATION + Math.max( s.drawSpare, 1 ) );
				GLog.p( Messages.get( DewDraw.class, "charged" ) );
			}
		}
	}

	// ===== every move of the hero (Hero.act, through PackClasses.act) =====

	public static void onHeroAct( Hero hero ) {
		SproutedState s = SproutedState.peek();
		if (s == null || !s.dewDraw) return;
		SproutedState.Floor f = floorHere();
		if (f == null) return;
		//first monsters gone without dying still clear the floor
		if (!f.cleared && f.originals.length > 0 && clearable( f.depth ) && !originalsLeft( Dungeon.level, f, null )) {
			clear( f, s );
		}
		//the moves of the floor, not of every hero on it
		if (Party.standing().indexOf( hero ) <= 0) f.moves++;
	}

	// ===== kills (Mob.die, through SproutedHooks.onEnemyDeath) =====

	//keyDropped: this kill dropped an ancient key (the fork's piranha sheds dew only then)
	public static void onEnemyDeath( Mob mob, boolean keyDropped ) {
		if (!ModRules.on( ID )) return;
		SproutedState s = SproutedState.peek();
		if (s == null || !s.dewDraw || Dungeon.hero() == null) return;
		Level level = Dungeon.level;

		//while charged every kill bursts into dew, but not the swarms a swarm splits into (F Mob.die)
		if (Dungeon.hero().buff( Dewcharge.class ) != null && !(mob instanceof Swarm && mob.EXP == 0)) {
			explodeHigh( level, mob.pos );
		}
		//the key monsters always shed a little dew (F GnollArcher, MossySkeleton, GoldThief, RedWraith,
		//AlbinoPiranha and Piranha .die)
		if (keyMonster( mob ) || (mob instanceof Piranha && keyDropped)) {
			explode( level, mob.pos );
		}

		SproutedState.Floor f = floorHere();
		if (f != null && !f.cleared && clearable( f.depth ) && !originalsLeft( level, f, mob )) {
			clear( f, s );
		}
	}

	static boolean keyMonster( Mob mob ) {
		return mob instanceof GnollArcher || mob instanceof MossySkeleton || mob instanceof GoldThief
				|| mob instanceof RedWraith || mob instanceof AlbinoPiranha;
	}

	//an enemy the floor was made with is still there, other than the one dying
	static boolean originalsLeft( Level level, SproutedState.Floor f, Mob dying ) {
		for (Mob m : level.mobs.toArray( new Mob[0] )) {
			if (m == dying || m.alignment != Char.Alignment.ENEMY || !m.isAlive()) continue;
			int id = m.id();
			for (int o : f.originals) if (o == id) return true;
		}
		return false;
	}

	//F Mob.die: the floor is cleared, and the moves left under its goal are kept for the next new floor
	static void clear( SproutedState.Floor f, SproutedState s ) {
		f.cleared = true;
		s.drawSpare = Math.max( f.goal - f.moves, 0 );
		banner();
		if (s.drawSpare > 1) {
			GLog.h( Messages.get( DewDraw.class, "cleared_under", s.drawSpare ) );
		} else if (s.drawSpare == 1) {
			GLog.h( Messages.get( DewDraw.class, "cleared_one" ) );
		} else {
			GLog.h( Messages.get( DewDraw.class, "cleared_over" ) );
		}
	}

	//F GameScene.levelCleared: the "Level Cleared!" banner with the badge sound
	static void banner() {
		Game.runOnRenderThread( () -> {
			Scene scene = ShatteredPixelDungeon.scene();
			if (!(scene instanceof GameScene) || Dungeon.hero() == null || !Dungeon.hero().isAlive()) return;
			Banner b = new Banner( DewSheet.LEVEL_CLEARED );
			b.show( 0xFFFFFF, 0.3f, 5f );
			b.camera = PixelScene.uiCamera;
			b.x = PixelScene.align( b.camera, (b.camera.width - b.width) / 2 );
			b.y = PixelScene.align( b.camera, (b.camera.height - b.height) / 2 - 32 - Camera.main.centerOffset.y );
			scene.addToFront( b );
			Sample.INSTANCE.play( Assets.Sounds.BADGE );
		} );
	}

	//F Mob.explodeDewHigh: on each of the 9 cells that can be walked, violet 1 in 8, else red 1 in 2
	public static void explodeHigh( Level level, int cell ) {
		Sample.INSTANCE.play( Assets.Sounds.BLAST, 2 );
		for (int n : PathFinder.NEIGHBOURS9) {
			int c = cell + n;
			if (c >= 0 && c < level.length() && level.passable[c]) {
				if (Random.Int( 8 ) == 1) {
					drop( level, new VioletDewdrop(), c );
				} else if (Random.Int( 2 ) == 1) {
					drop( level, new RedDewdrop(), c );
				}
			}
		}
	}

	//F Mob.explodeDew: on each of the 9 cells that can be walked, red 1 in 10, else yellow 1 in 3
	public static void explode( Level level, int cell ) {
		Sample.INSTANCE.play( Assets.Sounds.BLAST, 2 );
		for (int n : PathFinder.NEIGHBOURS9) {
			int c = cell + n;
			if (c >= 0 && c < level.length() && level.passable[c]) {
				if (Random.Int( 10 ) == 1) {
					drop( level, new RedDewdrop(), c );
				} else if (Random.Int( 3 ) == 1) {
					drop( level, new YellowDewdrop(), c );
				}
			}
		}
	}

	private static void drop( Level level, Item item, int cell ) {
		Heap h = level.drop( item, cell );
		if (h != null && h.sprite != null) h.sprite.drop();
	}

	// High grass (HighGrass.trample)

	//F HighGrass.trample: dew one time in 3 - naturalism; with the sandals of nature it may be yellow (1 in 30 - n),
	//red (1 in 50 - n, from naturalism 3) or violet (1 in 100 - n, from naturalism 5, which the sandals never reach).
	//Drops the dew itself and returns 0, so the game's own dew roll drops nothing. While the rule is off it returns
	//the game's chance at once, drawing no random numbers.
	public static float grass( Level level, int pos, int naturalism, float lootChance ) {
		if (!on()) return lootChance;
		if (Random.Int( 3 - naturalism ) == 0) {
			Item dew;
			if (Random.Int( 30 - naturalism ) == 0 && naturalism > 0) {
				dew = new YellowDewdrop();
			} else if (Random.Int( 50 - naturalism ) == 0 && naturalism > 2) {
				dew = new RedDewdrop();
			} else if (Random.Int( 100 - naturalism ) == 0 && naturalism > 4) {
				dew = new VioletDewdrop();
			} else {
				dew = new Dewdrop();
			}
			drop( level, dew, pos );
		}
		return 0f;
	}

	// Respawns (MobSpawner.act)

	//with Dew Draw a main dungeon floor gets no new monsters until it is cleared (F Level.respawner)
	public static boolean holdRespawn() {
		if (!ModRules.on( ID ) || !SproutedDew.on()) return false;
		SproutedState s = SproutedState.peek();
		if (s == null || !s.dewDraw) return false;
		if (Dungeon.branch != 0 || Dungeon.level instanceof LibraryLevel || BossRush.rushFloor()) return false;
		SproutedState.Floor f = s.drawFloors.get( Dungeon.depth );
		return f == null || !f.cleared;
	}

	// ===== the vial's description (F WndHero: floor moves, floor move goal, previous under goal, dew charge) =====

	public static String vialInfo() {
		if (!drawing() || Dungeon.hero() == null) return "";
		SproutedState s = SproutedState.peek();
		StringBuilder out = new StringBuilder( "\n\n" );
		SproutedState.Floor f = floorHere();
		if (f != null) {
			out.append( Messages.get( DewDraw.class, "info_floor", f.moves, f.goal ) ).append( ' ' );
			if (f.cleared) out.append( Messages.get( DewDraw.class, "info_cleared" ) ).append( ' ' );
		}
		out.append( Messages.get( DewDraw.class, "info_spare", s.drawSpare ) );
		Dewcharge c = Dungeon.hero().buff( Dewcharge.class );
		if (c != null) {
			out.append( ' ' ).append( Messages.get( DewDraw.class, "info_charge", (int) Math.ceil( c.cooldown() ) ) );
		}
		return out.toString();
	}
}

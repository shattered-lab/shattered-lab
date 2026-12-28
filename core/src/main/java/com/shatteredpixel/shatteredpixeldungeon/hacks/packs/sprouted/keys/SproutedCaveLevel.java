/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c: the
 * generator the fork's FieldLevel, BattleLevel, FishingLevel and VaultLevel share (four copies of one build()
 * in the fork). A 48x48 cave: 8 rectangles, each from a map edge across a 5x5 centre where the hero arrives.
 * Monsters: a fixed number of one kind, with a protector in about 1 of 21 (the fork's Bestiary chances 1 and
 * 0.05); a new one wanders in out of sight every few turns while fewer are left (half the time in the dark or
 * with the Amulet, when they also come for the hero). On the Field, Battle and gold vault levels grass grows
 * back into high grass, one tuft every 10 turns (the fork's regrower).
 * The levels are left only with the key that opened them (SproutedKey): there are no stairs.
 * Port notes:
 * - 4.0.2 seeds every floor from the run's seed, so a rebuilt level would be the same each time; each visit
 *   counts in SproutedState.keyVisits and the level is built from its own seed, so every visit differs, as
 *   in the fork;
 * - the fork placed the first monsters anywhere, even next to the hero; here they stay 6 cells from where
 *   the hero arrives, and the arrival cell is never decorated into a shrub;
 * - a monster that wanders in needs a free cell (the fork's fishing level could put two fish on one cell);
 * - the fork counted every monster on the level, pets too; here only enemies count;
 * - the fork's shrubs (SHRUB: solid, block the view, burn) are Terrain.STATUE drawn as bushes by the level's
 *   sheet; levels with bushes make their statues block the view and burn.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Group;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public abstract class SproutedCaveLevel extends Level {

	public static final int SIZE = 48;

	private static final int ROOM_LEFT   = SIZE / 2 - 2;
	private static final int ROOM_RIGHT  = SIZE / 2 + 2;
	private static final int ROOM_TOP    = SIZE / 2 - 2;
	private static final int ROOM_BOTTOM = SIZE / 2 + 2;

	//Level.REGROW_TIMER of the fork
	public static final float REGROW_TIMER = 10;

	//how many monsters the level keeps (the fork's nMobs())
	public abstract int nMobs();

	//turns between two monsters wandering in (the fork's TIME_TO_RESPAWN)
	public abstract float respawnTime();

	//the level's monster and its protector (the fork's Bestiary row)
	protected abstract Class<? extends Mob> mainMob();

	protected abstract Class<? extends Mob> protector();

	//the fork's decorate(), run at the end of build()
	protected abstract void decorate();

	//whether grass grows back here (the fork's Dungeon.growLevel)
	protected boolean regrows() {
		return true;
	}

	//whether statues are the fork's shrubs here: they block the view and burn
	protected boolean bushes() {
		return false;
	}

	//whether monsters live in the water (the fishing level): they appear on water cells, seen or not
	protected boolean waterSpawns() {
		return false;
	}

	//cell of the level where the hero arrives
	protected int arrival = -1;

	// ===== building =====

	@Override
	protected boolean build() {
		//every visit builds its own level: popped at the end of createItems()
		SproutedState s = SproutedState.peek();
		int visit = s == null ? 0 : s.keyVisits;
		Random.pushGenerator( Dungeon.seedCurDepth() + 0x9E3779B97F4A7C15L * visit );

		setSize( SIZE, SIZE );

		int topMost = Integer.MAX_VALUE;
		int exit = -1;

		for (int i = 0; i < 8; i++) {
			int left, right, top, bottom;
			if (Random.Int( 2 ) == 0) {
				left = Random.Int( 1, ROOM_LEFT - 3 );
				right = ROOM_RIGHT + 3;
			} else {
				left = ROOM_LEFT - 3;
				right = Random.Int( ROOM_RIGHT + 3, width() - 1 );
			}
			if (Random.Int( 2 ) == 0) {
				top = Random.Int( 2, ROOM_TOP - 3 );
				bottom = ROOM_BOTTOM + 3;
			} else {
				//the fork writes ROOM_LEFT here; the level is square, so it is the same number
				top = ROOM_LEFT - 3;
				bottom = Random.Int( ROOM_TOP + 3, height() - 1 );
			}

			Painter.fill( this, left, top, right - left + 1, bottom - top + 1, Terrain.EMPTY );

			if (top < topMost) {
				topMost = top;
				exit = Random.Int( left, right ) + (top - 1) * width();
			}
		}

		//the fork's unused exit, walled up
		if (exit >= 0) map[exit] = Terrain.WALL;

		Painter.fill( this, ROOM_LEFT, ROOM_TOP + 1, ROOM_RIGHT - ROOM_LEFT + 1, ROOM_BOTTOM - ROOM_TOP, Terrain.EMPTY );

		arrival = Random.Int( ROOM_LEFT + 1, ROOM_RIGHT - 1 ) + Random.Int( ROOM_TOP + 1, ROOM_BOTTOM - 1 ) * width();
		map[arrival] = Terrain.EMPTY;

		shape();
		decorate();
		if (map[arrival] == Terrain.STATUE) map[arrival] = Terrain.EMPTY;

		//no stairs: the transition only tells the game where the hero arrives
		transitions.add( new LevelTransition( this, arrival, LevelTransition.Type.BRANCH_ENTRANCE ) );

		return true;
	}

	//what the level does between building the caves and decorating them (the fishing level's water)
	protected void shape() {
	}

	//the fork's decoration shared by the four levels: worn floor next to walls, ore in some walls
	protected void decorateCommon() {
		for (int i = width() + 1; i < length() - width(); i++) {
			if (map[i] == Terrain.EMPTY) {
				int n = 0;
				if (map[i + 1] == Terrain.WALL) n++;
				if (map[i - 1] == Terrain.WALL) n++;
				if (map[i + width()] == Terrain.WALL) n++;
				if (map[i - width()] == Terrain.WALL) n++;
				if (Random.Int( 8 ) <= n) {
					map[i] = Terrain.EMPTY_DECO;
				}
			}
		}
	}

	//then each floor cell has a chance at a, b and c in turn (the fork's per-level grass, shrubs or statues)
	protected void scatter( int a, float pa, int b, float pb, int c, float pc ) {
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.WALL && Random.Int( 8 ) == 0) {
				map[i] = Terrain.WALL_DECO;
			}
			if (map[i] == Terrain.EMPTY && heaps.get( i ) == null && Random.Float() < pa) map[i] = a;
			if (map[i] == Terrain.EMPTY && heaps.get( i ) == null && Random.Float() < pb) map[i] = b;
			if (map[i] == Terrain.EMPTY && heaps.get( i ) == null && Random.Float() < pc) map[i] = c;
		}
	}

	@Override
	protected void createMobs() {
		int n = nMobs();
		for (int i = 0; i < n; i++) {
			Mob mob = createMob();
			mob.pos = spawnCell( true );
			if (mob.pos != -1) mobs.add( mob );
		}
	}

	@Override
	protected void createItems() {
		levelItems();
		Random.popGenerator();
	}

	//the level's own items (the fork's createItems())
	protected abstract void levelItems();

	// ===== monsters =====

	@Override
	public int mobLimit() {
		return nMobs();
	}

	@Override
	public int mobCount() {
		int n = 0;
		for (Mob m : mobs) {
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive()) n++;
		}
		return n;
	}

	@Override
	public float respawnCooldown() {
		float t = respawnTime();
		if (feeling == Feeling.DARK || Statistics.amuletObtained) t /= 2f;
		t = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.respawnCooldown( this, t );
		return t / DimensionalSundial.spawnMultiplierAtCurrentTime();
	}

	@Override
	public Mob createMob() {
		Class<? extends Mob> cls = Random.chances( new float[]{1, 0.05f} ) == 0 ? mainMob() : protector();
		Mob m = Reflection.newInstance( cls );
		ChampionEnemy.rollForChampion( m );
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.MutatedCreatures.roll( m );
		return m;
	}

	//the fork's respawner: a new monster wanders in, out of sight (anywhere in the water for the fish)
	@Override
	public boolean spawnMob( int disLimit ) {
		Hero hero = Party.anyone();
		if (hero == null || !hero.isAlive()) return false;
		Mob mob = createMob();
		if (mob.state != mob.PASSIVE) mob.state = mob.WANDERING;
		mob.pos = spawnCell( false );
		if (mob.pos == -1) return false;
		GameScene.add( mob );
		if (Statistics.amuletObtained && !waterSpawns()) {
			mob.beckon( hero.pos );
		}
		if (!mob.buffs( ChampionEnemy.class ).isEmpty()) {
			GLog.w( Messages.get( ChampionEnemy.class, "warn" ) );
		}
		return true;
	}

	//a free cell for a monster: while building, away from the arrival cell; later, out of the hero's sight
	protected int spawnCell( boolean building ) {
		int start = arrival >= 0 ? arrival : entrance();
		for (int tries = 0; tries < 500; tries++) {
			int cell = Random.Int( length() );
			if (waterSpawns() ? map[cell] != Terrain.WATER : (!passable[cell] || solid[cell] || pit[cell])) continue;
			if (findMob( cell ) != null) continue;
			if (building) {
				if (distance( cell, start ) < 6) continue;
			} else {
				if (Dungeon.level == this && Actor.findChar( cell ) != null) continue;
				if (!waterSpawns() && Dungeon.level == this && heroFOV[cell]) continue;
			}
			return cell;
		}
		return -1;
	}

	// ===== grass, bushes =====

	@Override
	public Actor addRespawner() {
		if (regrows()) Actor.addDelayed( new Regrower(), REGROW_TIMER );
		return super.addRespawner();
	}

	//every 10 turns one grass cell (up to 99 random tries) becomes high grass; not saved, added on arrival
	public static class Regrower extends Actor {

		{
			actPriority = BUFF_PRIO;
		}

		@Override
		protected boolean act() {
			Level level = Dungeon.level;
			if (!(level instanceof SproutedCaveLevel)) {
				Actor.remove( this );
				return true;
			}
			int cell = -1;
			for (int i = 1; i < 100; i++) {
				int c = Random.Int( level.length() );
				if (level.map[c] == Terrain.GRASS) {
					cell = c;
					break;
				}
			}
			if (cell != -1) {
				Level.set( cell, Terrain.HIGH_GRASS );
				GameScene.updateMap( cell );
				Dungeon.observe();
			}
			spend( REGROW_TIMER );
			return true;
		}
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		if (!bushes()) return;
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.STATUE) {
				losBlocking[i] = true;
				flamable[i] = true;
			}
		}
	}

	@Override
	public void updateCellFlags( int cell ) {
		super.updateCellFlags( cell );
		if (bushes() && map[cell] == Terrain.STATUE) {
			losBlocking[cell] = true;
			flamable[cell] = true;
		}
	}

	@Override
	public void destroy( int pos ) {
		if (bushes() && map[pos] == Terrain.STATUE) {
			Level.set( pos, Terrain.EMBERS, this );
		}
		super.destroy( pos );
	}

	// ===== leaving, looks =====

	//there are no stairs to take: only the key leads back
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		GLog.i( Messages.get( SproutedCaveLevel.class, "no_stairs" ) );
		return false;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CavesLevel.addCavesVisuals( this, visuals );
		return visuals;
	}

	@Override
	public String tileName( int tile ) {
		if (bushes() && tile == Terrain.STATUE) return Messages.get( SproutedCaveLevel.class, "shrub_name" );
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		if (bushes() && tile == Terrain.STATUE) return Messages.get( SproutedCaveLevel.class, "shrub_desc" );
		return super.tileDesc( tile );
	}
}

/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/InfestBossLevel.java): Shadow Yog's den, boss arenas room 20. A 48x48 cave (8 rectangles across
 * the centre, as the old caves boss level) full of hidden summoning traps (1 floor cell in 20), with a walled
 * room in the middle where the hero arrives on a pedestal: its top row is visible summoning traps and its door
 * is in the bottom wall. 20 grey onis and spectral rats (1 to 1) live in the cave, and a new one wanders in out
 * of sight every 20 turns (10 in the dark or with the Amulet) while fewer are left. The first step out of the
 * room brings ten sleeping Shadow Yogs out of sight ("we are legion"), with the region's boss music.
 * Leaving: the pedestal (or the SanChikarah) takes the hero back where the SanChikarah was used, once every
 * Shadow Yog is dead, and the SanChikarah is used up. From the boss arenas door the pedestal leads back to the
 * Library, before the Shadow Yogs come or once they are dead.
 * Port notes:
 * - 4.0.2 seeds every floor from the run's seed; each visit counts in SproutedState.lairVisits and the den is
 *   built from its own seed, so every visit differs, as in the fork;
 * - the fork placed its monsters anywhere, even in the hero's room; here they stay out of it;
 * - the fork counted every monster on the level, pets too; here only enemies count;
 * - the fork's "Shadow Yog is dead" was one flag for the run; here the den keeps its own.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedPortal;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.SanChikarah;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.GreyOni;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.SpectralRat;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class InfestBossLevel extends Level {

	//the boss arenas room of the den
	public static final int ROOM = 20;

	public static final int SIZE = 48;

	private static final int ROOM_LEFT   = SIZE / 2 - 2;
	private static final int ROOM_RIGHT  = SIZE / 2 + 2;
	private static final int ROOM_TOP    = SIZE / 2 - 2;
	private static final int ROOM_BOTTOM = SIZE / 2 + 2;

	//the fork's ten Shadow Yogs, nMobs() and TIME_TO_RESPAWN
	public static final int YOGS = 10;
	public static final int MOBS = 20;
	public static final float RESPAWN_TIME = 20;

	private boolean enteredArena = false;
	private boolean yogsKilled = false;
	private int arenaDoor = -1;

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;

		viewDistance = Math.min( 6, viewDistance );
	}

	// ===== building =====

	@Override
	protected boolean build() {
		//every visit builds its own den: popped at the end of createItems()
		SproutedState s = SproutedState.get();
		s.lairVisits++;
		Random.pushGenerator( Dungeon.seedCurDepth() + 0x9E3779B97F4A7C15L * s.lairVisits );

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

		//hidden summoning traps, 1 floor cell in 20 (those the room covers are walled over, as in the fork)
		ArrayList<Integer> trapCells = new ArrayList<>();
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int( 20 ) == 0) {
				trapCells.add( i );
			}
		}

		Painter.fill( this, ROOM_LEFT - 1, ROOM_TOP - 1, ROOM_RIGHT - ROOM_LEFT + 3, ROOM_BOTTOM - ROOM_TOP + 3, Terrain.WALL );
		Painter.fill( this, ROOM_LEFT, ROOM_TOP + 1, ROOM_RIGHT - ROOM_LEFT + 1, ROOM_BOTTOM - ROOM_TOP, Terrain.EMPTY );

		for (int cell : trapCells) {
			if (outsideEntranceRoom( cell )) {
				setTrap( new SummoningTrap().hide(), cell );
				map[cell] = Terrain.SECRET_TRAP;
			}
		}

		//the room's top row: summoning traps in plain sight
		for (int x = ROOM_LEFT; x <= ROOM_RIGHT; x++) {
			int cell = x + ROOM_TOP * width();
			setTrap( new SummoningTrap().reveal(), cell );
			map[cell] = Terrain.TRAP;
		}

		arenaDoor = Random.Int( ROOM_LEFT, ROOM_RIGHT ) + (ROOM_BOTTOM + 1) * width();
		map[arenaDoor] = Terrain.DOOR;

		int entrance = Random.Int( ROOM_LEFT + 1, ROOM_RIGHT - 1 ) + Random.Int( ROOM_TOP + 1, ROOM_BOTTOM - 1 ) * width();
		map[entrance] = Terrain.ENTRANCE;
		transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );

		decorate();

		return true;
	}

	//the fork's decorate(): worn floor next to walls, ore in some walls, the way in a pedestal
	private void decorate() {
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

		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.WALL && Random.Int( 8 ) == 0) {
				map[i] = Terrain.WALL_DECO;
			}
			if (map[i] == Terrain.ENTRANCE) {
				map[i] = Terrain.PEDESTAL;
			}
		}
	}

	//whether a cell is out of the walled room in the middle, walls included
	public static boolean outsideEntranceRoom( int cell ) {
		int cx = cell % SIZE;
		int cy = cell / SIZE;
		return cx < ROOM_LEFT - 1 || cx > ROOM_RIGHT + 1 || cy < ROOM_TOP - 1 || cy > ROOM_BOTTOM + 1;
	}

	@Override
	protected void createMobs() {
		for (int i = 0; i < MOBS; i++) {
			Mob mob = createMob();
			mob.pos = freeCell( false );
			if (mob.pos != -1) mobs.add( mob );
		}
	}

	@Override
	protected void createItems() {
		Random.popGenerator();
	}

	// ===== monsters =====

	//the fork's Bestiary row of its depth 35: grey onis and spectral rats, 1 to 1
	@Override
	public Mob createMob() {
		Mob m = Random.Int( 2 ) == 0 ? new GreyOni() : new SpectralRat();
		ChampionEnemy.rollForChampion( m );
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.MutatedCreatures.roll( m );
		return m;
	}

	@Override
	public int mobLimit() {
		return MOBS;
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
		float t = RESPAWN_TIME;
		if (feeling == Feeling.DARK || Statistics.amuletObtained) t /= 2f;
		t = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.respawnCooldown( this, t );
		return t / DimensionalSundial.spawnMultiplierAtCurrentTime();
	}

	//the fork's respawner: a new monster wanders in out of sight, and comes for the hero who has the Amulet
	@Override
	public boolean spawnMob( int disLimit ) {
		Hero hero = Party.anyone();
		if (hero == null || !hero.isAlive()) return false;
		Mob mob = createMob();
		if (mob.state != mob.PASSIVE) mob.state = mob.WANDERING;
		mob.pos = freeCell( true );
		if (mob.pos == -1) return false;
		GameScene.add( mob );
		if (Statistics.amuletObtained) {
			mob.beckon( hero.pos );
		}
		if (!mob.buffs( ChampionEnemy.class ).isEmpty()) {
			GLog.w( Messages.get( ChampionEnemy.class, "warn" ) );
		}
		return true;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return freeCell( true );
	}

	//a free cell of the cave, out of the hero's room (and, once played, out of the hero's sight)
	private int freeCell( boolean playing ) {
		for (int tries = 0; tries < 500; tries++) {
			int cell = Random.Int( length() );
			if (!passable[cell] || solid[cell] || pit[cell] || !outsideEntranceRoom( cell )) continue;
			if (findMob( cell ) != null) continue;
			if (playing && Dungeon.level == this && (heroFOV[cell] || Actor.findChar( cell ) != null)) continue;
			return cell;
		}
		return -1;
	}

	// ===== the fight =====

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (!enteredArena && Party.isHero(ch) && outsideEntranceRoom( ch.pos )) {
			wake();
		}
	}

	//the fork's press(): ten Shadow Yogs, asleep, out of sight
	public void wake() {
		enteredArena = true;

		for (int i = 0; i < YOGS; i++) {
			ShadowYog yog = new ShadowYog();
			yog.state = yog.SLEEPING;
			yog.pos = yogCell();
			if (yog.pos == -1) continue;
			GameScene.add( yog );
			GLog.n( Messages.get( InfestBossLevel.class, "legion" ) );
		}

		if (arenaDoor != -1) {
			GameScene.updateMap( arenaDoor );
			CellEmitter.get( arenaDoor ).start( Speck.factory( Speck.ROCK ), 0.07f, 10 );
		}
		Dungeon.observe();
		PixelScene.shake( 3, 0.7f );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );

		Game.runOnRenderThread( new com.watabou.utils.Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play( Assets.Music.CAVES_BOSS, true );
			}
		} );
	}

	//a cell for a Shadow Yog: passable, out of the room, free, out of sight if 1000 tries find one
	private int yogCell() {
		for (int tries = 0; tries < 2000; tries++) {
			int cell = Random.Int( length() );
			if (!passable[cell] || solid[cell] || pit[cell] || !outsideEntranceRoom( cell )) continue;
			if (Actor.findChar( cell ) != null) continue;
			if (heroFOV[cell] && tries < 1000) continue;
			return cell;
		}
		return -1;
	}

	public boolean entered() {
		return enteredArena;
	}

	//whether every Shadow Yog of the den is dead
	public boolean yogsKilled() {
		return yogsKilled;
	}

	//the last Shadow Yog died: on its den, the way out opens for a hero who came by the SanChikarah
	public static void yogsSlain() {
		if (!(Dungeon.level instanceof InfestBossLevel)) return;
		final InfestBossLevel den = (InfestBossLevel) Dungeon.level;
		den.yogsKilled = true;
		Game.runOnRenderThread( new com.watabou.utils.Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut( 5f, new com.watabou.utils.Callback() {
					@Override
					public void call() {
						if (Dungeon.level == den) den.playLevelMusic();
					}
				} );
			}
		} );
	}

	@Override
	public void playLevelMusic() {
		if (enteredArena && !yogsKilled) {
			Music.INSTANCE.play( Assets.Music.CAVES_BOSS, true );
		} else {
			Music.INSTANCE.playTracks( CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false );
		}
	}

	// ===== leaving =====

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE) {
			return leave( hero );
		}
		return super.activateTransition( hero, transition );
	}

	//the way out: back where the SanChikarah was used, or to the Library when the hero came by the arenas door.
	//A hero who came by the SanChikarah leaves only once every Shadow Yog is dead (the fork's rule); one who came
	//by the door may go back before the Shadow Yogs come, as from the other arenas before their fights
	public boolean leave( Hero hero ) {
		boolean away = SproutedPortal.away( hero );
		if (!yogsKilled && (away || enteredArena)) {
			GLog.w( Messages.get( InfestBossLevel.class, "preventing" ) );
			return false;
		}
		if (away) {
			SanChikarah s = hero.belongings.getItem( SanChikarah.class );
			if (s != null) {
				s.detachAll( hero.belongings.backpack );
				Item.updateQuickslot();
			}
			hero.busy();
			SproutedPortal.back( hero );
			return true;
		}
		if (locked) return false;
		hero.busy();
		Branches.toLibrary( Branches.byId( BossArenas.ID ) );
		return true;
	}

	// ===== looks =====

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CAVES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CavesLevel.addCavesVisuals( this, visuals );
		return visuals;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.GRASS:
				return Messages.get( CavesLevel.class, "grass_name" );
			case Terrain.HIGH_GRASS:
				return Messages.get( CavesLevel.class, "high_grass_name" );
			case Terrain.WATER:
				return Messages.get( CavesLevel.class, "water_name" );
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.ENTRANCE:
				return Messages.get( CavesLevel.class, "entrance_desc" );
			case Terrain.EXIT:
				return Messages.get( CavesLevel.class, "exit_desc" );
			case Terrain.HIGH_GRASS:
				return Messages.get( CavesLevel.class, "high_grass_desc" );
			case Terrain.WALL_DECO:
				return Messages.get( CavesLevel.class, "wall_deco_desc" );
			default:
				return super.tileDesc( tile );
		}
	}

	// ===== saving =====

	private static final String ENTERED = "entered";
	private static final String YOGS_KILLED = "yogs_killed";
	private static final String DOOR = "arena_door";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ENTERED, enteredArena );
		bundle.put( YOGS_KILLED, yogsKilled );
		bundle.put( DOOR, arenaDoor );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		enteredArena = bundle.getBoolean( ENTERED );
		yogsKilled = bundle.getBoolean( YOGS_KILLED );
		arenaDoor = bundle.contains( DOOR ) ? bundle.getInt( DOOR ) : -1;
	}
}

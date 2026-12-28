/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c: the
 * build the fork's SkeletonBossLevel, CrabBossLevel and ThiefBossLevel share (three copies of the old city boss
 * level in the fork). A 13x15 hall (x 17-29, y 2-16) with a column of pillars on each side of its middle, a door
 * at (23,17) and below it a 13x3 chamber with water at both ends, where the hero arrives on a pedestal. The
 * first step into the hall wakes the king and his guards; no lair locks.
 * Leaving: the pedestal (or the lair's trophy) takes the hero back where the trophy was used. A hero who came by
 * trophy leaves only once the king is dead, and the trophy is used up. From the boss arenas door the pedestal
 * leads back to the Library, as the other arenas do.
 * Port notes:
 * - 4.0.2 seeds every floor from the run's seed; each lair visit counts in SproutedState.lairVisits and the lair
 *   is built from its own seed, so every visit differs, as in the fork;
 * - the king's cell is never a guard's cell or the hero's (the fork could put two monsters on one cell), and a
 *   guard whose cell is blocked stands on the nearest free cell;
 * - the boss health bar and the region's boss music start with the fight; the king's death returns the region
 *   music (the fork kept its level music);
 * - the fork dropped the trophy on the lair floor when it took the hero back; here it is used up, since the
 *   arenas door can open the same lair again.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedPortal;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class LairLevel extends Level {

	public static final int SIZE = 48;

	public static final int TOP = 2;
	public static final int HALL_WIDTH = 13;
	public static final int HALL_HEIGHT = 15;
	public static final int CHAMBER_HEIGHT = 3;

	public static final int LEFT = (SIZE - HALL_WIDTH) / 2;
	public static final int CENTER = LEFT + HALL_WIDTH / 2;

	//the door between the chamber and the hall
	public static final int ARENA_DOOR = (TOP + HALL_HEIGHT) * SIZE + CENTER;

	protected boolean enteredArena = false;
	protected boolean kingKilled = false;

	// ===== what each lair is =====

	//the boss arenas room (depth of branch 12) of the lair
	public abstract int room();

	//the lair's trophy, used up when a hero who came with it leaves
	public abstract Class<? extends LairTrophy> trophy();

	//the hall's floor and its pillars
	protected abstract int hallFloor();

	protected abstract int pillar();

	//the king, and his guards with their cells (the fork's press())
	protected abstract Mob king();

	protected abstract void guards( ArrayList<Mob> mobs, ArrayList<Integer> cells );

	//the region music and the boss track of the region
	protected abstract String[] tracks();

	protected abstract float[] trackChances();

	protected abstract String bossTrack();

	// ===== building =====

	@Override
	protected boolean build() {
		//every visit builds its own lair: popped at the end of createItems()
		SproutedState s = SproutedState.get();
		s.lairVisits++;
		Random.pushGenerator( Dungeon.seedCurDepth() + 0x9E3779B97F4A7C15L * s.lairVisits );

		setSize( SIZE, SIZE );

		Painter.fill( this, LEFT, TOP, HALL_WIDTH, HALL_HEIGHT, hallFloor() );
		Painter.fill( this, CENTER, TOP, 1, HALL_HEIGHT, hallFloor() );

		int y = TOP + 1;
		while (y < TOP + HALL_HEIGHT) {
			map[y * width() + CENTER - 2] = pillar();
			map[y * width() + CENTER + 2] = pillar();
			y += 2;
		}

		//the fork's exit above the hall, walled up
		map[(TOP - 1) * width() + CENTER] = Terrain.WALL;

		map[ARENA_DOOR] = Terrain.DOOR;

		Painter.fill( this, LEFT, TOP + HALL_HEIGHT + 1, HALL_WIDTH, CHAMBER_HEIGHT, Terrain.EMPTY );
		Painter.fill( this, LEFT, TOP + HALL_HEIGHT + 1, 1, CHAMBER_HEIGHT, Terrain.WATER );
		Painter.fill( this, LEFT + HALL_WIDTH - 1, TOP + HALL_HEIGHT + 1, 1, CHAMBER_HEIGHT, Terrain.WATER );

		int entrance = (TOP + HALL_HEIGHT + 2 + Random.Int( CHAMBER_HEIGHT - 1 )) * width()
				+ LEFT + Random.Int( HALL_WIDTH - 2 );
		map[entrance] = Terrain.PEDESTAL;
		transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );

		decorate();

		return true;
	}

	//the fork's decorate(): worn floor and decorated walls; lairs add their own after this
	protected void decorate() {
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int( 10 ) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			} else if (map[i] == Terrain.WALL && Random.Int( 8 ) == 0) {
				map[i] = Terrain.WALL_DECO;
			}
		}
	}

	@Override
	protected void createMobs() {
	}

	//the remains of a hero who died here, in the chamber (the fork's createItems)
	@Override
	protected void createItems() {
		Random.pushGenerator( Random.Long() );
		ArrayList<Item> bones = Bones.get();
		if (bones != null) {
			int pos;
			do {
				pos = Random.IntRange( LEFT + 1, LEFT + HALL_WIDTH - 2 )
						+ Random.IntRange( TOP + HALL_HEIGHT + 1, TOP + HALL_HEIGHT + CHAMBER_HEIGHT ) * width();
			} while (pos == entrance());
			for (Item item : bones) {
				drop( item, pos ).setHauntedIfCursed().type = Heap.Type.REMAINS;
			}
		}
		Random.popGenerator();

		Random.popGenerator();
	}

	//no monsters come back
	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return -1;
	}

	// ===== the fight =====

	//whether a cell is in the hall, above the door's row
	public static boolean inHall( int cell ) {
		return cell / SIZE < ARENA_DOOR / SIZE;
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (!enteredArena && Party.isHero(ch) && inHall( ch.pos )) {
			wake();
		}
	}

	//the king and his guards come; the king where the hero does not see him if 20 tries find such a cell
	public void wake() {
		enteredArena = true;

		ArrayList<Mob> guards = new ArrayList<>();
		ArrayList<Integer> cells = new ArrayList<>();
		guards( guards, cells );

		Mob boss = king();
		boss.state = boss.HUNTING;
		int count = 0;
		int tries = 0;
		do {
			boss.pos = Random.Int( length() );
		} while ((!passable[boss.pos] || !inHall( boss.pos ) || cells.contains( boss.pos )
				|| Actor.findChar( boss.pos ) != null
				|| (heroFOV[boss.pos] && count++ < 20)) && tries++ < 1000);

		GameScene.add( boss );

		for (int i = 0; i < guards.size(); i++) {
			Mob guard = guards.get( i );
			//the lightning shell stays passive, as in the fork
			if (guard.state != guard.PASSIVE) guard.state = guard.HUNTING;
			guard.pos = freeCell( cells.get( i ), guard );
			if (guard.pos == -1) continue;
			GameScene.add( guard );
		}

		if (heroFOV[boss.pos]) {
			boss.notice();
			boss.sprite.alpha( 0 );
			boss.sprite.parent.add( new AlphaTweener( boss.sprite, 1, 0.1f ) );
		}
		BossHealthBar.assignBoss( boss );

		Game.runOnRenderThread( new com.watabou.utils.Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play( bossTrack(), true );
			}
		} );

		Dungeon.observe();
	}

	//the cell, or the nearest free cell to it the guard can stand on
	private int freeCell( int cell, Mob guard ) {
		if (canStand( cell, guard )) return cell;
		PathFinder.buildDistanceMap( cell, passable );
		int best = -1;
		for (int i = 0; i < length(); i++) {
			if (PathFinder.distance[i] == Integer.MAX_VALUE || !canStand( i, guard )) continue;
			if (best == -1 || PathFinder.distance[i] < PathFinder.distance[best]) best = i;
		}
		return best;
	}

	private boolean canStand( int cell, Mob guard ) {
		return passable[cell] && !solid[cell] && (guard.flying || !pit[cell])
				&& Actor.findChar( cell ) == null && findMob( cell ) == null;
	}

	public boolean kingKilled() {
		return kingKilled;
	}

	public boolean bossAlive() {
		return enteredArena && !kingKilled;
	}

	//the king died: on his lair, the way out opens for a hero who came by trophy, and the music changes
	public static void kingSlain() {
		if (!(Dungeon.level instanceof LairLevel)) return;
		final LairLevel lair = (LairLevel) Dungeon.level;
		lair.kingKilled = true;
		Game.runOnRenderThread( new com.watabou.utils.Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut( 5f, new com.watabou.utils.Callback() {
					@Override
					public void call() {
						if (Dungeon.level == lair) lair.playLevelMusic();
					}
				} );
			}
		} );
	}

	@Override
	public void playLevelMusic() {
		if (bossAlive()) {
			Music.INSTANCE.play( bossTrack(), true );
		} else {
			Music.INSTANCE.playTracks( tracks(), trackChances(), false );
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

	//the way out: back where the trophy was used, or to the Library when the hero came by the arenas door
	public boolean leave( Hero hero ) {
		if (SproutedPortal.away( hero )) {
			if (!kingKilled) {
				GLog.w( Messages.get( trophy(), "preventing2" ) );
				return false;
			}
			LairTrophy t = hero.belongings.getItem( trophy() );
			if (t != null) {
				t.detachAll( hero.belongings.backpack );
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
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CityLevel.addCityVisuals( this, visuals );
		return visuals;
	}

	// ===== saving =====

	private static final String ENTERED = "entered";
	private static final String KING_KILLED = "king_killed";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ENTERED, enteredArena );
		bundle.put( KING_KILLED, kingKilled );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		enteredArena = bundle.getBoolean( ENTERED );
		kingKilled = bundle.getBoolean( KING_KILLED );
	}
}

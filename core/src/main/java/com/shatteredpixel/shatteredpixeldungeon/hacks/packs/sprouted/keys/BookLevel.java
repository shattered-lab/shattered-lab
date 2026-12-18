/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c: what the
 * fork's CatacombLevel, FortressLevel and ChasmLevel share (three RegularLevels at its depths 31 to 33, reached
 * with the books). Rooms and corridors as on the floors of the main dungeon; the stairs down become the far
 * pedestal, where the level's piece of the SanChikarah lies until the hero has picked one up, and where the
 * book is read to go back. The stairs up become a pedestal too: there is no other way out.
 * Monsters: 5 + depth % 5 + 0..2 of the level's kinds (10 + 5 - depth % 5 + 0..2 once the Amulet is taken),
 * one more wandering in out of sight every 50 turns (25 in the dark or with the Amulet). Traps: the fork's
 * 1 to (rooms + depth) tries at random cells, each making a hidden trap of 8 kinds if it hits bare floor.
 * A sixth of the doors are hidden.
 * Port notes:
 * - 4.0.2 seeds every floor from the run's seed, so a rebuilt level would be the same each time; each visit
 *   counts in SproutedState.keyVisits and the level is built from its own seed, so every visit differs, as
 *   in the fork;
 * - the fork's rooms are 4.0.2's rooms of floors 21 to 24, without the aquarium, the suspicious chest and
 *   the minefield (the fork had none of them); the fork's numbers use its depths 31 to 33 (forkDepth());
 * - trap kinds: toxic, burning, paralytic gas (Re-ARranged's, as 4.0.2 has none), poison dart, alarm,
 *   shocking (the fork's lightning), gripping and summoning;
 * - the fork counted every monster on the level, pets too; here only enemies count, as on the key levels.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.AquariumRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.MinefieldRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SuspiciousChestRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.ParalysisTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ToxicTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public abstract class BookLevel extends RegularLevel {

	//the fork's hidden trap kinds, equally likely (RegularLevel.placeTraps)
	private static final Class<?>[] TRAPS = {
			ToxicTrap.class, BurningTrap.class, ParalysisTrap.class, PoisonDartTrap.class,
			AlarmTrap.class, ShockingTrap.class, GrippingTrap.class, SummoningTrap.class };

	//the fork's TIME_TO_RESPAWN
	public static final float RESPAWN_TIME = 50;

	//the far pedestal (the fork's exit), where the piece lies and the book is read
	protected int pedestal = -1;

	private boolean seeded = false;

	// ===== what each level is =====

	//the level's depth in the fork (31 to 33), which its numbers are made for
	public abstract int forkDepth();

	//the level's piece of the SanChikarah
	public abstract SanChikarahPiece piece();

	//the fork's Bestiary row for the level
	protected abstract Class<? extends Mob>[] mobClasses();

	protected abstract float[] mobChances();

	//the level's special rooms (the fork's dead ends): none, gardens or wells
	protected int specials() {
		return 0;
	}

	protected SpecialRoom specialRoom() {
		return null;
	}

	//what the stairs up become (a pedestal, or floor in the Chasm)
	protected int entranceTerrain() {
		return Terrain.PEDESTAL;
	}

	//the fork's own decoration after the rooms are painted (cell by cell, in the order of its loop)
	protected void decorateBook() {
	}

	//the painter of the region with the fork's water and grass; a sixth of the doors hidden
	protected abstract RegularPainter regionPainter();

	public int pedestal() {
		return pedestal;
	}

	// ===== building =====

	@Override
	protected boolean build() {
		//every visit builds its own level: popped at the end of createItems()
		if (!seeded) {
			seeded = true;
			SproutedState s = SproutedState.peek();
			int visit = s == null ? 0 : s.keyVisits;
			Random.pushGenerator( Dungeon.seedCurDepth() + 0x9E3779B97F4A7C15L * visit );
		}

		if (!super.build()) return false;

		//no stairs: the way in becomes a pedestal (it stays the transition the hero arrives at), the way down
		//becomes the far pedestal
		LevelTransition exitTransition = getTransition( LevelTransition.Type.REGULAR_EXIT );
		if (exitTransition != null && exitTransition.type == LevelTransition.Type.REGULAR_EXIT) {
			pedestal = exitTransition.cell();
			transitions.remove( exitTransition );
			map[pedestal] = Terrain.PEDESTAL;
		}
		map[entrance()] = entranceTerrain();

		forkTraps();
		decorateBook();

		//the piece waits on the far pedestal until the hero has picked one up from this level
		SanChikarahPiece piece = piece();
		SproutedState s = SproutedState.peek();
		if (pedestal != -1 && (s == null || !s.dropped.contains( piece.flag() ))) {
			drop( piece, pedestal );
		}
		return true;
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> rooms = new ArrayList<>();
		rooms.add( roomEntrance = new EntranceRoom() );
		rooms.add( roomExit = new ExitRoom() );

		int standards = standardRooms( false );
		for (int i = 0; i < standards; i++) {
			StandardRoom s;
			do {
				s = StandardRoom.createRoom();
			} while (s instanceof AquariumRoom || s instanceof SuspiciousChestRoom || s instanceof MinefieldRoom);
			i += s.sizeFactor() - 1;
			rooms.add( s );
		}

		int specials = specials();
		for (int i = 0; i < specials; i++) {
			rooms.add( specialRoom() );
		}
		return rooms;
	}

	//the fork's level size: about as many rooms as the dungeon's last floors
	@Override
	protected int standardRooms( boolean forceMax ) {
		if (forceMax) return 9;
		return 8 + Random.chances( new float[]{2, 1} );
	}

	@Override
	protected RegularPainter painter() {
		return regionPainter();
	}

	//the fork's hidden doors past depth 5: one in six
	public static final float HIDDEN_DOORS = 1 / 6f;

	//the fork's traps: tries at random cells, a trap where a try hits bare floor
	private void forkTraps() {
		int tries = Random.Int( 1, rooms.size() + forkDepth() );
		for (int i = 0; i < tries; i++) {
			int cell = Random.Int( length() );
			if (map[cell] == Terrain.EMPTY && cell != entrance() && cell != pedestal) {
				Trap trap = ((Trap) Reflection.newInstance( TRAPS[Random.Int( TRAPS.length )] )).hide();
				setTrap( trap, cell );
				map[cell] = Terrain.SECRET_TRAP;
			}
		}
	}

	@Override
	protected void createItems() {
		levelItems();
		super.createItems();
		afterItems();
		Random.popGenerator();
	}

	//the level's own items before and after the dungeon's (the fork's createItems)
	protected void levelItems() {
	}

	protected void afterItems() {
	}

	//a free cell of a room with no item on it (the fork's room.random() loops)
	protected int freeCell( Room room ) {
		for (int tries = 0; tries < 100; tries++) {
			int cell = pointToCell( room.random() );
			if (heaps.get( cell ) == null && passable[cell] && cell != entrance() && cell != pedestal) return cell;
		}
		return -1;
	}

	// ===== monsters =====

	//the fork's nMobs() at its depth
	@Override
	public int mobLimit() {
		int d = forkDepth();
		if (Statistics.amuletObtained) {
			return 10 + (5 - d % 5) + Random.Int( 3 );
		}
		return 5 + d % 5 + Random.Int( 3 );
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

	@Override
	public Mob createMob() {
		Mob m = Reflection.newInstance( mobClasses()[Random.chances( mobChances() )] );
		ChampionEnemy.rollForChampion( m );
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.MutatedCreatures.roll( m );
		return m;
	}

	// ===== leaving =====

	//there are no stairs to take: only the book leads back, read on the far pedestal
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		GLog.i( Messages.get( BookLevel.class, "no_stairs" ) );
		return false;
	}

	//the piece is gone for good once picked up here; a book read here stays here
	public static boolean pieceTaken( SanChikarahPiece piece ) {
		SproutedState s = SproutedState.peek();
		return s != null && s.dropped.contains( piece.flag() );
	}

	// ===== saving =====

	private static final String PEDESTAL = "pedestal";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PEDESTAL, pedestal );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		pedestal = bundle.contains( PEDESTAL ) ? bundle.getInt( PEDESTAL ) : -1;
	}

	//an item the level makes for a pack that may be off (KeyHooks.later), or null
	protected static Item later( String path ) {
		return KeyHooks.later( path );
	}
}

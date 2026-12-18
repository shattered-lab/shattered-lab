/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * ForgeRooms: the forge room of a regular forge floor (the fork's RegionalRooms.addForge and the forge kinds of its
 * RegionalRoom). On three floors in five one of the north halls (not the one with the stairs down) is walled in
 * as a room of 5x5 tiles behind a door, of one kind: goldsmiths (rows of smiths of Indor), an armory (two weapons,
 * two armors and three statues), a smelter (rows of magma, 80 gold and a melting elemental), rejects (two weapons
 * and an armor, all -1 and cursed), a treasury (four chests of 100 to 160 gold, a rarer kind) or a test range (four
 * poison dart traps in sight, a machine of Indor and two thrown weapons). The cells are counted from the door: depth
 * d into the room and a across it; the row just inside the door and the door's column stay free of furniture.
 * Monsters and the game's own floor items keep out of the room.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class ForgeRooms {

	private ForgeRooms(){}

	public enum Kind {
		GOLD_SMITHS, ARMORY, SMELTER, REJECTS, TREASURY, TEST_RANGE;

		public boolean rare(){
			return this == TREASURY;
		}
	}

	//the room's walls: left, top, right, bottom; the door is in the middle of the bottom wall
	public static final int TOP = 1, BOTTOM = 7;

	//the fork's addForge: three floors in five, in one of four north halls
	public static void add( ForgeLevel l ){
		if (Random.Int( 5 ) >= 3) return;
		int x = Random.element( new Integer[]{ 9, 15, 27, 33 } );
		ArrayList<Kind> pool = new ArrayList<>();
		for (Kind k : Kind.values()) for (int j = 0; j < (k.rare() ? 1 : 4); j++) pool.add( k );
		Kind kind = Random.element( pool );
		l.setRoom( x - 1, kind );
		paint( l );
	}

	// ===== the room's cells, counted from the door =====

	private static int depthSize(){
		return BOTTOM - TOP;
	}

	private static int acrossSize(){
		return 6;
	}

	private static int doorAcross(){
		return 3;
	}

	private static int cell( ForgeLevel l, int d, int a ){
		return l.roomLeft() + a + (BOTTOM - d) * l.width();
	}

	private static boolean reserved( int d, int a ){
		return d == 1 || a == doorAcross() || a == acrossSize() / 2;
	}

	private static boolean vacant( ForgeLevel l, int c ){
		int t = l.map[c];
		return (t == Terrain.EMPTY_SP || t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.GRASS || t == Terrain.WATER)
				&& l.heaps.get( c ) == null && l.findMob( c ) == null && l.traps.get( c ) == null && l.plants.get( c ) == null;
	}

	private static int free( ForgeLevel l, boolean furniture ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int d = 1; d < depthSize(); d++){
			for (int a = 1; a < acrossSize(); a++){
				if ((!furniture || !reserved( d, a )) && vacant( l, cell( l, d, a ) )) cells.add( cell( l, d, a ) );
			}
		}
		return cells.isEmpty() ? -1 : Random.element( cells );
	}

	private static void tile( ForgeLevel l, int t, int count ){
		for (int i = 0; i < count; i++){
			int c = free( l, true );
			if (c < 0) return;
			l.map[c] = t;
		}
	}

	private static void loot( ForgeLevel l, Item item, Heap.Type type ){
		int c = free( l, false );
		if (c < 0 || item == null) return;
		l.drop( item, c ).type = type;
	}

	private static void item( ForgeLevel l, Item item ){
		loot( l, item, Heap.Type.HEAP );
	}

	private static void randomLoot( ForgeLevel l, Generator.Category type, int n ){
		for (int i = 0; i < n; i++) item( l, Generator.randomUsingDefaults( type ) );
	}

	private static void mobAt( ForgeLevel l, Mob m, int c ){
		if (c >= 0 && vacant( l, c )){
			m.pos = c;
			l.mobs.add( m );
		}
	}

	private static void mob( ForgeLevel l, Mob m ){
		mobAt( l, m, free( l, true ) );
	}

	private static void trap( ForgeLevel l, Trap t ){
		int c = free( l, true );
		if (c >= 0){
			l.map[c] = Terrain.TRAP;
			l.setTrap( t.reveal(), c );
		}
	}

	private static void paint( ForgeLevel l ){
		int left = l.roomLeft();
		Painter.fill( l, left, TOP, 7, BOTTOM - TOP + 1, Terrain.WALL );
		Painter.fill( l, left + 1, TOP + 1, 5, BOTTOM - TOP - 1, Terrain.EMPTY_SP );
		switch (l.roomKind()){
			case GOLD_SMITHS:
				for (int d = 2; d < depthSize(); d += 2){
					for (int a = 1; a < acrossSize(); a += 2) if (!reserved( d, a )) mobAt( l, new ForgeMobs.Smith(), cell( l, d, a ) );
				}
				break;
			case ARMORY:
				randomLoot( l, Generator.Category.WEAPON, 2 );
				randomLoot( l, Generator.Category.ARMOR, 2 );
				tile( l, Terrain.STATUE, 3 );
				break;
			case SMELTER:
				for (int d = 2; d < depthSize(); d++){
					for (int a = 1; a < acrossSize(); a++) if (!reserved( d, a ) && d % 2 == 0) l.setMagma( cell( l, d, a ) );
				}
				item( l, new Gold( 80 ) );
				mob( l, new ForgeMobs.Melting() );
				break;
			case REJECTS:
				for (int i = 0; i < 3; i++){
					Item it = Generator.randomUsingDefaults( i == 2 ? Generator.Category.ARMOR : Generator.Category.WEAPON );
					if (it != null){
						it.level( -1 );
						it.cursed = true;
						item( l, it );
					}
				}
				break;
			case TREASURY:
				for (int i = 0; i < 4; i++) loot( l, new Gold( Random.IntRange( 100, 160 ) ), Heap.Type.CHEST );
				break;
			case TEST_RANGE:
				for (int i = 0; i < 4; i++) trap( l, new PoisonDartTrap() );
				mob( l, new ForgeMobs.Machine() );
				randomLoot( l, Generator.Category.MISSILE, 2 );
				break;
		}
		l.map[l.roomDoor()] = Terrain.DOOR;
	}
}

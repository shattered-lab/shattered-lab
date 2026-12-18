/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnomeRooms: the mines' own rooms (the fork's RegionalRoom kinds 0 to 4 and its RockerGuitarRoom). Three floors
 * in five get one mine room, 9x9 to 11x11 with a stone floor, one of five kinds: a crystal deposit (18 crystals,
 * a bomb and a pickaxe), a miner's storage (a pickaxe, 5 dark gold, 70 gold and an armor), a collapse (12
 * boulders, remains with an item, a bomb), a gold vein (crystals over most of the far half, 160-260 gold at the
 * far wall, 4 dark gold, a bomb) and a canteen (4 statues, 3 small rations). With a pickaxe the hero can mine
 * the crystals of a deposit or a vein and the boulders of a collapse, and nothing else on these floors.
 * The guitar room of floor 13 is shut by the red door; the rocker's guitar lies in its middle.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class GnomeRooms {

	private GnomeRooms(){}

	public enum Kind {
		CRYSTAL_DEPOSIT, MINER_STORAGE, COLLAPSE, GOLD_VEIN, CANTEEN
	}

	//RegularLevel.initRooms in the fork: three floors in five get a mine room, the five kinds alike
	public static void addNative( ArrayList<Room> rooms ){
		if (Random.Int( 5 ) >= 3) return;
		Kind[] kinds = Kind.values();
		ArrayList<Kind> pool = new ArrayList<>();
		for (Kind k : kinds) for (int j = 0; j < 4; j++) pool.add( k );
		rooms.add( new Mine( Random.element( pool ) ) );
	}

	//Hero.handle: a crystal of a deposit or a vein, or a boulder of a collapse, on a floor of the mines
	public static boolean mineable( int cell ){
		if (!(Dungeon.level instanceof GnomeRegularLevel) || cell < 0 || cell >= Dungeon.level.length()) return false;
		Room r = ((GnomeRegularLevel) Dungeon.level).room( cell );
		if (!(r instanceof Mine)) return false;
		Kind k = ((Mine) r).kind;
		int t = Dungeon.level.map[cell];
		return (k == Kind.CRYSTAL_DEPOSIT || k == Kind.GOLD_VEIN) && t == Terrain.MINE_CRYSTAL || k == Kind.COLLAPSE && t == Terrain.MINE_BOULDER;
	}

	public static class Mine extends SpecialRoom {

		private Kind kind = Kind.MINER_STORAGE;

		public Mine(){
		}

		public Mine( Kind kind ){
			this.kind = kind;
		}

		public Kind kind(){
			return kind;
		}

		@Override public int minWidth(){ return 9; }
		@Override public int minHeight(){ return 9; }
		@Override public int maxWidth(){ return 11; }
		@Override public int maxHeight(){ return 11; }

		@Override public boolean canPlaceWater( Point p ){ return false; }
		@Override public boolean canPlaceGrass( Point p ){ return false; }
		@Override public boolean canPlaceTrap( Point p ){ return false; }
		@Override public boolean canPlaceCharacter( Point p, Level l ){ return false; }
		@Override public boolean canPlaceItem( Point p, Level l ){ return false; }

		//cells are counted from the door: d deep into the room, a across it
		private boolean horizontal(){
			return entrance().x == left || entrance().x == right;
		}

		private int depthSize(){
			return horizontal() ? right - left : bottom - top;
		}

		private int acrossSize(){
			return horizontal() ? bottom - top : right - left;
		}

		private int cell( Level l, int d, int a ){
			Door e = entrance();
			int x, y;
			if (e.x == left){
				x = left + d;
				y = top + a;
			} else if (e.x == right){
				x = right - d;
				y = top + a;
			} else if (e.y == top){
				x = left + a;
				y = top + d;
			} else {
				x = left + a;
				y = bottom - d;
			}
			return x + y * l.width();
		}

		private int doorAcross(){
			return horizontal() ? entrance().y - top : entrance().x - left;
		}

		//the first row and the lines across from the door and through the middle stay free: a way through
		private boolean reserved( int d, int a ){
			return d == 1 || a == doorAcross() || a == acrossSize() / 2;
		}

		private boolean vacant( Level l, int c ){
			return (l.map[c] == Terrain.EMPTY_SP || l.map[c] == Terrain.EMPTY || l.map[c] == Terrain.EMPTY_DECO || l.map[c] == Terrain.GRASS
					|| l.map[c] == Terrain.WATER) && l.heaps.get( c ) == null && l.findMob( c ) == null && l.traps.get( c ) == null && l.plants.get( c ) == null;
		}

		private int free( Level l, boolean furniture ){
			ArrayList<Integer> cells = new ArrayList<>();
			for (int d = 1; d < depthSize(); d++){
				for (int a = 1; a < acrossSize(); a++){
					if ((!furniture || !reserved( d, a )) && vacant( l, cell( l, d, a ) )) cells.add( cell( l, d, a ) );
				}
			}
			return cells.isEmpty() ? -1 : Random.element( cells );
		}

		private void tile( Level l, int t, int count ){
			for (int i = 0; i < count; i++){
				int c = free( l, true );
				if (c < 0) return;
				l.map[c] = t;
			}
		}

		private void loot( Level l, Item item, Heap.Type type ){
			int c = free( l, false );
			if (c < 0 || item == null) return;
			l.drop( item, c ).type = type;
		}

		private void item( Level l, Item item ){
			loot( l, item, Heap.Type.HEAP );
		}

		@Override
		public void paint( Level l ){
			Painter.fill( l, this, Terrain.WALL );
			Painter.fill( l, this, 1, Terrain.EMPTY_SP );
			entrance().set( Door.Type.REGULAR );
			switch (kind){
				case CRYSTAL_DEPOSIT:
					tile( l, Terrain.MINE_CRYSTAL, 18 );
					item( l, new Bomb() );
					item( l, new Pickaxe() );
					break;
				case MINER_STORAGE:
					item( l, new Pickaxe() );
					item( l, new DarkGold().quantity( 5 ) );
					item( l, new Gold( 70 ) );
					item( l, Generator.randomUsingDefaults( Generator.Category.ARMOR ) );
					break;
				case COLLAPSE:
					tile( l, Terrain.MINE_BOULDER, 12 );
					loot( l, Generator.randomUsingDefaults(), Heap.Type.REMAINS );
					item( l, new Bomb() );
					break;
				case GOLD_VEIN:
					for (int d = 3; d < depthSize(); d++){
						for (int a = 1; a < acrossSize(); a++){
							if (!reserved( d, a ) && Random.Int( 3 ) != 0) l.map[cell( l, d, a )] = Terrain.MINE_CRYSTAL;
						}
					}
					int goldCell = cell( l, depthSize() - 1, acrossSize() / 2 );
					l.drop( new Gold( Random.IntRange( 160, 260 ) ), goldCell );
					item( l, new DarkGold().quantity( 4 ) );
					item( l, new Bomb() );
					break;
				case CANTEEN:
					tile( l, Terrain.STATUE_SP, 4 );
					for (int i = 0; i < 3; i++) item( l, new SmallRation() );
					break;
			}
		}

		private static final String KIND = "regional_kind";

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( KIND, kind );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			if (b.contains( KIND )) kind = b.getEnum( KIND, Kind.class );
		}
	}

	//floor 13: the rocker's guitar behind the red door
	public static class GuitarRoom extends SpecialRoom {

		@Override public boolean canPlaceWater( Point p ){ return false; }
		@Override public boolean canPlaceGrass( Point p ){ return false; }
		@Override public boolean canPlaceTrap( Point p ){ return false; }

		@Override
		public void paint( Level l ){
			Painter.fill( l, this, Terrain.WALL );
			Painter.fill( l, this, 1, Terrain.EMPTY_SP );
			entrance().set( Door.Type.LOCKED );
			l.drop( new RockerGuitar(), l.pointToCell( center() ) );
		}
	}
}

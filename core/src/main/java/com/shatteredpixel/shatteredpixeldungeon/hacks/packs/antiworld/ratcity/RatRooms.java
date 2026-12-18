/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RatRooms: the rat houses of Rat City. Six special rooms (one per floor) and five secret ones (one per floor),
 * wooden houses with the game's locked and hidden doors, chests, gold and guards; and the rat shop of floor 6,
 * where the rat merchant sells rat cheese instead of the game's food, a rat flute, and one time in five a rat
 * potion.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items.RatCheese;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretLaboratoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ArmoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.LaboratoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class RatRooms {

	private RatRooms(){}

	//a wooden house: walls and a wooden floor
	private static void house( Level l, Room r ){
		Painter.fill( l, r, Terrain.WALL );
		Painter.fill( l, r, 1, Terrain.EMPTY_SP );
	}

	//a random free floor cell inside the room, or -1
	private static int free( Level l, Room r ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int y = r.top + 1; y < r.bottom; y++){
			for (int x = r.left + 1; x < r.right; x++){
				int c = x + y * l.width();
				if ((l.map[c] == Terrain.EMPTY_SP || l.map[c] == Terrain.EMPTY) && l.heaps.get( c ) == null && l.findMob( c ) == null) cells.add( c );
			}
		}
		return cells.isEmpty() ? -1 : Random.element( cells );
	}

	private static void loot( Level l, Room r, Item item, boolean chest ){
		int c = free( l, r );
		if (c >= 0 && item != null){
			Heap h = l.drop( item, c );
			if (chest) h.type = Heap.Type.CHEST;
		}
	}

	private static void guard( Level l, Room r, Mob m ){
		int c = free( l, r );
		if (c >= 0){
			m.pos = c;
			m.maxLvl = RatCity.MAX_LVL;
			l.mobs.add( m );
		}
	}

	private static void lock( Level l, SpecialRoom r ){
		r.entrance().set( Room.Door.Type.LOCKED );
		l.addItemToSpawn( new IronKey( Dungeon.depth ) );
	}

	private static void hidden( SecretRoom r ){
		r.entrance().set( Room.Door.Type.HIDDEN );
	}

	//a house cut in two by a chasm with one plank across, a chest on the far side
	private static void bridgeHouse( Level l, SpecialRoom r ){
		house( l, r );
		Point e = r.entrance();
		int cx = (r.left + r.right) / 2, cy = (r.top + r.bottom) / 2;
		if (e.x == r.left || e.x == r.right){
			Painter.fill( l, cx, r.top + 1, 1, r.height() - 2, Terrain.CHASM );
		} else {
			Painter.fill( l, r.left + 1, cy, r.width() - 2, 1, Terrain.CHASM );
		}
		Painter.set( l, cx, cy, Terrain.EMPTY_SP );
		Point far = new Point( e.x == r.left ? r.right - 1 : e.x == r.right ? r.left + 1 : cx,
				e.y == r.top ? r.bottom - 1 : e.y == r.bottom ? r.top + 1 : cy );
		Item prize = Generator.randomUsingDefaults();
		if (prize != null) l.drop( prize, l.pointToCell( far ) ).type = Heap.Type.CHEST;
	}

	// ===== special rooms (one per floor) =====

	public static class Warehouse extends SpecialRoom {
		@Override
		public void paint( Level l ){
			house( l, this );
			loot( l, this, new SmallRation(), true );
			loot( l, this, new Gold( 60 ), true );
			lock( l, this );
		}
	}

	public static class Armory extends ArmoryRoom {
		@Override
		public void paint( Level l ){
			super.paint( l );
			guard( l, this, new RatArcher() );
			guard( l, this, new RatArcher() );
		}
	}

	public static class Lab extends LaboratoryRoom {
		@Override
		public void paint( Level l ){
			super.paint( l );
			guard( l, this, new RatMage() );
			guard( l, this, new RatMage() );
		}
	}

	public static class BridgeCache extends SpecialRoom {
		@Override
		public int minWidth(){ return 7; }

		@Override
		public int minHeight(){ return 7; }

		@Override
		public void paint( Level l ){
			bridgeHouse( l, this );
			entrance().set( Room.Door.Type.REGULAR );
		}
	}

	public static class Treasury extends SpecialRoom {
		@Override
		public void paint( Level l ){
			house( l, this );
			loot( l, this, new Gold( 90 ), true );
			loot( l, this, Generator.random(), true );
			guard( l, this, new RatArcher() );
			guard( l, this, new Albino() );
			lock( l, this );
		}
	}

	public static class Nest extends SpecialRoom {
		@Override
		public int minWidth(){ return 6; }

		@Override
		public int minHeight(){ return 6; }

		@Override
		public void paint( Level l ){
			house( l, this );
			for (int i = 0; i < 4; i++) guard( l, this, new Albino() );
			loot( l, this, Generator.random(), true );
			entrance().set( Room.Door.Type.REGULAR );
		}
	}

	// ===== secret rooms (one per floor) =====

	public static class Hideout extends SecretRoom {
		@Override
		public void paint( Level l ){
			house( l, this );
			loot( l, this, new Gold( 50 ), false );
			loot( l, this, new SmallRation(), false );
			loot( l, this, Generator.random( Generator.Category.SCROLL ), false );
			hidden( this );
		}
	}

	public static class Home extends SecretRoom {
		@Override
		public void paint( Level l ){
			house( l, this );
			Painter.set( l, left + 1, top + 1, Terrain.BOOKSHELF );
			loot( l, this, Generator.random(), true );
			hidden( this );
		}
	}

	public static class HiddenLab extends SecretLaboratoryRoom {
		@Override
		public void paint( Level l ){
			super.paint( l );
			loot( l, this, new EnergyCrystal().quantity( 3 ), false );
		}
	}

	public static class HiddenBridge extends SecretRoom {
		@Override
		public int minWidth(){ return 7; }

		@Override
		public int minHeight(){ return 7; }

		@Override
		public void paint( Level l ){
			bridgeHouse( l, this );
			hidden( this );
		}
	}

	public static class RoyalCache extends SecretRoom {
		@Override
		public void paint( Level l ){
			house( l, this );
			loot( l, this, new Gold( 120 ), true );
			loot( l, this, Generator.randomWeapon(), true );
			hidden( this );
		}
	}

	// ===== the rat shop (floor 6) =====

	public static class Shop extends ShopRoom {

		//the game's stock with rat cheese for its food, plus a rat flute and, one time in five, a rat potion
		public static ArrayList<Item> stock(){
			ArrayList<Item> items = generateItems();
			for (int i = 0; i < items.size(); i++){
				if (items.get( i ) instanceof Food) items.set( i, new RatCheese().quantity( items.get( i ).quantity() ) );
			}
			items.add( new RatFlute() );
			if (Random.Int( POTION_ROLL ) == 0) items.add( new RatPotion() );
			return items;
		}

		public static final int POTION_ROLL = 5;

		@Override
		public int spacesNeeded(){
			if (itemsToSpawn == null) itemsToSpawn = stock();
			return super.spacesNeeded();
		}

		@Override
		protected void placeShopkeeper( Level l ){
			RatMerchant m = new RatMerchant();
			m.pos = l.pointToCell( center() );
			l.mobs.add( m );
		}

		@Override
		protected void placeItems( Level l ){
			if (itemsToSpawn == null) itemsToSpawn = stock();
			super.placeItems( l );
		}
	}
}

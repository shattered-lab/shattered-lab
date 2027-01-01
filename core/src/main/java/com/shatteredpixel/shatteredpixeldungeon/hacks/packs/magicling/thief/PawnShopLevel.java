/*
 * Shattered Lab, content pack "Magic Ling: the nimble thief".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * PawnShopLevel: the fork's room "TombPawnShopRoom" with its map, as a floor of its own with a porch and stairs. The
 * goods are those of the game's own shop, one on every pedestal; the bookshelves in the corners can be burnt.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.thief;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class PawnShopLevel extends Level {

	//# wall, B bookshelf, ~ water, . floor, p pedestal, S statue, t the thief, D door, E stairs
	private static final String[] MAP = {
			"###############",
			"#~~~B#ppp#B~~~#",
			"#~~BBp~.~pBB~~#",
			"#~BBp~~.~~pBB~#",
			"#BBp.......pBB#",
			"##p~.S~.~S.~p##",
			"#p~~.~.~.~.~~p#",
			"#p....~t~....p#",
			"#p~~.~.~.~.~~p#",
			"##p~.S~.~S.~p##",
			"#BBp.......pBB#",
			"#~BBp~~.~~pBB~#",
			"#~~BBp~.~pBB~~#",
			"#~~~B#p.p#B~~~#",
			"#######D#######",
			"######...######",
			"######.E.######",
			"###############"
	};
	private static final int WIDTH = MAP[0].length();
	public static final int KEEPER = cellOf( 't' ), EXIT = cellOf( 'E' ), ARRIVAL = EXIT - WIDTH;

	private static int cellOf( char c ){
		for (int y = 0; y < MAP.length; y++) if (MAP[y].indexOf( c ) >= 0) return MAP[y].indexOf( c ) + y * MAP[y].length();
		return -1;
	}

	{
		color1 = 0x4b5a55;
		color2 = 0x7f9088;
		viewDistance = 16;
	}

	@Override public String tilesTex(){ return MagicLingThief.DIR + "tiles_tomb.png"; }
	@Override public String waterTex(){ return MagicLingThief.DIR + "water_tomb.png"; }

	@Override
	protected boolean build(){
		feeling = Feeling.NONE;
		setSize( WIDTH, MAP.length );
		for (int i = 0; i < length(); i++) map[i] = terrain( MAP[i / WIDTH].charAt( i % WIDTH ) );
		transitions.add( new LevelTransition( this, EXIT, LevelTransition.Type.BRANCH_ENTRANCE, 0, 0, LevelTransition.Type.BRANCH_EXIT ) );
		return true;
	}

	private static int terrain( char c ){
		switch (c){
			case '#': return Terrain.WALL;
			case 'B': return Terrain.BOOKSHELF;
			case '~': return Terrain.WATER;
			case 'p': return Terrain.PEDESTAL;
			case 'S': return Terrain.STATUE;
			case 't': return Terrain.EMPTY_DECO;
			case 'D': return Terrain.DOOR;
			case 'E': return Terrain.ENTRANCE;
			default: return Terrain.EMPTY_SP;
		}
	}

	@Override
	protected void createMobs(){
		NimbleThiefKeeper keeper = new NimbleThiefKeeper();
		keeper.pos = KEEPER;
		mobs.add( keeper );
	}

	@Override
	protected void createItems(){
		ArrayList<Item> goods = Goods.make();
		ArrayList<Integer> places = new ArrayList<>(), near = new ArrayList<>();
		for (int i = 0; i < length(); i++){
			if (map[i] == Terrain.PEDESTAL) places.add( i );
		}
		for (int y = 3; y < 12; y++) for (int x = 3; x < 12; x++){
			int c = x + y * WIDTH;
			if (map[c] == Terrain.EMPTY_SP && x != 7 && y != 7) near.add( c );
		}
		while (goods.size() < places.size()) goods.add( filler() );
		Random.shuffle( goods );
		places.addAll( near );
		for (int i = 0; i < goods.size() && i < places.size(); i++) drop( goods.get( i ), places.get( i ) ).type = Heap.Type.FOR_SALE;
	}

	private static Item filler(){
		switch (Random.Int( 4 )){
			case 0: return Generator.randomUsingDefaults( Generator.Category.POTION );
			case 1: return Generator.randomUsingDefaults( Generator.Category.SCROLL );
			case 2: return new SmallRation();
			default: return new Torch();
		}
	}

	//the goods of the game's shops
	private abstract static class Goods extends ShopRoom {
		static ArrayList<Item> make(){ return generateItems(); }
	}

	@Override public Actor addRespawner(){ return null; }
	@Override public int mobLimit(){ return 0; }

	@Override
	public int randomRespawnCell( Char ch ){
		for (int i = 0; i < 100; i++){
			int c = ARRIVAL + Random.element( new Integer[]{ 0, -1, 1 } );
			if (Actor.findChar( c ) == null) return c;
		}
		return super.randomRespawnCell( ch );
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ){
		PawnShopBranch.WayBack w = Party.keeper().buff( PawnShopBranch.WayBack.class );
		if (w == null) Branches.toLibrary( Branches.byId( PawnShopBranch.ID ) );
		else {
			w.detach();
			PawnShopBranch.travel( w.depth, w.branch, w.pos );
		}
		return true;
	}
}

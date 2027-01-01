/*
 * Shattered Lab, content pack "Magic Ling: Christmas".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * ChocoInnLevel: the fork's ChocoXmasLevel, 5x5 cells of floor under one painted picture.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;

public class ChocoInnLevel extends Level {

	private static final int SIZE = 9;
	public static final int CHOCO = 40, ENTRANCE = 67;

	{
		color1 = 0x801500;
		color2 = 0xa68521;
		viewDistance = 16;
	}

	@Override public String tilesTex(){ return Assets.Environment.TILES_CITY; }
	@Override public String waterTex(){ return Assets.Environment.WATER_CITY; }

	@Override
	protected boolean build(){
		feeling = Feeling.NONE;
		setSize( SIZE, SIZE );
		Painter.fill( this, 0, 0, SIZE, SIZE, Terrain.CUSTOM_DECO );
		Painter.fill( this, 2, 3, 5, 5, Terrain.EMPTY_SP );
		map[ENTRANCE] = Terrain.ENTRANCE;
		transitions.add( new LevelTransition( this, ENTRANCE, LevelTransition.Type.BRANCH_ENTRANCE, 0, 0, LevelTransition.Type.BRANCH_EXIT ) );
		Clearing c = new Clearing();
		c.pos( 0, 0 );
		customTiles.add( c );
		return true;
	}

	public static class Clearing extends CustomTilemap {
		{
			texture = MagicLingChristmas.DIR + "clearing.png";
			tileW = SIZE;
			tileH = SIZE;
		}

		@Override
		public Tilemap create(){
			Tilemap v = super.create();
			v.map( mapSimpleImage( 0, 0, 256 ), tileW );
			return v;
		}

		@Override
		public String name( int tileX, int tileY ){ return tileY < 3 ? Messages.get( ChocoInnLevel.class, "tree" ) : null; }

		@Override
		public String desc( int tileX, int tileY ){ return tileY < 3 ? Messages.get( ChocoInnLevel.class, "tree_desc" ) : null; }
	}

	@Override
	protected void createMobs(){
		Choco choco = new Choco();
		choco.pos = CHOCO;
		mobs.add( choco );
	}

	@Override protected void createItems(){}
	@Override public Actor addRespawner(){ return null; }
	@Override public int mobLimit(){ return 0; }

	@Override
	public int randomRespawnCell( Char ch ){
		for (int c : new int[]{ ENTRANCE, ENTRANCE - 1, ENTRANCE + 1, ENTRANCE - SIZE }) if (Actor.findChar( c ) == null) return c;
		return super.randomRespawnCell( ch );
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ){
		Branches.toLibrary( Branches.byId( ChocoInnBranch.ID ) );
		return true;
	}
}

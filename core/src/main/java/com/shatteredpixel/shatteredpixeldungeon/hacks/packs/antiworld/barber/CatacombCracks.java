/*
 * Shattered Lab, content pack "Antiworld: Barber Catacombs".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * CatacombCracks: the cracked masonry of a catacomb floor drawn over the game's invisible decoration tile it stands
 * on (the fork's tile of its own terrain, from the catacombs' tile sheet). Examined, it shows the fork's name and
 * description.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;

public class CatacombCracks extends CustomTilemap {

	public CatacombCracks(){
		texture = Catacombs.TILES;
	}

	public CatacombCracks( int width, int height ){
		this();
		setRect( 0, 0, width, height );
	}

	private static CatacombLevel level(){
		return Dungeon.level instanceof CatacombLevel ? (CatacombLevel) Dungeon.level : null;
	}

	private int cell( int x, int y ){
		CatacombLevel l = level();
		return l == null ? -1 : x + tileX + (y + tileY) * l.width();
	}

	@Override
	public Tilemap create(){
		Tilemap v = super.create();
		int[] data = new int[tileW * tileH];
		updateAll( data );
		v.map( data, tileW );
		return v;
	}

	@Override
	protected void updateAll( int[] data ){
		CatacombLevel l = level();
		for (int i = 0; i < data.length; i++){
			int c = cell( i % tileW, i / tileW );
			data[i] = l != null && l.cracked( c ) ? Catacombs.TILE_CRACKED : -1;
		}
	}

	@Override
	protected boolean updateCell( int cell, int[] data ){
		CatacombLevel l = level();
		if (l == null) return false;
		int i = (cell % l.width() - tileX) + (cell / l.width() - tileY) * tileW;
		if (i < 0 || i >= data.length) return false;
		int t = l.cracked( cell ) ? Catacombs.TILE_CRACKED : -1;
		if (data[i] == t) return false;
		data[i] = t;
		return true;
	}

	@Override
	public String name( int tileX, int tileY ){
		CatacombLevel l = level();
		return l != null && l.cracked( cell( tileX, tileY ) ) ? Messages.get( CatacombLevel.class, "cracked_name" ) : null;
	}

	@Override
	public String desc( int tileX, int tileY ){
		CatacombLevel l = level();
		return l != null && l.cracked( cell( tileX, tileY ) ) ? Messages.get( CatacombLevel.class, "cracked_desc" ) : null;
	}
}

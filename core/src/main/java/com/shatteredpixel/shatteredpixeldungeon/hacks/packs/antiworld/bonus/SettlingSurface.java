/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * SettlingSurface: the sludge and the bridges of the Settling Tanks drawn over the floor. The terrain map
 * decides what can be walked on (sludge is CUSTOM_DECO_EMPTY, a bridge plain floor). The fork puts one
 * overlay on each cell; here one overlay covers the whole floor for the sludge and one for the bridges,
 * with the same first tile of each texture, so the floor draws in two calls instead of about 300.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

import java.util.Arrays;

public class SettlingSurface extends CustomTilemap {

	public static final String DIR = "environment/packs/antiworld_bonus/";

	private boolean bridge;
	private int[] cells = new int[0];

	public SettlingSurface(){
		texture = DIR + "settling_sludge.png";
	}

	//cells: the level cells this overlay covers
	public SettlingSurface( boolean bridge, int width, int height, int[] cells ){
		this.bridge = bridge;
		this.cells = cells;
		setRect( 0, 0, width, height );
		configure();
	}

	private void configure(){
		texture = DIR + (bridge ? "settling_bridge.png" : "settling_sludge.png");
	}

	public boolean bridge(){
		return bridge;
	}

	public boolean covers( int cell ){
		for (int c : cells) if (c == cell) return true;
		return false;
	}

	@Override
	public Tilemap create(){
		Tilemap t = super.create();
		int[] data = new int[tileW * tileH];
		Arrays.fill( data, -1 );
		for (int c : cells) if (c >= 0 && c < data.length) data[c] = 0;
		t.map( data, tileW );
		return t;
	}

	@Override
	public String name( int tileX, int tileY ){
		return Messages.get( BonusLevel.class, bridge ? "bridge" : "sludge" );
	}

	private static final String BRIDGE = "bridge", CELLS = "cells";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( BRIDGE, bridge );
		bundle.put( CELLS, cells );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		bridge = bundle.getBoolean( BRIDGE );
		cells = bundle.contains( CELLS ) ? bundle.getIntArray( CELLS ) : new int[0];
		configure();
	}
}

/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnomeSheet: the pack's item sheet (slot 55): the red key, the rocker's guitar and the prism shard, from the
 * fork's items.png.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class GnomeSheet {

	public static final PackSheet SHEET = PackSheet.register( 55, "sprites/packs/antiworld_gnomes.png", 256, 16 );

	private static int cell( int cell ){
		int image = SHEET.base + cell;
		SHEET.size( image, 16, 16 );
		return image;
	}

	public static final int RED_KEY = cell( 0 );
	public static final int ROCKER_GUITAR = cell( 1 );
	public static final int PRISM_SHARD = cell( 2 );
}

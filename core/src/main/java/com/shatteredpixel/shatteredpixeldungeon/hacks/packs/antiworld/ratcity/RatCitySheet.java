/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack's item sheet, slot 54: the rat dream, the rat flute and the rat potion, copied from the fork's
 * items.png. The rat cheese of the Rat City shop is the antiworld_items one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class RatCitySheet {

	public static final PackSheet SHEET = PackSheet.register( 54, "sprites/packs/antiworld_ratcity.png", 256, 16 );

	private static int cell( int cell ){
		int image = SHEET.base + cell;
		SHEET.size( image, 16, 16 );
		return image;
	}

	public static final int RAT_DREAM = cell( 0 );
	public static final int RAT_FLUTE = cell( 1 );
	public static final int RAT_POTION = cell( 2 );
}

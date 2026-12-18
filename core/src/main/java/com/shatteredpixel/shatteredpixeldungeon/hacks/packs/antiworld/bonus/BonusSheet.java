/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack's item sheet, slot 57: the sealed bubble, copied from the fork's items.png.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class BonusSheet {

	public static final PackSheet SHEET = PackSheet.register( 57, "sprites/packs/antiworld_bonus.png", 256, 16 );

	private static int cell( int cell ){
		int image = SHEET.base + cell;
		SHEET.size( image, 16, 16 );
		return image;
	}

	public static final int SEALED_BUBBLE = cell( 0 );
}

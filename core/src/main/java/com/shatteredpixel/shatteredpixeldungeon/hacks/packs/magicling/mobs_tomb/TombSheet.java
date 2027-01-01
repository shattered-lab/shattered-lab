/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * TombSheet: its item sprites, sprites/packs/magicling_mobs_tomb_items.png. Art from Magic Ling Pixel Dungeon
 * by LingASDJ (GPLv3).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class TombSheet {

	public static final PackSheet SHEET = PackSheet.register( 30, "sprites/packs/magicling_mobs_tomb_items.png", 256, 16 );

	private static int cell( int cell, int w, int h ){
		int image = SHEET.base + cell;
		SHEET.size( image, w, h );
		return image;
	}

	public static final int SOUL_ESSENCE = cell( 0, 12, 12 );
	public static final int SOUL_CRYSTAL = cell( 1, 13, 13 );
	public static final int TALISMAN = cell( 2, 14, 14 );
	public static final int BONE_KNIFE = cell( 3, 13, 13 );
}

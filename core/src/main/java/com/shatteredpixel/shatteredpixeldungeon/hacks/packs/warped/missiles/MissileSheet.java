/*
 * Shattered Lab
 * Item sprites of the "Warped: thrown weapons" pack: sprites/packs/warped_missiles.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class MissileSheet {

	public static final PackSheet SHEET = PackSheet.register(2, "sprites/packs/warped_missiles.png", 256, 32);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int BRICK           = cell(0, 15, 14);
	public static final int HUGE_SHURIKEN   = cell(1, 16, 16);
	public static final int SMALL_CHAKRAM   = cell(2, 14, 14);
	public static final int BOTTLE_FIRE     = cell(3, 12, 13);
	public static final int EMP_BOLA        = cell(4, 14, 13);
	public static final int HONEY_ARROW     = cell(5, 15, 15);
	public static final int MIND_ARROW      = cell(6, 12, 12);
	public static final int THROWING_WAVE   = cell(7, 14, 16);
	public static final int THROWING_SKULL  = cell(8, 8, 8);
	public static final int SKULL           = cell(9, 16, 11);
	public static final int WAVE            = cell(10, 12, 12);
	public static final int RICE_BALL       = cell(11, 15, 11);
	public static final int HOLY_WATER      = cell(12, 11, 16);
	public static final int JUPITERS_WRAITH = cell(13, 11, 15);
	//recoloured copies of the game's shuriken and dart (Warped draws these items with the plain ones)
	public static final int CURARE_SHURIKEN     = cell(14, 14, 14);
	public static final int FOREST_DART         = cell(15, 16, 16);
	public static final int INCENDIARY_SHURIKEN = cell(16, 14, 14);
}

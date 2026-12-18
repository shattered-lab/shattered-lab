/*
 * Shattered Lab
 * Item sprites of the "Re-ARranged: alchemy" pack: sprites/packs/rearranged_alchemy.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 * The pictures come from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class AlchemySheet {

	public static final PackSheet SHEET = PackSheet.register(39, "sprites/packs/rearranged_alchemy.png", 256, 16);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int BLUEPRINT = cell(0, 15, 14);
	public static final int AR_T6 = cell(1, 15, 16);
	public static final int SR_T6 = cell(2, 15, 16);
	public static final int HG_T6 = cell(3, 16, 16);
	public static final int GL_T6 = cell(4, 15, 15);
	public static final int RL_T6 = cell(5, 16, 16);
	public static final int TACTICAL_SHIELD = cell(6, 12, 16);
}

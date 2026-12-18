/*
 * Shattered Lab
 * Item sprites of the "Warped: Frozen Caves" pack: sprites/packs/warped_frozen.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class FrozenSheet {

	public static final PackSheet SHEET = PackSheet.register(27, "sprites/packs/warped_frozen.png", 256, 16);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int ICE_KEY = cell(0, 8, 14);
}

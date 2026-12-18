/*
 * Shattered Lab
 * Item sprites of the "Experienced: arena" pack: sprites/packs/experienced_arena.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.arena;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class ArenaSheet {

	public static final PackSheet SHEET = PackSheet.register(22, "sprites/packs/experienced_arena.png", 256, 16);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int TICKET = cell(0, 12, 12);
}

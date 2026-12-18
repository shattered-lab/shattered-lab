/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the pack's item sheet, cut from the fork's items.png (see the sprite manifest).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class PetSheet {

	public static final PackSheet SHEET = PackSheet.register(59, "sprites/packs/sprouted_pets.png", 256, 16);

	private static int cell(int cell, int w, int h) {
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int EGG            = cell(0, 11, 14);
	public static final int EASTER_EGG     = cell(1, 11, 14);
	public static final int STEEL_HONEYPOT = cell(2, 14, 12);
	public static final int WHISTLE        = cell(3, 8, 16);
	public static final int TOWEL          = cell(4, 14, 16);
}

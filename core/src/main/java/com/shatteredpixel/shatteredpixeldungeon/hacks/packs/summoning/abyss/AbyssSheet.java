/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * Item sprites of the Abyss pack: sprites/packs/summoning_abyss.png (256x16), sheet slot 42.
 * Cell 0 is the Chaosstone (10x15), from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class AbyssSheet {

	public static final PackSheet SHEET = PackSheet.register(42, "sprites/packs/summoning_abyss.png", 256, 16);

	private static int cell(int cell, int w, int h) {
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int CHAOSSTONE = cell(0, 10, 15);
}

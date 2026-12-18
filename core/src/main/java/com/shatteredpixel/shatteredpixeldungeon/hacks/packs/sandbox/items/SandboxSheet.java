/*
 * Shattered Lab, content pack "Sandbox: ring of time".
 * Item sprites of the pack: sprites/packs/sandbox_items.png (256x16), sheet slot 43.
 * Cell 0 is the ring of time (8x10), the citrine ring of Sandbox Pixel Dungeon by AlphaDraxonis (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sandbox.items;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class SandboxSheet {

	public static final PackSheet SHEET = PackSheet.register(43, "sprites/packs/sandbox_items.png", 256, 16);

	private static int cell(int cell, int w, int h) {
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int RING_TIME = cell(0, 8, 10);
}

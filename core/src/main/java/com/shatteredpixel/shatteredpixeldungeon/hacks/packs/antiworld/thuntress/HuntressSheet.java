package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public final class HuntressSheet {
	public static final String DIR = "sprites/packs/antiworld_tainted_huntress/";
	public static final PackSheet SHEET = PackSheet.register(51, "sprites/packs/antiworld_tainted_huntress.png", 256, 16);
	public static final int SPORE_BAG = cell(0), LIGHT_GLOVE = cell(1), FUNGAL_GROWTHS = cell(2),
			KOMBUCHA = cell(3), MOONSHINE = cell(4), SHROOMED = cell(5), SHARD = cell(6), SPROUTED_BAG = cell(7);

	private static int cell(int index) {
		int sprite = SHEET.base + index;
		SHEET.size(sprite, 16, 16);
		return sprite;
	}
}

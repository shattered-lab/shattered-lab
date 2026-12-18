/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the pack's item sheet, cut from the fork's items.png (see the sprite manifest), the plant images, the
 * dew charge icons, the tinkerer and the "Level Cleared!" banner of Dew Draw.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class DewSheet {

	public static final PackSheet SHEET = PackSheet.register(62, "sprites/packs/sprouted_dew.png", 256, 16);

	private static int cell(int cell, int w, int h) {
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int DEW_VIAL        = cell(0, 12, 12);
	public static final int YELLOW_DEWDROP  = cell(1, 10, 12);
	public static final int RED_DEWDROP     = cell(2, 10, 12);
	public static final int VIOLET_DEWDROP  = cell(3, 10, 10);
	public static final int YELLOW_GOO      = cell(4, 14, 11);
	public static final int RED_GOO         = cell(5, 14, 11);
	public static final int VIOLET_GOO      = cell(6, 14, 11);
	public static final int SEED_DEWCATCHER = cell(7, 10, 10);
	public static final int SEED_PHASESHIFT = cell(8, 10, 10);
	public static final int SEED_FLYTRAP    = cell(9, 10, 10);
	public static final int TOADSTOOL       = cell(10, 13, 14);

	//plant images: cells 112 and up of environment/terrain_features.png (TerrainFeaturesTilemap draws image + 7*16).
	//128 and 129 are Warped's apricot bush and waterweed; these three are the fork's plants.png cells 12, 14, 15
	public static final int PLANT_DEWCATCHER = 130;
	public static final int PLANT_PHASESHIFT = 131;
	public static final int PLANT_FLYTRAP    = 132;

	//the fork's dew charge icon (buffs.png and large_buffs.png, DEWCHARGE = 42)
	public static final String DIR = "sprites/packs/sprouted_dew/";
	public static final String DEWCHARGE_ICON = DIR + "dewcharge_icon.png";
	public static final String DEWCHARGE_ICON_LARGE = DIR + "dewcharge_icon_large.png";

	//the tinkerer (tinkerer.png, frames 12x14) and the fork's banners.png CLEARED cell (128x20)
	public static final String TINKERER = DIR + "tinkerer.png";
	public static final String LEVEL_CLEARED = DIR + "level_cleared.png";
}

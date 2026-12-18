/*
 * Shattered Lab
 * Item sprites of the "Experienced: fishing & smithing" pack: sprites/packs/experienced_fishing.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class FishingSheet {

	public static final PackSheet SHEET = PackSheet.register(13, "sprites/packs/experienced_fishing.png", 256, 16);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int BASIC_ROD = cell(0, 14, 13);
	public static final int GOLDEN_ROD = cell(1, 14, 13);
	public static final int NEUTRONIUM_ROD = cell(2, 14, 13);
	public static final int AVARITIA_ROD = cell(3, 14, 13);
	public static final int CHAOS_ROD = cell(4, 14, 13);
	public static final int SPIRITUAL_ROD = cell(5, 14, 13);
	public static final int FISHING_SPEAR = cell(6, 11, 11);
	public static final int STARLIGHT_SMASHER = cell(7, 16, 16);
	public static final int REGROWING_SLASHER = cell(8, 15, 16);
	public static final int FIRING_SNAPPER = cell(9, 14, 14);
	public static final int GLEAMING_STAFF = cell(10, 16, 16);
	public static final int FANTASMAL_STABBER = cell(11, 12, 12);
}

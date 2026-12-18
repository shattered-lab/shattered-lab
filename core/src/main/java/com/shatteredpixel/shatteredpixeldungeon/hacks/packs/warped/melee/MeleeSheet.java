/*
 * Shattered Lab
 * Item sprites of the "Warped: melee weapons" pack: sprites/packs/warped_melee.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class MeleeSheet {

	public static final PackSheet SHEET = PackSheet.register(1, "sprites/packs/warped_melee.png", 256, 32);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int AXE = cell(0, 12, 16);
	public static final int ASSASSINS_KNIFE = cell(1, 13, 13);
	public static final int BROAD_SWORD = cell(2, 13, 14);
	public static final int MAGE_STAFF = cell(3, 15, 15);
	public static final int SPORK = cell(4, 15, 15);
	public static final int ROYAL_SPORK = cell(5, 15, 15);
	public static final int MAGEBOOK = cell(6, 14, 16);
	public static final int FIGHTGLOVES = cell(7, 14, 14);
	public static final int NUNCHAKUS = cell(8, 14, 15);
	public static final int DUAL_KNIFE = cell(9, 14, 13);
	public static final int TRIANGOLO = cell(10, 16, 13);
	public static final int FLUTE = cell(11, 6, 16);
	public static final int WARDRUM = cell(12, 16, 16);
	public static final int TRUMPET = cell(13, 16, 12);
	public static final int HARP = cell(14, 15, 14);
	public static final int PRAYER_WHEEL = cell(15, 15, 15);
	public static final int STONE_CROSS = cell(16, 16, 16);
	public static final int TRICK_SAND = cell(17, 14, 14);
	public static final int MIRROR_DOLL = cell(18, 14, 16);
	public static final int WIND_BOTTLE = cell(19, 11, 15);
	public static final int HAND_LIGHT = cell(20, 15, 16);
	public static final int KNIFE = cell(21, 12, 13);
	public static final int LARGE_SWORD = cell(22, 14, 16);
	public static final int SABER = cell(23, 13, 15);
	public static final int SCALPEL = cell(24, 13, 13);
	public static final int WOODCUTTERS_AXE = cell(25, 14, 16);
	public static final int MASONS_HAMMER = cell(26, 16, 16);
}

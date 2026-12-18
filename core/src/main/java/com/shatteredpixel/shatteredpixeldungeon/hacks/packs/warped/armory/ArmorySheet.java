/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * Item sprites: sprites/packs/warped_armory.png.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class ArmorySheet {

	public static final PackSheet SHEET = PackSheet.register(16, "sprites/packs/warped_armory.png", 256, 16);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int LIFE_ARMOR = cell(0, 14, 13);
	public static final int SOLDIER_ARMOR = cell(1, 12, 13);
	public static final int PERFORMER_ARMOR = cell(2, 14, 13);
	public static final int ASCETIC_ARMOR = cell(3, 14, 15);
	public static final int FOLLOWER_ARMOR = cell(4, 15, 16);
	public static final int CERAMICS_ARMOR = cell(5, 14, 13);
	public static final int MACHINE_ARMOR = cell(6, 16, 13);
	public static final int BULLET_ARMOR = cell(7, 14, 11);
	public static final int ANKH_CHAIN = cell(8, 16, 16);
	public static final int FOOD_POUCH = cell(9, 14, 15);
	public static final int SCROLL_MULTI_UPGRADE = cell(10, 16, 16);
	public static final int SCROLL_REGROWTH = cell(11, 16, 16);
}

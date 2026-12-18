/*
 * Shattered Lab
 * Item sprites of the "Magic Ling: weapons II" pack: sprites/packs/magicling_weapons_b.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class WeaponsBSheet {

	public static final PackSheet SHEET = PackSheet.register(11, "sprites/packs/magicling_weapons_b.png", 256, 32);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int BLOOD_DAGGER = cell(0, 13, 13);
	public static final int ELECT_FLAIL = cell(1, 16, 15);
	public static final int ELECT_FLAIL_ON = cell(2, 16, 16);
	public static final int LANCE = cell(3, 16, 16);
	public static final int MAGNETIC_HAMMER = cell(4, 15, 16);
	public static final int SERRATED_RUNE_SWORD = cell(5, 16, 16);
	public static final int TWO_STICK = cell(6, 13, 16);
	public static final int BREAK = cell(7, 16, 16);
	public static final int CURSED_BLADE = cell(8, 16, 16);
	public static final int DEEPSEA_ANCHOR = cell(9, 16, 16);
	public static final int DENOR_SCYTHE = cell(10, 16, 15);
	public static final int DOOMSDAY_SCEPTER = cell(11, 14, 16);
	public static final int DOOR_PLANK = cell(12, 15, 16);
	public static final int EXORCIST_MAUL = cell(13, 16, 16);
	public static final int KILL_KING = cell(14, 16, 16);
	public static final int LIFE_CUTTER = cell(15, 16, 15);
	public static final int MORNING_STAR = cell(16, 15, 15);
	public static final int NAILING_SPEAR = cell(17, 16, 16);
	public static final int QUICK_SWORD = cell(18, 16, 15);
	public static final int REED_PIPE = cell(19, 11, 16);
	public static final int RITUAL_SWORD = cell(20, 13, 13);
	public static final int SOUTH_POINT_SWORD = cell(21, 16, 16);
	public static final int SPIKED_CHAKRAM = cell(22, 16, 15);
	public static final int MYRIAD_STAFF = cell(23, 16, 16);
	public static final int THE_DRIP = cell(24, 15, 16);
	public static final int TRAGIC_CODE = cell(25, 14, 13);
	public static final int TREE_LIST = cell(26, 14, 13);
	public static final int CLEAR_SWORD = cell(27, 15, 15);
	public static final int KING_AXE = cell(28, 16, 16);
	public static final int MOON_DAO = cell(29, 14, 16);
	public static final int RICE_SWORD = cell(30, 16, 16);
	public static final int SAI_PLUS = cell(31, 13, 14);
}

/*
 * Shattered Lab
 * Item sprites of the "Magic Ling: weapons I" pack: sprites/packs/magicling_weapons_a.png.
 * Keep cell indices in sync with the sprite sheet.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class MLSheet {

	public static final PackSheet SHEET = PackSheet.register(10, "sprites/packs/magicling_weapons_a.png", 256, 32);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int BLOOD_DIR = cell(0, 10, 11);
	public static final int BLOOD_DIED = cell(1, 16, 16);
	public static final int BOOM_SWORD = cell(2, 16, 13);
	public static final int DAIRIKYAN = cell(3, 16, 16);
	public static final int DRAGON_SHIELD = cell(4, 12, 16);
	public static final int FIRE_FISH = cell(5, 13, 13);
	public static final int FIVE_REN = cell(6, 16, 13);
	public static final int ICE_FISH = cell(7, 13, 13);
	public static final int ICE_LING = cell(8, 11, 12);
	public static final int IMPERIAL = cell(9, 16, 16);
	public static final int JUNGLE = cell(10, 16, 15);
	public static final int KING = cell(11, 16, 16);
	public static final int LIFE_TREE = cell(12, 16, 16);
	public static final int TORCH = cell(13, 14, 16);
	public static final int MERCHANT = cell(14, 14, 16);
	public static final int SDB = cell(15, 15, 16);
	public static final int HHB = cell(16, 16, 16);
	public static final int SEEKING = cell(17, 16, 16);
	public static final int SHOVEL = cell(18, 16, 16);
	public static final int SKY_SHIELD = cell(19, 13, 15);
	public static final int VOID = cell(20, 16, 16);
	public static final int WASH_CRIME = cell(21, 15, 14);
	public static final int WHITE_BLAST = cell(22, 16, 16);
	public static final int WITHERED = cell(23, 16, 16);
}

/*
 * Shattered Lab
 * Item sprites of the "Magic Ling: items" pack: sprites/packs/magicling_items.png.
 * Keep cell indices in sync with the sprite sheet.
 * Art from Magic Ling Pixel Dungeon by LingASDJ (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class MLItemSheet {

	public static final PackSheet SHEET = PackSheet.register(18, "sprites/packs/magicling_items.png", 256, 32);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int WAND_ANMY = cell(0, 16, 16);
	public static final int WAND_GODICE = cell(1, 16, 16);
	public static final int WAND_SCALE = cell(2, 16, 16);
	public static final int RING_ACC_EVASION = cell(3, 8, 10);
	public static final int RING_RETENACITY = cell(4, 8, 10);
	public static final int MAGNETIC_CROWN = cell(5, 14, 13);
	public static final int GOLD_IRON_HAMMER = cell(6, 16, 16);
	public static final int WRAITH_AMULET = cell(7, 14, 12);
	public static final int POTION_NO_WATER = cell(8, 10, 13);
	public static final int POTION_STORM = cell(9, 12, 14);
	public static final int CAKE = cell(10, 16, 16);
	public static final int CRIVUS = cell(11, 11, 14);
	public static final int LIGHT_FOOD = cell(12, 16, 16);
	public static final int QIE_CAKE = cell(13, 14, 11);
	public static final int RED_CRAB = cell(14, 16, 12);
	public static final int RICE_CAKE = cell(15, 11, 9);
	public static final int DUMPLING_RED = cell(16, 14, 14);
	public static final int DUMPLING_PINK = cell(17, 14, 14);
	public static final int DUMPLING_ORANGE = cell(18, 14, 14);
	public static final int DUMPLING_LINK = cell(19, 14, 14);
	public static final int SAKA_MEAT = cell(20, 16, 16);
	public static final int SCROLL_GOLEMS = cell(21, 15, 14);
	public static final int SCROLL_ROSE = cell(22, 16, 16);
}

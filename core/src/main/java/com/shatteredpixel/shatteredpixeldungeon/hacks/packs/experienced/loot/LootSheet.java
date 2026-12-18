/*
 * Shattered Lab
 * Item sprites of the "Experienced: treasure & curiosities" pack: sprites/packs/experienced_loot.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class LootSheet {

	public static final PackSheet SHEET = PackSheet.register(6, "sprites/packs/experienced_loot.png", 256, 32);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int GOO_BAG = cell(0, 14, 15);
	public static final int TENGU_BAG = cell(1, 14, 15);
	public static final int DM300_BAG = cell(2, 14, 15);
	public static final int DK_BAG = cell(3, 14, 15);
	public static final int GAMBLE_BAG = cell(4, 14, 15);
	public static final int ALCHEMY_BAG = cell(5, 14, 15);
	public static final int BIGGER_GAMBLE_BAG = cell(6, 14, 15);
	public static final int QUALITY_BAG = cell(7, 14, 15);
	public static final int BURNT_BAG = cell(8, 14, 15);
	public static final int IDEAL_BAG = cell(9, 14, 15);
	public static final int PLUTONIUM = cell(10, 12, 10);
	public static final int OSMIRIDIUM = cell(11, 10, 11);
	public static final int ENDERIUM = cell(12, 9, 10);
	public static final int ENERGITE = cell(13, 12, 14);
	public static final int FLASHBANG = cell(14, 13, 12); //unused: vanilla has its own flashbang
	public static final int SHOCK_BOMB = cell(15, 10, 13);
	public static final int IDENTIFY_BOMB = cell(16, 14, 16);
	public static final int STONE_DISARM = cell(17, 16, 16);
	public static final int WAND_EARTHBLAST = cell(18, 16, 16);
	public static final int WAND_UNSTABLE = cell(19, 16, 16);
	public static final int VAMPIRISM = cell(20, 8, 16);
	public static final int CHEESE = cell(21, 16, 12);
	public static final int CHEESE_CHUNK = cell(22, 10, 8);
	public static final int CLAYBALL = cell(23, 16, 16);
	public static final int MIDAS = cell(24, 15, 14);
	public static final int DETERMINATION = cell(25, 15, 14);
}

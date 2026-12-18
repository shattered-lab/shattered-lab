/*
 * Shattered Lab, content pack "Summoning: items".
 * SummonSheet: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Item sprites of the pack: sprites/packs/summoning_items.png.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class SummonSheet {

	public static final PackSheet SHEET = PackSheet.register(14, "sprites/packs/summoning_items.png", 256, 32);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int WEB_BOMB = cell(0, 14, 15);
	public static final int SUPPLY_BOMB = cell(1, 9, 15);
	public static final int STONE_AFFECTION = cell(2, 14, 12);
	public static final int STONE_DEEPENED_SLEEP = cell(3, 14, 12);
	public static final int WAND_CRYSTAL = cell(4, 14, 14);
	public static final int WAND_STARS = cell(5, 14, 14);
	public static final int WAND_BOUNCE = cell(6, 14, 14);
	public static final int AQUA_BLAST = cell(7, 11, 11);
	public static final int ARCANE_CATALYST = cell(8, 12, 11);
	public static final int ENRAGE = cell(9, 11, 11);
	public static final int CONTAIN = cell(10, 12, 11);
	public static final int ENCHANT_PARCHMENT = cell(11, 15, 14);
	public static final int POTION_CATALYST = cell(12, 6, 15);
	public static final int POTION_HOLY_FUROR = cell(13, 12, 13);
	public static final int BREW_RAGING = cell(14, 12, 14);
	public static final int SCROLL_AFFECTION = cell(15, 15, 14);
	public static final int SCROLL_CONFUSION = cell(16, 15, 14);
	public static final int SCROLL_PETRIFICATION = cell(17, 15, 14);
	public static final int CLEAVER = cell(18, 15, 16);
	public static final int STAR = cell(19, 11, 11);
}

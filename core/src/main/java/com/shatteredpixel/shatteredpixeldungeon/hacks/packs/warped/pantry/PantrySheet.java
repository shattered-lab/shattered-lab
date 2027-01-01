/*
 * Shattered Lab
 * Item sprites of the "Warped: food, potions & spells" pack: sprites/packs/warped_pantry.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class PantrySheet {

	public static final PackSheet SHEET = PackSheet.register(17, "sprites/packs/warped_pantry.png", 256, 64);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int APRICO = cell(0, 11, 11);
	public static final int BLACKBERRY = cell(1, 12, 13);
	public static final int BLUE_MILK = cell(2, 12, 12);
	public static final int BLUEBERRY = cell(3, 12, 13);
	public static final int BREAD = cell(4, 14, 9);
	public static final int CLOUDBERRY = cell(5, 13, 13);
	public static final int DATES = cell(6, 12, 12);
	public static final int DEATHCAP = cell(7, 11, 12);
	public static final int EAGLE_EGG = cell(8, 11, 12);
	public static final int EARTHSTAR = cell(9, 16, 15);
	public static final int FISH = cell(10, 16, 12);
	public static final int GOLDEN_JELLY = cell(11, 12, 11);
	public static final int GOLDEN_NUT = cell(12, 10, 10);
	public static final int GRAPE = cell(13, 9, 9);
	public static final int JACK_O_LANTERN = cell(14, 12, 13);
	public static final int MONSTER_MEAT = cell(15, 15, 11);
	public static final int NUT = cell(16, 10, 10);
	public static final int PEANUT = cell(17, 8, 9);
	public static final int PIXIE_PARASOL = cell(18, 11, 12);
	public static final int TOASTED_NUT = cell(19, 10, 10);
	public static final int CONSTITUTION = cell(20, 10, 14);

	public static final int CRIMSON_EPITHET = cell(21, 12, 12);
	public static final int DOOM_CALL = cell(22, 8, 16);
	public static final int ENCHANT_INFUSION = cell(23, 14, 13);
	public static final int EVOLUTION = cell(24, 10, 15);
	public static final int FORCE_PUSH = cell(25, 6, 14);
	public static final int FORCEFIELD = cell(26, 13, 16);
	public static final int HOLY_BLAST = cell(27, 14, 13);
	public static final int SPONTANEOUS_COMBUSTION = cell(28, 6, 14);
	public static final int SEASON_CHANGE = cell(29, 12, 12);

	public static final int POTION_MIGHT = cell(32, 12, 14);
	public static final int POTION_MENDING = cell(33, 12, 14);
	public static final int POTION_OVERHEALING = cell(34, 12, 14);
	public static final int POTION_BANANA = cell(35, 12, 14);
	public static final int POTION_LANTERN = cell(36, 12, 14);
	public static final int POTION_TOMATO_SOUP = cell(37, 12, 14);
	public static final int POTION_TIME = cell(38, 12, 14);
	public static final int POTION_LIGHTNING = cell(39, 12, 14);
	public static final int POTION_SUN = cell(40, 12, 14);
	public static final int POTION_LOVE = cell(41, 12, 14);
	public static final int POTION_HYPNO = cell(42, 12, 14);
	public static final int POTION_KIWI = cell(43, 12, 14);
	public static final int POTION_ABSOLUTE_ZERO = cell(44, 12, 14);
	public static final int POTION_ASH = cell(45, 12, 14);
	public static final int POTION_BALL_LIGHTNING = cell(46, 12, 14);
	public static final int POTION_BLEEDING = cell(47, 12, 14);
	public static final int POTION_BRAIN = cell(48, 12, 14);
	public static final int POTION_BUTTERBREAD = cell(49, 12, 14);
	public static final int POTION_CONTROL = cell(50, 12, 14);
	public static final int POTION_DEATH = cell(51, 12, 14);
	public static final int POTION_GLOOP = cell(52, 12, 14);
	public static final int POTION_HAIL = cell(53, 12, 14);
	public static final int POTION_SUPERNOVA = cell(54, 12, 14);
	public static final int POTION_PRESSURE = cell(55, 12, 14);
	public static final int ELIXIR_RESTORATION = cell(56, 16, 16);
	public static final int ELIXIR_VITALITY = cell(57, 16, 16);
	public static final int SEED_APRICOBUSH = cell(58, 10, 10);
	public static final int SEED_WATERWEED = cell(59, 10, 10);
	public static final int FEATHER_FALL = cell(60, 12, 12);
	public static final int POTION_MUSCLE = cell(61, 12, 14);
}

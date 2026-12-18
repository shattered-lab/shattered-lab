/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack's item sheet, slot 46: cells copied from the fork's items.png.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class ArmsSheet {

	public static final PackSheet SHEET = PackSheet.register(46, "sprites/packs/antiworld_arms.png", 256, 48);

	private static int cell(int cell){
		return cell( cell, 16, 16 );
	}

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	//the vampire's gear: six weapons, six armors and the thrown hand
	public static final int TWILIGHT_SWORD = cell(0);
	public static final int INFERNAL_DAGGER = cell(1);
	public static final int DEAD_HANDS = cell(2);
	public static final int GOLDEN_CREDO = cell(3);
	public static final int DONKEY_JAW = cell(4);
	public static final int BATTLE_STONE = cell(5);
	public static final int STALNGORN_PLATE = cell(6);
	public static final int LION_SKIN = cell(7);
	public static final int EMPEROR_CLOAK = cell(8);
	public static final int BOAR_SKIN = cell(9);
	public static final int GAS_MASK = cell(10);
	public static final int CANDIBOBER = cell(11);
	public static final int HAND_PROJECTILE = cell(12);

	//the betrayer's missiles and extracts
	public static final int AURELIA = cell(16);
	public static final int SLEEPY_CHAKRAM = cell(17);
	public static final int TENGU_SHURIKEN = cell(18);
	public static final int CRIMINAL_KNIVES = cell(19);
	public static final int CUPID_ARROW = cell(20);
	public static final int THROWING_PEAR = cell(21);
	public static final int EXTRACT_DARKNESS = cell(22);
	public static final int EXTRACT_EXTRACT = cell(23);
	public static final int EXTRACT_NIGHTMARE = cell(24);
	public static final int EXTRACT_DREAMS = cell(25);
	public static final int EXTRACT_JUMPING = cell(26);
	public static final int EXTRACT_PAIN = cell(27);

	//other weapons
	public static final int SVYATOZAR_GLORY = cell(32);
	public static final int EXCALIBUR = cell(33);
	public static final int BARBER_SCISSORS = cell(34);
	public static final int BARBER_COMB = cell(35);
	public static final int OGRIBATOR = cell(36);
	//the fork draws the Swiss knife as the game's own whip: a copy of it
	public static final int SWISS_KNIFE = cell(37, 14, 14);
}

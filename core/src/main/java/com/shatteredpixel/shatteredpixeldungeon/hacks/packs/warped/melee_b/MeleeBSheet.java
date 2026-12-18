/*
 * Shattered Lab, content pack "Warped: weapons II".
 * Item sprites: sprites/packs/warped_melee_b.png.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class MeleeBSheet {

	public static final PackSheet SHEET = PackSheet.register(12, "sprites/packs/warped_melee_b.png", 256, 32);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int ASSASSINS_SPEAR = cell(0, 16, 16);
	public static final int BEAM_SABER = cell(1, 16, 15);
	public static final int BIBLE = cell(2, 13, 16);
	public static final int CHAIN_FLAIL = cell(3, 16, 16);
	public static final int CHAIN_WHIP = cell(4, 14, 14);
	public static final int CROSS = cell(5, 14, 14);
	public static final int DEATH_SWORD = cell(6, 14, 16);
	public static final int DUAL_GREATSWORD = cell(7, 16, 16);
	public static final int FORCE_GLOVE = cell(8, 13, 15);
	public static final int HOLY_SWORD = cell(9, 16, 16);
	public static final int HOLY_SWORD_TRUE = cell(10, 16, 16);
	public static final int HUGE_SWORD = cell(11, 16, 16);
	public static final int LANCE = cell(12, 15, 15);
	public static final int LANCE_N_SHIELD = cell(13, 16, 15);
	public static final int MEISTER_HAMMER = cell(14, 16, 16);
	public static final int OBSIDIAN_SHIELD = cell(15, 12, 16);
	public static final int POCKET_KNIFE = cell(16, 11, 12);
	public static final int SHARP_KATANA = cell(17, 12, 16);
	public static final int SPEAR_N_SHIELD = cell(18, 16, 15);
	public static final int THUNDERBOLT = cell(19, 13, 13);
	public static final int TRUE_RUNIC_BLADE = cell(20, 14, 14);
	public static final int UNFORMED_BLADE = cell(21, 14, 15);
	public static final int UNHOLY_BIBLE = cell(22, 13, 16);
	public static final int SHOVEL = cell(23, 16, 16);
	public static final int SPADE = cell(24, 16, 16);
	public static final int MINERS_TOOL = cell(25, 16, 16);
	public static final int NEPTUNUS_TRIDENT = cell(26, 16, 16);
	public static final int ARES_SWORD = cell(27, 14, 14);
	public static final int CROM_AXE = cell(28, 15, 15);
	public static final int LOKIS_FLAIL = cell(29, 16, 14);
	public static final int BOOMERANG = cell(30, 14, 14);
	public static final int CHAINSAW = cell(31, 13, 13);
}


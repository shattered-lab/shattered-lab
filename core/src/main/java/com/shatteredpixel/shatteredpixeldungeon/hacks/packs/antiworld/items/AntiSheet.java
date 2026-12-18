/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack's item sheet, slot 45: cells copied from the fork's items.png.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class AntiSheet {

	public static final PackSheet SHEET = PackSheet.register(45, "sprites/packs/antiworld_items.png", 256, 64);

	private static int cell(int cell){
		int image = SHEET.base + cell;
		SHEET.size(image, 16, 16);
		return image;
	}

	//foods
	public static final int SAKE = cell(0);
	public static final int CHILI = cell(1);
	public static final int TWIX = cell(2);
	public static final int DEVIL_PINEAPPLE = cell(3);
	public static final int SLEEPY_ALE = cell(4);
	public static final int CHEESY_CHEETOS = cell(5);
	public static final int HOLY_MANGO = cell(6);
	public static final int BLUEBERRY = cell(7);
	public static final int ASTRONOMERS_SNACK = cell(8);
	public static final int SUPER_FOOD = cell(9);
	public static final int RAT_CHEESE = cell(10);
	public static final int DESERT_ROOT = cell(11);

	//wands, rings, brews, spells, shards
	public static final int NUCLEAR_WAND = cell(16);
	public static final int CURSED_WAND = cell(17);
	public static final int RING_SLOWING = cell(18);
	public static final int RING_NATURE = cell(19);
	public static final int RING_EPOCH = cell(20);
	public static final int RING_MAGIC = cell(21);
	public static final int RING_INFORMATION = cell(26);
	public static final int SUPERFROST = cell(22);
	public static final int WALL_SPELL = cell(23);
	public static final int ICE_SHARDS = cell(24);
	public static final int MASK_SHARDS = cell(25);

	//artifacts and trinkets
	public static final int STONE_SKULL = cell(32);
	public static final int HAND_CANNON = cell(33);
	public static final int STALNGORN_SLING = cell(34);
	public static final int CHARMING_RATTLE = cell(35);
	public static final int PEDOMETER = cell(36);
	public static final int SEED_LAUNCHER = cell(37);
	public static final int WEDDING_DOVE = cell(38);
	public static final int FUSED_VESSEL = cell(39);
	public static final int MEAT_CUBE = cell(40);
	public static final int CRIMINAL_SHADOW = cell(41);
	public static final int VLCFA = cell(42);
	public static final int ADVERTISING_POSTER = cell(43);
	public static final int BICH_PACKET = cell(44);
	public static final int CATEGORY_Y_MEAT = cell(45);
	public static final int OSSIFICATION = cell(46);

	//Indor shards
	public static final int SHARD_FREEDOM = cell(48);
	public static final int SHARD_POWER = cell(49);
	public static final int SHARD_MIRROR = cell(50);
	public static final int SHARD_EARTH = cell(51);
	public static final int SHARD_WEAPON = cell(52);
	public static final int SHARD_SKY = cell(53);
}

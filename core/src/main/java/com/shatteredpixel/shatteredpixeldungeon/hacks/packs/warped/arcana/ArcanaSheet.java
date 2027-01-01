/*
 * Shattered Lab
 * Item sprites of the "Warped: wands, rings, artifacts & bombs" pack: sprites/packs/warped_arcana.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 * Wand art tinted from the game's own wands (Amok, Avalanche, Blink, Firebolt, Slowness, Telekinesis,
 * Teleportation); Flock and Poison wands are from Overgrown Pixel Dungeon via Warped.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class ArcanaSheet {

	public static final PackSheet SHEET = PackSheet.register(5, "sprites/packs/warped_arcana.png", 256, 32);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int WAND_AMOK           = cell(0, 14, 14);
	public static final int WAND_AVALANCHE      = cell(1, 14, 14);
	public static final int WAND_BLINK          = cell(2, 14, 14);
	public static final int WAND_FIREBOLT       = cell(3, 14, 14);
	public static final int WAND_FLOCK          = cell(4, 14, 14);
	public static final int WAND_POISON         = cell(5, 14, 14);
	public static final int WAND_SLOWNESS       = cell(6, 14, 14);
	public static final int WAND_TELEKINESIS    = cell(7, 14, 14);
	public static final int WAND_TELEPORTATION  = cell(8, 14, 14);
	public static final int RING_SATING         = cell(9, 8, 10);
	public static final int RING_DISINTEGRATION = cell(10, 12, 11);
	public static final int RING_FROST          = cell(11, 10, 10);
	public static final int CANDLE_MIND_VISION  = cell(12, 15, 14);
	public static final int CLUSTER_BOMB        = cell(13, 10, 13);
	public static final int DIZZY_BOMB          = cell(14, 10, 13);
	public static final int DUMPLING_BOMB       = cell(15, 15, 12);
	public static final int HOLY_HAND_GRENADE   = cell(16, 10, 13);
	public static final int SMART_BOMB          = cell(17, 10, 13);
	public static final int CRIMSON_PHASE       = cell(18, 13, 13);
	public static final int MAGIC_QUIVER        = cell(19, 14, 15);
}

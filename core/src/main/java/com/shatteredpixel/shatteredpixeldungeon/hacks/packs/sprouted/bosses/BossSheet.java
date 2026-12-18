/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the pack's item sheet, cut from the fork's items.png (see the sprite manifest), and the monster and tile
 * sheets, copied from the fork's assets as they are.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class BossSheet {

	public static final PackSheet SHEET = PackSheet.register(60, "sprites/packs/sprouted_bosses.png", 256, 16);

	private static int cell(int cell, int w, int h) {
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	//the trophies (the fork's BONE, SHELL and COIN)
	public static final int BONE           = cell(0, 11, 11);
	public static final int CONCH_SHELL    = cell(1, 9, 14);
	public static final int ANCIENT_COIN   = cell(2, 10, 10);
	//the adamantite items
	public static final int ADAMANT_WEAPON = cell(3, 14, 14);
	public static final int ADAMANT_ARMOR  = cell(4, 16, 14);
	public static final int ADAMANT_RING   = cell(5, 8, 10);
	public static final int ADAMANT_WAND   = cell(6, 14, 14);
	//the fork's GOLDEN_KEY, which its golden skeleton key uses
	public static final int GOLDEN_KEY     = cell(7, 8, 14);
	//the wave the Crab King throws (the fork's WAVE): only drawn in flight
	public static final int WAVE           = cell(8, 16, 16);
	//Shadow Yog's drop (the fork's ORBOFZOT)
	public static final int ORB_OF_ZOT     = cell(9, 14, 14);
	//Tengu's trophy, the hideout key (the fork's ANCIENTKEY picture, with a black glow)
	public static final int TENGU_KEY      = cell(10, 8, 14);

	public static final int PALANTIR       = cell(11, 16, 16);

	private static final String DIR = "sprites/packs/sprouted_bosses/";

	public static final String SKELETON_KING = DIR + "skeletonkingskull.png";
	public static final String SKELETON_HAND = DIR + "skeletonhand1.png";
	public static final String CRAB_KING     = DIR + "crabking.png";
	public static final String SHELL         = DIR + "shell.png";
	public static final String THIEF_KING    = DIR + "thiefking.png";
	public static final String BANDIT_KING   = DIR + "banditking.png";
	public static final String SHADOW_YOG    = DIR + "shadowyog.png";
	public static final String ZOT            = DIR + "zot.png";
	public static final String ZOT_PHASE      = DIR + "zotphase.png";
	public static final String ORB_OF_ZOT_MOB = DIR + "orbofzot.png";

	//the Skeleton King's lair: the converted skeleton sheet with the fork's dead shrub (tiles_skeleton cell 47)
	//as the special statue, for the lair's shrubs
	public static final String TILES_SKELETON_LAIR = DIR + "tiles_skeleton_lair.png";
}

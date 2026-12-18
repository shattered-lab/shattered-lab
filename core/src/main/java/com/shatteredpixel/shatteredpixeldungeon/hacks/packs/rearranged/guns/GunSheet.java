/*
 * Shattered Lab
 * Item sprites of the "Re-ARranged: firearms" pack: sprites/packs/rearranged_guns.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 * The pictures come from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class GunSheet {

	public static final PackSheet SHEET = PackSheet.register(19, "sprites/packs/rearranged_guns.png", 256, 32);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int AR_T1 = cell(0, 12, 13);
	public static final int AR_T2 = cell(1, 13, 14);
	public static final int AR_T3 = cell(2, 15, 16);
	public static final int AR_T4 = cell(3, 16, 15);
	public static final int AR_T5 = cell(4, 15, 16);
	public static final int HG_T2 = cell(5, 11, 15);
	public static final int HG_T5 = cell(6, 12, 16);
	public static final int SMG_T2 = cell(7, 15, 15);
	public static final int SMG_T4 = cell(8, 13, 14);
	public static final int SMG_T5 = cell(9, 15, 15);
	public static final int MG_T3 = cell(10, 13, 15);
	public static final int MG_T5 = cell(11, 16, 15);
	public static final int SG_T3 = cell(12, 14, 16);
	public static final int SG_T5 = cell(13, 15, 16);
	public static final int SR_T3 = cell(14, 13, 16);
	public static final int SR_T5 = cell(15, 15, 16);
	public static final int GL_T3 = cell(16, 11, 13);
	public static final int GL_T5 = cell(17, 15, 15);
	public static final int RL_T4 = cell(18, 16, 16);
	public static final int RL_T5 = cell(19, 16, 16);
	public static final int FT_T5 = cell(20, 14, 15);
	public static final int LG_T5 = cell(21, 14, 16);

	public static final int BULLET = cell(22, 13, 13);
	public static final int BULLET_BELT = cell(23, 15, 15);

	//what flies when a gun fires
	public static final int SINGLE_BULLET = cell(24, 8, 8);
	public static final int TRIPLE_BULLET = cell(25, 11, 11);
	public static final int SNIPER_BULLET = cell(26, 8, 8);
	public static final int GRENADE_RED = cell(27, 7, 7);
	public static final int ROCKET = cell(28, 9, 9);
	//flamethrower and laser shots: nothing visible flies (an empty cell, no manifest line)
	public static final int NO_BULLET = cell(29, 0, 0);

	public static final int GUNSMITHING_TOOL = cell(30, 16, 13);
}

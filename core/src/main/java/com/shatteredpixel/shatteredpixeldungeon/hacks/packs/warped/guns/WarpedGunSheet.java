/*
 * Shattered Lab
 * Item sprites of the "Warped: SPS guns" pack: sprites/packs/warped_guns.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 * The pictures come from Warped Pixel Dungeon by GabriWar (GPLv3), who took them from SPS-PD by hmdzl001.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.guns;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class WarpedGunSheet {

	public static final PackSheet SHEET = PackSheet.register(26, "sprites/packs/warped_guns.png", 256, 16);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int MINI_GUN = cell(0, 14, 16);
	public static final int SHOOT_GUN = cell(1, 14, 16);
	public static final int MEGA_CANNON = cell(2, 16, 11);

	//what flies when they fire
	public static final int MINI_GUN_AMMO = cell(3, 6, 6);
	public static final int SHOOT_GUN_AMMO = cell(4, 10, 7);
	public static final int MEGA_CANNON_AMMO = cell(5, 15, 14);
}

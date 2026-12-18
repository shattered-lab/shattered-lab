/*
 * Shattered Lab
 * Item sprites of the "Re-ARranged: Archer" pack: sprites/packs/rearranged_archer.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 * The hero's own art (sprite sheet, avatar, talent and hero icons) is in sprites/packs/rearranged_archer/.
 * The pictures come from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class ArcherSheet {

	public static final PackSheet SHEET = PackSheet.register(33, "sprites/packs/rearranged_archer.png", 256, 16);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int WORN_SHORTBOW = cell(0, 12, 12);
	public static final int SHORTBOW      = cell(1, 13, 13);
	public static final int BOW           = cell(2, 15, 15);
	public static final int LONGBOW       = cell(3, 16, 16);
	public static final int GREATBOW      = cell(4, 16, 16);
	public static final int ARROW         = cell(5, 14, 14);
	public static final int ARROW_BAG     = cell(6, 14, 15);
	public static final int ARMOR_ARCHER  = cell(7, 12, 11);
	public static final int ARROW_BELT    = cell(8, 15, 15);

	//the hero's art
	public static final String DIR          = "sprites/packs/rearranged_archer/";
	public static final String HERO         = DIR + "archer.png";
	public static final String AVATAR       = DIR + "avatar.png";
	public static final String TALENT_ICONS = DIR + "talent_icons.png";
	public static final String HERO_ICONS   = DIR + "hero_icons.png";
	//placeholder: the fork's archer splash is a black picture, so this is the huntress's splash
	public static final String SPLASH       = "splashes/packs/rearranged_archer.jpg";

	//icons on hero_icons.png (ArcherClass.ICONS + n)
	public static final int ICON_BOWMASTER    = 0;
	public static final int ICON_JUGGLER      = 1;
	public static final int ICON_SHARPSHOOTER = 2;
	public static final int ICON_DASH         = 3;
	public static final int ICON_HUNT         = 4;
	public static final int ICON_SNIPE        = 5;
	public static final int ICON_JUGGLING     = 6;
	public static final int ICON_POWER_SHOT   = 7;
	public static final int ICON_SHARPSHOOTING = 8;

	//heroic energy's archer picture on talent_icons.png
	public static final int TALENT_HEROIC_ENERGY = 43;
}

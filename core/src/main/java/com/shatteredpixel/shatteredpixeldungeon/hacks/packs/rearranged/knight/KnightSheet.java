/*
 * Shattered Lab
 * Item sprites of the "Re-ARranged: Knight" pack: sprites/packs/rearranged_knight.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 * The hero's own art (sprite sheet, avatar, horse, talent and hero icons) is in sprites/packs/rearranged_knight/.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class KnightSheet {

	public static final PackSheet SHEET = PackSheet.register(31, "sprites/packs/rearranged_knight.png", 256, 16);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int KNIGHT_SHIELD = cell(0, 16, 15);
	public static final int ARMOR_KNIGHT  = cell(1, 14, 12);
	public static final int SADDLE        = cell(2, 14, 13);
	public static final int ROSARY        = cell(3, 14, 15);
	public static final int BROKEN_SHIELD = cell(4, 13, 10);

	//the hero's art
	public static final String DIR          = "sprites/packs/rearranged_knight/";
	public static final String HERO         = DIR + "knight.png";
	public static final String AVATAR       = DIR + "avatar.png";
	public static final String HORSE        = DIR + "spirit_horse.png";
	public static final String TALENT_ICONS = DIR + "talent_icons.png";
	public static final String HERO_ICONS   = DIR + "hero_icons.png";
	public static final String SPLASH       = "splashes/packs/rearranged_knight.jpg";

	//icons on hero_icons.png (KnightClass.ICONS + n)
	public static final int ICON_DEATHKNIGHT   = 0;
	public static final int ICON_HORSEMAN      = 1;
	public static final int ICON_CRUSADER      = 2;
	public static final int ICON_HOLY_SHIELD   = 3;
	public static final int ICON_STIMPACK      = 4;
	public static final int ICON_UNSTABLE_ANKH = 5;
	public static final int ICON_RIDE          = 6;
	public static final int ICON_PRAY          = 7;

	//heroic energy's knight picture on talent_icons.png
	public static final int TALENT_HEROIC_ENERGY = 43;
}

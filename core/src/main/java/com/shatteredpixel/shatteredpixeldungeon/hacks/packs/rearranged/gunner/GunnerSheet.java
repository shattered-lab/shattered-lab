/*
 * Shattered Lab
 * Item sprites of the "Re-ARranged: Gunner" pack: sprites/packs/rearranged_gunner.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 * The hero's own art (sprite sheet, avatar, talent and hero icons) is in sprites/packs/rearranged_gunner/.
 * All of it is taken from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon;
 * both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class GunnerSheet {

	public static final PackSheet SHEET = PackSheet.register(32, "sprites/packs/rearranged_gunner.png", 256, 16);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int ARMOR_GUNNER = cell(0, 15, 13);
	public static final int SPARE_MAG    = cell(1, 10, 13);
	//the fork's tier 1 handgun, never made as an item: the fork drew the class with it
	public static final int HG_T1        = cell(2, 10, 13);

	//the hero's art
	public static final String DIR          = "sprites/packs/rearranged_gunner/";
	public static final String HERO         = DIR + "gunner.png";
	public static final String AVATAR       = DIR + "avatar.png";
	public static final String TALENT_ICONS = DIR + "talent_icons.png";
	public static final String HERO_ICONS   = DIR + "hero_icons.png";
	public static final String SPLASH       = "splashes/packs/rearranged_gunner.jpg";

	//icons on hero_icons.png (GunnerClass.ICONS + n)
	public static final int ICON_OUTLAW           = 0;
	public static final int ICON_GUNSLINGER       = 1;
	public static final int ICON_SPECIALIST       = 2;
	public static final int ICON_RIOT             = 3;
	public static final int ICON_REINFORCED_ARMOR = 4;
	public static final int ICON_FIRST_AID_KIT    = 5;

	//heroic energy's gunner picture on talent_icons.png
	public static final int TALENT_HEROIC_ENERGY = 43;
}

/*
 * Shattered Lab
 * Item sprites of the "Re-ARranged: Samurai" pack: sprites/packs/rearranged_samurai.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 * The hero's own art (sprite sheet, avatar, talent and hero icons) is in sprites/packs/rearranged_samurai/.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class SamuraiSheet {

	public static final PackSheet SHEET = PackSheet.register(23, "sprites/packs/rearranged_samurai.png", 256, 16);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int SHEATH          = cell(0, 16, 16);
	public static final int ARMOR_SAMURAI   = cell(1, 12, 16);
	public static final int SWORD_AURA      = cell(2, 15, 15);
	public static final int SHEATH_FRAGMENT = cell(3, 13, 10);

	//the hero's art
	public static final String DIR          = "sprites/packs/rearranged_samurai/";
	public static final String HERO         = DIR + "samurai.png";
	public static final String AVATAR       = DIR + "avatar.png";
	public static final String TALENT_ICONS = DIR + "talent_icons.png";
	public static final String HERO_ICONS   = DIR + "hero_icons.png";
	public static final String SPLASH       = "splashes/packs/rearranged_samurai.jpg";

	//icons on hero_icons.png (SamuraiClass.ICONS + n)
	public static final int ICON_SLASHER      = 0;
	public static final int ICON_MASTER       = 1;
	public static final int ICON_SLAYER       = 2;
	public static final int ICON_AWAKE        = 3;
	public static final int ICON_SHADOW_BLADE = 4;
	public static final int ICON_KUNAI        = 5;
	public static final int ICON_SWORD_AURA   = 6;
	public static final int ICON_AWAKEN_OFF   = 7;
	public static final int ICON_AWAKEN_ON    = 8;

	//heroic energy's samurai picture on talent_icons.png
	public static final int TALENT_HEROIC_ENERGY = 43;
}

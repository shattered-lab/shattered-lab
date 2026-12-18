/*
 * Shattered Lab
 * Item sprites of the "RKPD2: Rat King" pack: sprites/packs/rkpd2_rat_king.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 * The hero's own art (sprite sheet, avatar, talent and hero icons) is in sprites/packs/rkpd2_rat_king/.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class RatKingSheet {

	public static final PackSheet SHEET = PackSheet.register(28, "sprites/packs/rkpd2_rat_king.png", 256, 16);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int ARMOR_RAT_KING = cell(0, 12, 6);

	//the hero's art
	public static final String DIR          = "sprites/packs/rkpd2_rat_king/";
	//16x17 frames in one row: idle 0-1, attack 2-5, run 6-10, die 11-14 (the sprite doesn't change with armor)
	public static final String HERO         = DIR + "ratkinghero.png";
	public static final int FRAME_W = 16, FRAME_H = 17;
	public static final String AVATAR       = DIR + "avatar.png";
	public static final String TALENT_ICONS = DIR + "talent_icons.png";
	public static final String HERO_ICONS   = DIR + "hero_icons.png";
	public static final String RAT_STATUE   = DIR + "rat_statue.png";
	public static final String SPLASH       = "splashes/packs/rkpd2_rat_king.jpg";

	//cells of the hero icon sheet
	public static final int ICON_KING  = 0;
	public static final int ICON_WRATH = 1;

	//cells of the talent icon sheet: the 17 talents in enum order, then heroic energy, then the 4 Wrath talents
	public static final int TALENT_HEROIC_ENERGY = 17;
}

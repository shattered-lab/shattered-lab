/*
 * Shattered Lab, content pack "Summoning: staffs".
 * StaffSheet: item sprites from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Sheet: sprites/packs/summoning_staffs.png.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class StaffSheet {

	public static final PackSheet SHEET = PackSheet.register(20, "sprites/packs/summoning_staffs.png", 256, 32);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int FROGGIT_STAFF         = cell(0, 14, 14);
	public static final int GREY_RAT_STAFF        = cell(1, 16, 16);
	public static final int SHEEP_STAFF           = cell(2, 16, 16);
	public static final int SLIME_STAFF           = cell(3, 16, 16);
	public static final int SKELETON_STAFF        = cell(4, 15, 15);
	public static final int CHICKEN_STAFF         = cell(5, 16, 16);
	public static final int FROST_ELEMENTAL_STAFF = cell(6, 15, 15);
	public static final int WIZARD_STAFF          = cell(7, 16, 16);
	public static final int ROBO_STAFF            = cell(8, 16, 16);
	public static final int GOO_STAFF             = cell(9, 16, 16);
	public static final int GNOLL_HUNTER_STAFF    = cell(10, 16, 16);
	public static final int MAGIC_MISSILE_STAFF   = cell(11, 14, 14);
	public static final int ROSE_STAFF            = cell(12, 14, 14);
	public static final int IMP_QUEEN_STAFF       = cell(13, 16, 16);
	public static final int SCROLL_ATTUNEMENT     = cell(14, 15, 14);
	public static final int SCROLL_SOUL_ENERGY    = cell(15, 15, 14);
	public static final int ELIXIR_ATTUNEMENT     = cell(16, 12, 14);
}

/*
 * Shattered Lab
 * Item sprites of the "Re-ARranged: trinkets, spells & katanas" pack: sprites/packs/rearranged_extras.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class ExtrasSheet {

	public static final PackSheet SHEET = PackSheet.register(15, "sprites/packs/rearranged_extras.png", 256, 48);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int WORN_KATANA         = cell(0, 13, 13);
	public static final int SHORT_KATANA        = cell(1, 14, 14);
	public static final int NORMAL_KATANA       = cell(2, 14, 15);
	public static final int LONG_KATANA         = cell(3, 15, 16);
	public static final int LARGE_KATANA        = cell(4, 12, 16);
	public static final int MACHETE             = cell(5, 15, 16);
	public static final int ENHANCED_MACHETE    = cell(6, 15, 16);
	public static final int DUAL_DAGGER         = cell(7, 16, 16);
	public static final int NUNCHAKU            = cell(8, 16, 16);

	public static final int FIRE_IMBUE          = cell(9, 11, 11);
	public static final int XRAY                = cell(10, 11, 11);
	public static final int FIREMAKER           = cell(11, 12, 11);
	public static final int ICEMAKER            = cell(12, 12, 11);
	public static final int RAPID_GROWTH        = cell(13, 8, 16);
	public static final int HANDY_BARRICADE     = cell(14, 8, 16);
	public static final int EVOLUTION           = cell(15, 10, 15);
	public static final int UPGRADE_DUST        = cell(16, 15, 11);
	public static final int ELECTRICITY_IMBUE   = cell(17, 12, 11);
	public static final int UNSTABLE_IDENTIFY   = cell(18, 12, 11);

	public static final int COMPASS             = cell(19, 16, 11);
	public static final int CRYSTAL_BALL        = cell(20, 12, 14);
	public static final int MAGNIFYING_GLASS    = cell(21, 14, 14);
	public static final int SUSPICIOUS_KEY      = cell(22, 8, 14);
	public static final int PINK_GEM            = cell(23, 11, 9);
	public static final int NECKLACE            = cell(24, 14, 15);
	public static final int GRINDSTONE          = cell(25, 14, 11);

	public static final int FIRST_AID_KIT       = cell(26, 16, 13);

	//the necklace with a gem set in it, in the order of the rings' gems (garnet, ruby, topaz, emerald, onyx,
	//opal, tourmaline, sapphire, amethyst, quartz, agate, diamond)
	public static final int[] NECKLACE_GEMS = new int[12];
	static {
		for (int i = 0; i < 12; i++) NECKLACE_GEMS[i] = cell(27 + i, 14, 15);
	}
}

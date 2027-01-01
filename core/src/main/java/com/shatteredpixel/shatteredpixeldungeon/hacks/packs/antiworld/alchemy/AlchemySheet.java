/*
 * Shattered Lab, content pack "Antiworld: enemy alchemy".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack's item sheet (slot 69).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class AlchemySheet {

	public static final PackSheet SHEET = PackSheet.register(69, "sprites/packs/antiworld_alchemy.png", 256, 32);

	private static int cell(int cell){
		int image = SHEET.base + cell;
		SHEET.size(image, 16, 16);
		return image;
	}

	public static final int RAT_PELT         = cell(0);
	public static final int GNOLL_FUR        = cell(1);
	public static final int BONE_SHARD       = cell(2);
	public static final int CHELICERA        = cell(3);
	public static final int DEMON_HIDE       = cell(4);
	public static final int NECROTIC         = cell(5);
	public static final int METAL_SCRAP      = cell(6);
	public static final int REMNANT          = cell(7);
	public static final int EXTRACT          = cell(8);
	public static final int QUINTESSENCE     = cell(9);
	public static final int BLOOD_GLAND      = cell(10);
	public static final int SCENT_GLAND      = cell(11);
	public static final int BONE_CORE        = cell(12);
	public static final int SPIDER_SILK      = cell(13);
	public static final int INFERNAL_HEART   = cell(14);
	public static final int GRAVE_ASH        = cell(15);
	public static final int ARC_CORE         = cell(16);
	public static final int ELEMENTAL_CORE   = cell(17);
	public static final int ELEMENTAL        = cell(18);
	public static final int COUNTER          = cell(19);
	public static final int COUNTER_ENHANCED = cell(20);
}

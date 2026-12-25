/*
 * Shattered Lab, content pack "Antiworld: tarot".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack's item sheet, slot 47: cells copied from the fork's items.png; the
 * phantom tome and wand are copies of the game's own holy tome and wand of magic missile, as the fork draws them.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class TarotSheet {

	public static final PackSheet SHEET = PackSheet.register(47, "sprites/packs/antiworld_tarot.png", 256, 64);

	private static int cell(int cell){
		return cell( cell, 16, 16 );
	}

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final PackSheet EXTRA = PackSheet.register(66, "sprites/packs/antiworld_arcana.png", 144, 32);

	public static final int PRIESTESS = cell(0);
	public static final int REV_PRIESTESS = cell(1);
	public static final int DEATH = cell(2);
	public static final int REV_DEATH = cell(3);
	public static final int LOVERS = cell(4);
	public static final int REV_LOVERS = cell(5);
	public static final int HIEROPHANT = cell(6);
	public static final int REV_HIEROPHANT = cell(7);
	public static final int FOOL = cell(16);
	public static final int REV_FOOL = cell(17);
	public static final int MAGICIAN = cell(18);
	public static final int REV_MAGICIAN = cell(19);
	public static final int CHARIOT = cell(20);
	public static final int REV_CHARIOT = cell(21);
	public static final int HANGED_MAN = cell(22);
	public static final int REV_HANGED_MAN = cell(23);
	public static final int EMPRESS = cell(24);
	public static final int REV_EMPRESS = cell(25);
	public static final int JUDGEMENT = cell(26);
	public static final int REV_JUDGEMENT = cell(27);
	public static final int WHEEL = cell(32);
	public static final int REV_WHEEL = cell(33);
	public static final int DEVIL = cell(34);
	public static final int REV_DEVIL = cell(35);
	public static final int MOON = cell(36);
	public static final int REV_MOON = cell(37);
	public static final int COOKBOOK = cell(48);
	public static final int PHANTOM_TOME = cell(49, 14, 16);
	public static final int PHANTOM_WAND = cell(50, 14, 14);
}

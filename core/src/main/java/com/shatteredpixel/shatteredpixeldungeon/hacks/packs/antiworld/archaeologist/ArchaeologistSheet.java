/*
 * Shattered Lab, content pack "Antiworld: archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack's item sheet (slot 68) and the hero's art (sprites/packs/antiworld_archaeologist/).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class ArchaeologistSheet {

	public static final PackSheet SHEET = PackSheet.register(68, "sprites/packs/antiworld_archaeologist.png", 256, 16);

	private static int cell(int cell){
		int image = SHEET.base + cell;
		SHEET.size(image, 16, 16);
		return image;
	}

	public static final int HOLY_PUNISHER = cell(0);
	public static final int THROAT_SPRAY  = cell(1);
	public static final int SALT          = cell(2);
	public static final int WALTZ_CROWN   = cell(3);

	public static final String DIR             = "sprites/packs/antiworld_archaeologist/";
	public static final String HERO            = DIR + "hero.png";
	public static final String AVATAR          = DIR + "avatar.png";
	public static final String EMBLEM          = DIR + "emblem.png";
	//the fork's archaeologist_talents.png: cell n is the n-th of the class's talents
	public static final String TALENT_ICONS    = DIR + "talent_icons.png";
	//cells 116 to 118 of the fork's hero_icons.png
	public static final String HERO_ICONS      = DIR + "hero_icons.png";
	public static final String AFTERGLOW       = DIR + "afterglow.png";
	public static final String AFTERGLOW_LARGE = DIR + "afterglow_large.png";

	//icons on HERO_ICONS: 0 petrified, 1 perfected (HeroSubClass)
	public static final int ICON_BURST = 2;

	//the quest: strange rooms, the memory and the scene of the Amulet
	public static final String LORE_FLOOR    = DIR + "lore_floor.png";
	public static final String LORE_FIXTURES = DIR + "lore_fixtures.png";
	public static final String MIST          = DIR + "mist.png";
	public static final String CORE          = DIR + "core.png";
	public static final String FX            = DIR + "fx.png";
	public static final String GLYPHS        = DIR + "ancient_glyphs.png";
	public static final String PROPHECY      = DIR + "prophecy_l2.json";
}

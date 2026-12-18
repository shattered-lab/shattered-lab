/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack's item sheet, slot 48: cells copied from the fork's items.png.
 * The hero's own art (sprite sheet, portrait, avatar, emblem, talent and hero icons, crown effects) is in
 * sprites/packs/antiworld_tainted_warrior/.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class TWSheet {

	public static final PackSheet SHEET = PackSheet.register(48, "sprites/packs/antiworld_tainted_warrior.png", 256, 16);

	private static int cell(int cell){
		int image = SHEET.base + cell;
		SHEET.size(image, 16, 16);
		return image;
	}

	public static final int KETTLEBELL           = cell(0);
	public static final int GHOST_KETTLEBELL     = cell(1);
	public static final int SPOILED_ALE          = cell(2);
	public static final int WINE                 = cell(3);
	public static final int CURSED_FREEDOM_SHARD = cell(4);
	//the fork's "power eternal" unlock (+1 starting strength, not ported): only the class info icon
	public static final int POWER_ETERNAL        = cell(5);
	public static final int BROKEN_KETTLEBELL    = cell(6);

	//the hero's art
	public static final String DIR          = "sprites/packs/antiworld_tainted_warrior/";
	public static final String HERO         = DIR + "tainted_warrior.png";
	//the fork's hero select button art; ours shows his standing frame in class armor, like every other hero's
	//button (PackClasses.selectIcon), so this is unused
	public static final String PORTRAIT     = DIR + "portrait.png";
	public static final String AVATAR       = DIR + "avatar.png";
	public static final String EMBLEM       = DIR + "emblem.png";
	public static final String TALENT_ICONS = DIR + "talent_icons.png";
	public static final String HERO_ICONS   = DIR + "hero_icons.png";
	public static final String FX_KETTLEBELL = DIR + "crown_kettlebell.png";
	public static final String FX_CHAIN     = DIR + "crown_chain.png";

	//icons on hero_icons.png (TaintedWarriorClass.ICONS + n)
	public static final int ICON_WEIGHTLIFTER = 0;
	public static final int ICON_SUMO         = 1;
	public static final int ICON_THROW        = 2;
	public static final int ICON_TRAINING     = 3;
	public static final int ICON_CHAINS       = 4;

	//heroic energy's warrior picture on talent_icons.png
	public static final int TALENT_HEROIC_ENERGY = 13;
}

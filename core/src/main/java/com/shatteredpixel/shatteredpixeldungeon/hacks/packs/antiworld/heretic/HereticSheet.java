/*
 * Shattered Lab, content pack "Antiworld: heretic".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack's item sheet, slot 53: cells copied from the fork's items.png.
 * The hero's own art (sprite sheet, avatar, emblem, talent icons, crown icons, spell icons, the disciple and
 * the crown effects) is in sprites/packs/antiworld_heretic/.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class HereticSheet {

	public static final PackSheet SHEET = PackSheet.register(53, "sprites/packs/antiworld_heretic.png", 256, 16);

	private static int cell(int cell){
		int image = SHEET.base + cell;
		SHEET.size(image, 16, 16);
		return image;
	}

	public static final int ANARCHIST_BOOK = cell(0);
	public static final int CROSS          = cell(1);
	//the cross in the hands of a tainted hero
	public static final int INVERTED_CROSS = cell(2);
	public static final int HERETIC_KNIFE  = cell(3);
	public static final int DARKNESS_SHARD = cell(4);
	//the fork's "powerful light" unlock (4% bleeding on hits, not ported): only the class info icon
	public static final int POWERFUL_LIGHT = cell(5);
	public static final int BLOODY_PAGE    = cell(6);

	//the hero's art
	public static final String DIR          = "sprites/packs/antiworld_heretic/";
	public static final String HERO         = DIR + "tainted_cleric.png";
	//the game's own cleric portrait: the fork has none for the heretic
	public static final String AVATAR       = DIR + "avatar.png";
	public static final String EMBLEM       = DIR + "emblem.png";
	//the fork's heretic_talents.png, byte for byte: cell n is the n-th talent of HereticClass.TALENTS
	public static final String TALENT_ICONS = DIR + "talent_icons.png";
	//the fork's apd_crown_abilities.png, byte for byte (3 columns): the heretic's crown icons are cells 15 to 17
	public static final String HERO_ICONS   = DIR + "crown_abilities.png";
	public static final String SPELL_ICONS  = DIR + "heretic_spells.png";
	public static final String DISCIPLE     = DIR + "loyal_disciple.png";
	public static final String FX_SIGIL     = DIR + "blood_target_sigil.png";
	public static final String FX_INJECTION = DIR + "lethal_injection_buff.png";

	//crown icons on crown_abilities.png (HereticClass.ICONS + n)
	public static final int ICON_HERESY       = 15;
	public static final int ICON_BLOODLETTING = 16;
	public static final int ICON_INJECTION    = 17;

	//the game's cleric picture of heroic energy (SPD talent_icons.png cell 186); the crown gives no tier 4 talents
	public static final int TALENT_HEROIC_ENERGY = 186;
}

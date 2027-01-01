/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * SpellSheet: where the pictures of this pack are; keep the cells in sync with sprites/packs/magicling_spellsword.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackBuffIcons;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public final class SpellSheet {

	public static final String DIR = "sprites/packs/magicling_spellsword/";
	public static final PackSheet SHEET = PackSheet.register( 73, DIR + "items.png", 256, 16 );

	private static int cell( int cell, int w, int h ){
		SHEET.size( SHEET.base + cell, w, h );
		return SHEET.base + cell;
	}

	/** The imperial exorcism sword in the hands of each subclass. */
	public static final int SWORD_SAINT     = cell( 0, 16, 16 );
	public static final int SWORD_OVERLIMIT = cell( 1, 16, 16 );
	public static final int FLY_BLADE       = cell( 2, 11, 11 );
	public static final int HUNTING_BLADE   = cell( 3, 11, 11 );
	public static final int AUTO_BLADE      = cell( 4, 11, 11 );
	public static final int ARMOR           = cell( 5, 14, 15 );
	public static final int EMBLEM          = cell( 6, 16, 16 );

	/** First icon number of the class: talents are cells of talent_icons.png, the others of hero_icons.png. */
	public static final int ICONS = 17000;
	public static final int ICON_ICE = ICONS, ICON_SAINT = ICONS + 1, ICON_OVERLIMIT = ICONS + 2,
			ICON_FROSTS = ICONS + 3, ICON_RIFT = ICONS + 4, ICON_WILL = ICONS + 5;

	private static final int BUFFS = PackBuffIcons.register( 17000, 6, DIR + "buffs.png", DIR + "large_buffs.png" );
	public static final int BUFF_MAGIC = BUFFS, BUFF_WILL = BUFFS + 1, BUFF_ULTIMATE = BUFFS + 2,
			BUFF_FORM = BUFFS + 3, BUFF_ICE = BUFFS + 4, BUFF_POSSESSION = BUFFS + 5;

	private SpellSheet(){}
}

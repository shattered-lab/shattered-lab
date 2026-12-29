/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

/** Where the pictures of this pack are. Keep the cells in sync with the sheets in sprites/packs/cram_yokai. */
public final class CramSheet {

	public static final String DIR = "sprites/packs/cram_yokai/";
	public static final String TALENT_ICONS = DIR + "talent_icons.png";
	public static final String HERO_ICONS = DIR + "hero_icons.png";

	public static final PackSheet SHEET = PackSheet.register(67, DIR + "items.png", 256, 256);

	private static int cell(int cell, int w, int h) {
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int CURSED_BALL      = cell(0, 10, 10);
	public static final int CURSED_BALL_AWAY = cell(1, 10, 10);
	public static final int ARMOR_ONI        = cell(2, 14, 13);
	public static final int STRAW_DOLL       = cell(3, 11, 13);
	public static final int BURST_BALL       = cell(4, 13, 8);
	public static final int KITSUNE_TAIL     = cell(5, 14, 14);
	public static final int ARMOR_KITSUNE    = cell(6, 14, 13);
	public static final int TUFT_OF_FUR      = cell(7, 14, 10);
	public static final int KANABO           = cell(8, 15, 15);
	public static final int IRON_FAN         = cell(9, 15, 14);
	public static final int OFFERING_COIN    = cell(10, 11, 11);

	/** The tail in the colors of every monster, in the order of Shape, and the same when it's tired of being that. */
	public static final int KITSUNE_TAILS       = SHEET.base + 16;
	public static final int KITSUNE_TAILS_TIRED = SHEET.base + 80;
	static {
		for (int i = 0; i < 49; i++) {
			cell(16 + i, 14, 14);
			cell(80 + i, 16, 16);
		}
	}

	/** First icon number of each class. Both use the same sheets, so a cell has the same number for both. */
	public static final int ONI = 14000;
	public static final int KITSUNE = 15000;

	public static final int ICON_KEEPER        = ONI;
	public static final int ICON_SPREADER      = ONI + 1;
	public static final int ICON_DODGEBALL     = ONI + 8;
	public static final int ICON_KAGOME_KAGOME = ONI + 9;
	public static final int ICON_STRAW_DOLL    = ONI + 10;

	public static final int ICON_CHIMERA    = KITSUNE + 2;
	public static final int ICON_TRUE_FOX   = KITSUNE + 3;
	public static final int ICON_BOSS_FACE  = KITSUNE + 11;
	public static final int ICON_THATS_HER  = KITSUNE + 12;
	public static final int ICON_REAL_SHAPE = KITSUNE + 13;
	/** What she can do as a monster, and one for two of these at once. */
	private static final int FIRST_TRICK    = KITSUNE + 16;
	public static final int ICON_TRICKS     = KITSUNE + 40;

	public static int trick(int trick) {
		return FIRST_TRICK + trick;
	}

	public static Image forTrick(int trick) {
		Image icon = new Image();
		PackClasses.heroIcon(icon, trick(trick));
		return icon;
	}

	/** Cells of custom/buffs_custom.png and custom/large_buffs_custom.png. */
	public static final int BUFF_TAGGED       = BuffIndicator.CUST;
	public static final int BUFF_KEEPER       = BuffIndicator.CUST + 1;
	public static final int BUFF_COMFORT_FOOD = BuffIndicator.CUST + 2;
	public static final int BUFF_MISREAD      = BuffIndicator.CUST + 3;
	public static final int BUFF_DANCING      = BuffIndicator.CUST + 4;
	public static final int BUFF_SHIFTED      = BuffIndicator.CUST + 5;
	public static final int BUFF_OFFERING     = BuffIndicator.CUST + 6;
	public static final int BUFF_UNTOUCHED    = BuffIndicator.CUST + 7;
	public static final int BUFF_BOSS_FACE    = BuffIndicator.CUST + 8;
	public static final int BUFF_THATS_HER    = BuffIndicator.CUST + 9;
	public static final int BUFF_GODDESS      = BuffIndicator.CUST + 10;

	private CramSheet() {
	}
}

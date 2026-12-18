/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the pack's item sheet, cut from the fork's items.png (see the sprite manifest), and the monster sheets.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedTiles;

public class KeySheet {

	public static final PackSheet SHEET = PackSheet.register(61, "sprites/packs/sprouted_keys.png", 256, 16);

	private static int cell(int cell, int w, int h) {
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	//the fork's ANCIENTKEY: the four keys differ by their glow
	public static final int ANCIENT_KEY  = cell(0, 8, 14);
	//the fork's RICEBOMB, which its fishing bomb uses
	public static final int FISHING_BOMB = cell(1, 10, 10);
	//the books of the book levels (the fork's BOOKOFDEAD, BOOKOFLIFE, BOOKOFTRANSCENDENCE)
	public static final int BOOK_DEAD      = cell(2, 13, 16);
	public static final int BOOK_LIFE      = cell(3, 13, 16);
	public static final int BOOK_TRANSCEND = cell(4, 13, 16);
	//the fork's SANCHIKARAH: the three pieces and the forged one (which glows) share it
	public static final int SANCHIKARAH    = cell(5, 16, 10);

	//monster sheets, copied from the fork's assets as they are
	public static final String DEW_PROTECTOR  = SproutedTiles.DIR + "dewprotector.png";
	public static final String ALBINO_PIRANHA = SproutedTiles.DIR + "albinopiranha.png";
	public static final String GOLD_THIEF     = SproutedTiles.DIR + "goldthief.png";
	//the Chasm's guardians
	public static final String FLYING_PROTECTOR = SproutedTiles.DIR + "flyingprotector.png";
	public static final String SENTINEL         = SproutedTiles.DIR + "sentinel.png";
}

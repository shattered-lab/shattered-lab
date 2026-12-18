// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// Item sprites of the pack: sprites/packs/toocruel_trials.png (256x16), sheet slot 44.
// Cell 0 is the Blackjack token (15x13), from the fork's sprites/items_TCPD.png (tcpd/sprites/TCPDItemSpriteSheet.kt).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public final class TcSheet {

	private TcSheet(){}

	public static final PackSheet SHEET = PackSheet.register(44, "sprites/packs/toocruel_trials.png", 256, 16);

	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int BLACKJACK_TOKEN = cell(0, 15, 13);
}

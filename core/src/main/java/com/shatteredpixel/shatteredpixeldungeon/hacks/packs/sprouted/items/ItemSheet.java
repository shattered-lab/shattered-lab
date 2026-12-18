/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the pack's item sheet, cut from the fork's items.png (see the sprite manifest), the monster sheets of
 * Mr Destructo, Mr Destructo 2.0, the seeking bombs and the rat boss, and the fork's Moon Fury icons.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class ItemSheet {

	public static final PackSheet SHEET = PackSheet.register( 63, "sprites/packs/sprouted_items.png", 256, 16 );

	private static int cell( int cell, int w, int h ) {
		int image = SHEET.base + cell;
		SHEET.size( image, w, h );
		return image;
	}

	public static final int MOONBERRY              = cell( 0, 12, 13 );
	public static final int FULL_MOONBERRY         = cell( 1, 12, 13 );
	public static final int RICE                   = cell( 2, 10, 10 );
	public static final int ACTIVE_MR_DESTRUCTO    = cell( 3, 15, 14 );
	public static final int INACTIVE_MR_DESTRUCTO  = cell( 4, 14, 14 );
	public static final int ACTIVE_MR_DESTRUCTO2   = cell( 5, 14, 14 );
	public static final int INACTIVE_MR_DESTRUCTO2 = cell( 6, 14, 14 );
	public static final int SEEKING_BOMB           = cell( 7, 10, 13 );
	public static final int SEEKING_CLUSTER_BOMB   = cell( 8, 10, 13 );
	public static final int AUTO_POTION            = cell( 9, 13, 13 );

	public static final String DIR = "sprites/packs/sprouted_items/";
	public static final String MR_DESTRUCTO = DIR + "mrdestructo.png";
	public static final String MR_DESTRUCTO2 = DIR + "mrdestructo2.png";
	public static final String SEEKING_BOMB_MOB = DIR + "seekingbomb.png";
	public static final String RAT_BOSS = DIR + "ratboss.png";

	//the fork's Moon Fury icon (buffs.png and large_buffs.png, MOON_FURY = 41)
	public static final String MOON_FURY_ICON = DIR + "moonfury_icon.png";
	public static final String MOON_FURY_ICON_LARGE = DIR + "moonfury_icon_large.png";
}

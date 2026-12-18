/*
 * Shattered Lab
 * Item sprites of the "Re-ARranged: Adventurer" pack: sprites/packs/rearranged_adventurer.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 * The hero's own art (sprite sheet, avatar, talent and hero icons), the Engineer's buildings, the wire
 * tiles and the vine rope are in sprites/packs/rearranged_adventurer/.
 * All art is from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class AdventurerSheet {

	public static final PackSheet SHEET = PackSheet.register(34, "sprites/packs/rearranged_adventurer.png", 256, 16);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int SHOVEL           = cell(0, 16, 16);
	public static final int SPADE            = cell(1, 16, 16);
	public static final int MINERS_TOOL      = cell(2, 16, 16);
	public static final int ROPE             = cell(3, 15, 16);
	public static final int ARMOR_ADVENTURER = cell(4, 15, 12);
	public static final int HOLED_POUCH      = cell(5, 14, 13);

	//the hero's art
	public static final String DIR          = "sprites/packs/rearranged_adventurer/";
	public static final String HERO         = DIR + "adventurer.png";
	public static final String AVATAR       = DIR + "avatar.png";
	public static final String TALENT_ICONS = DIR + "talent_icons.png";
	public static final String HERO_ICONS   = DIR + "hero_icons.png";
	public static final String SPLASH       = "splashes/packs/rearranged_adventurer.jpg";

	//the Engineer's buildings and wire, and the vine rope's link
	public static final String BARRICADE    = DIR + "barricade.png";
	public static final String WATCHTOWER   = DIR + "watchtower.png";
	public static final String CANNON       = DIR + "cannon.png";
	public static final String MACHINEGUN   = DIR + "machinegun.png";
	public static final String MORTAR       = DIR + "mortar.png";
	public static final String WIRE         = DIR + "wire.png";
	public static final String VINE_ROPE    = DIR + "vine_rope.png";

	//icons on hero_icons.png (AdventurerClass.ICONS + n)
	public static final int ICON_ENGINEER    = 0;
	public static final int ICON_EXPLORER    = 1;
	public static final int ICON_RESEARCHER  = 2;
	public static final int ICON_SPROUT      = 3;
	public static final int ICON_TREASUREMAP = 4;
	public static final int ICON_ROOT        = 5;
	public static final int ICON_BUILD       = 6;

	//heroic energy's adventurer picture on talent_icons.png
	public static final int TALENT_HEROIC_ENERGY = 43;
}

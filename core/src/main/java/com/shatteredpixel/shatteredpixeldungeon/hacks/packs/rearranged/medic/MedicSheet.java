/*
 * Shattered Lab
 * Item sprites of the "Re-ARranged: Medic" pack: sprites/packs/rearranged_medic.png.
 * Keep cell indices in sync with the sprite sheet.
 * Update the dimensions in register() when the sheet size changes.
 * The hero's own art (sprite sheet, avatar, talent and hero icons, support soldiers, buildings, the
 * green ray) is in sprites/packs/rearranged_medic/.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class MedicSheet {

	public static final PackSheet SHEET = PackSheet.register(35, "sprites/packs/rearranged_medic.png", 256, 16);

	//an image on this sheet: cell number from the manifest, and the sprite's size in it
	private static int cell(int cell, int w, int h){
		int image = SHEET.base + cell;
		SHEET.size(image, w, h);
		return image;
	}

	public static final int GAMMA_RAY_GUN  = cell(0, 12, 15);
	public static final int ARMOR_MEDIC    = cell(1, 14, 12);
	public static final int BROKEN_PILLBOX = cell(2, 13, 15);

	//the hero's art
	public static final String DIR           = "sprites/packs/rearranged_medic/";
	public static final String HERO          = DIR + "medic.png";
	public static final String AVATAR        = DIR + "avatar.png";
	public static final String TALENT_ICONS  = DIR + "talent_icons.png";
	public static final String HERO_ICONS    = DIR + "hero_icons.png";
	public static final String SUPPORT_FORCE = DIR + "support_force.png";
	public static final String MACHINE_GUN   = DIR + "machinegun.png";
	public static final String CANNON        = DIR + "cannon.png";
	public static final String MORTAR        = DIR + "mortar.png";
	public static final String GREEN_RAY     = DIR + "green_ray.png";
	public static final String SPLASH        = "splashes/packs/rearranged_medic.jpg";

	//icons on hero_icons.png (MedicClass.ICONS + n)
	public static final int ICON_SAVIOR          = 0;
	public static final int ICON_THERAPIST       = 1;
	public static final int ICON_MEDICAL_OFFICER = 2;
	public static final int ICON_HEAL_GENERATOR  = 3;
	public static final int ICON_ANGEL_WING      = 4;
	public static final int ICON_GAMMA_EMIT      = 5;
	public static final int ICON_FIRST_AID       = 6;
	public static final int ICON_COMMAND         = 7;

	//heroic energy's medic picture on talent_icons.png
	public static final int TALENT_HEROIC_ENERGY = 43;
}

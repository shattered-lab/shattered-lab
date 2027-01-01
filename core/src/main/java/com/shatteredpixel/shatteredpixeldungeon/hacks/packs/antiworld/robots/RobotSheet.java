/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack's item sheet (slot 70): one cell per part, in the order of RobotRules.Part.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public class RobotSheet {

	public static final PackSheet SHEET = PackSheet.register(70, "sprites/packs/antiworld_robots.png", 256, 32);

	static {
		for (RobotRules.Part p : RobotRules.Part.values()) SHEET.size(SHEET.base + p.ordinal(), 16, 16);
	}

	public static int image(RobotRules.Part part){
		return SHEET.base + part.ordinal();
	}
}

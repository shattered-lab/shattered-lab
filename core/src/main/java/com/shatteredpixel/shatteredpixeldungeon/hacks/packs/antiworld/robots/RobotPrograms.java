/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RobotPrograms: the example a player can start from.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

public final class RobotPrograms {

	private RobotPrograms(){}

	//it stays beside its owner, so it follows into a doorway before he turns a corner
	public static final String GUARDIAN =
			"% Guardian 1.2\n"
			+ "[tools]::std!if`mark<follow> [bigger] [hero]::Distance, 1:\n"
			+ "begin\n"
			+ "    [robot]::move!([hero]::PositionX,[hero]::PositionY)\n"
			+ "end\n"
			+ "[tools]::std!if`mark<attack> [equal] [robot]::Acted, false:\n"
			+ "begin\n"
			+ "    [tools]::std!if`mark<enemy> [unequal] [sensors]::NearestEnemy, null:\n"
			+ "    begin\n"
			+ "        [combat]::lightning!([sensors]::NearestEnemy)\n"
			+ "    end\n"
			+ "end\n";
}

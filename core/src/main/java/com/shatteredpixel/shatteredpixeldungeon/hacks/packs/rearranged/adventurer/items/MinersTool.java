/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Mining tool: a spade joined with the blacksmith's pickaxe (the pickaxe's INFUSE action, offered to the
 * Adventurer once the blacksmith's quest is done). As the spade, and deals 25% more damage to inorganic
 * enemies. Carrying it halves the time and hunger of the Engineer's building, as a pickaxe does.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerSheet;

public class MinersTool extends Spade {

	{
		defaultAction = AC_DIG;

		image = AdventurerSheet.MINERS_TOOL;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 5;
		DLY = 0.8f; //1.25x speed

		unique = true;
		bones = false;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		int dmg = super.proc( attacker, defender, damage );
		if (defender.properties().contains(Char.Property.INORGANIC)) dmg *= 1.25f;
		return dmg;
	}
}

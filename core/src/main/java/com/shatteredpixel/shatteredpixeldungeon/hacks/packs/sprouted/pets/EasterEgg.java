/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * items/EasterEgg.java. A bunny hatches from it once it has been carried for 10 turns; before that it is a
 * yolk. It is warmed on its own, not as one of the eggs. (The fork drops it from garden rooms in May and
 * June; here it is on the Library shelf.)
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

public class EasterEgg extends Egg {

	public static final int BUNNY = 10;

	{
		image = PetSheet.EASTER_EGG;
	}

	@Override
	public Class<? extends PET> hatchling() {
		return moves >= BUNNY ? Bunny.class : null;
	}
}

/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * items/ShadowDragonEgg.java. A shadow dragon hatches from it once it has been carried for 10 turns. Its
 * only source in the fork is the dragon cave, which Shattered Lab does not port, so it is on the Library
 * shelf. Same picture as the egg, as in the fork.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

public class ShadowDragonEgg extends Egg {

	public static final int SHADOW_DRAGON = 10;

	@Override
	public Class<? extends PET> hatchling() {
		return moves >= SHADOW_DRAGON ? ShadowDragon.class : null;
	}
}

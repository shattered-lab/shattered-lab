/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/Fairy.java. Hatches from an egg that was on 10 summoning traps.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.watabou.utils.Random;

public class Fairy extends PetFairy {

	{
		spriteClass = PetSprites.FairySprite.class;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		HT = level * 8;
		defenseSkill = 5 + level * level;
	}

	@Override
	protected int drMax() {
		return level * 2;
	}

	@Override
	protected boolean blesses() {
		return Random.Int(2) == 0;
	}
}

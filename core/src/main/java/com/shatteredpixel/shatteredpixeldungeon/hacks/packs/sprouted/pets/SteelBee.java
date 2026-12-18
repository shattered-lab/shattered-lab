/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/bee.java, "steel bee". Comes out of a steel honeypot. No special; it flies.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.watabou.utils.Random;

public class SteelBee extends PET {

	{
		spriteClass = PetSprites.SteelBeeSprite.class;
		flying = true;
		//the fork's bee has no special: its cooldown is 0 from the start and never used
		cooldown = 0;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		defenseSkill = 1 + level * 2;
		HT = (2 + level) * 8;
	}

	@Override
	protected int drMax() {
		return level * 4;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(HT / 5, HT / 2);
	}

	@Override
	public boolean hasSpecial() {
		return false;
	}

	@Override
	public boolean eats(Object food) {
		return PetFood.berry(food);
	}
}

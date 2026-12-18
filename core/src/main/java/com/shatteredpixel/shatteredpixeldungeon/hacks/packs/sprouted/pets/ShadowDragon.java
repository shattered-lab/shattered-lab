/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/ShadowDragon.java. Hatches from a shadow dragon egg carried for 10 turns.
 * Its breath does triple damage. It eats anything a pet eats.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class ShadowDragon extends PetDragon {

	{
		spriteClass = PetSprites.ShadowDragonSprite.class;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		HT = (5 + level) * 14;
		defenseSkill = 1 + level * level;
	}

	@Override
	protected int drMax() {
		return level * 5;
	}

	@Override
	protected int breathMultiplier() {
		return 3;
	}

	@Override
	protected void onReady() {
		GLog.w(Messages.get(this, "ready"));
	}

	@Override
	public boolean eats(Object food) {
		return PetFood.any(food);
	}
}

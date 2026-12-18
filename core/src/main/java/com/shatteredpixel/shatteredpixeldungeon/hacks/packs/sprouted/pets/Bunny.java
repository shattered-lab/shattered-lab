/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/Bunny.java. Hatches from an Easter egg carried for 10 turns.
 * Ready: its next hit is a vorpal bite, HT to 2 x HT.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

public class Bunny extends PET {

	{
		spriteClass = PetSprites.BunnySprite.class;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		HT = (2 + level) * 10;
		defenseSkill = 1 + level * 4;
	}

	@Override
	protected int regen() {
		return 20;
	}

	@Override
	protected int drMax() {
		return level * 5;
	}

	@Override
	public int damageRoll() {
		if (cooldown == 0){
			yell(Messages.get(this, "bite"));
			cooldown = COOLDOWN;
			return Random.NormalIntRange(HT, HT * 2);
		}
		return Random.NormalIntRange(HT / 5, HT / 2);
	}

	@Override
	protected void onReady() {
		yell(Messages.get(this, "ready"));
	}

	@Override
	public boolean eats(Object food) {
		return PetFood.meat(food);
	}
}

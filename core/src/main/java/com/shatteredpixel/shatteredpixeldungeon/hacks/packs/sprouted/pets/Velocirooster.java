/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/Velocirooster.java. Hatches from an egg that was in a fire once.
 * Ready: its next hit is a big bite, HT/2 to HT.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Nut;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.Random;

public class Velocirooster extends PET {

	{
		spriteClass = PetSprites.VelociroosterSprite.class;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		HT = (2 + level) * 5;
		defenseSkill = 1 + level;
	}

	@Override
	protected float regenChance() {
		return 0.05f;
	}

	@Override
	protected int drMax() {
		return level * 3;
	}

	@Override
	public int damageRoll() {
		if (cooldown == 0){
			yell(Messages.get(this, "bite"));
			cooldown = COOLDOWN;
			return Random.NormalIntRange(HT / 2, HT);
		}
		return Random.NormalIntRange(HT / 5, HT / 2);
	}

	@Override
	protected void onReady() {
		yell(Messages.get(this, "ready"));
	}

	@Override
	public boolean eats(Object food) {
		return food instanceof Plant.Seed || food instanceof Nut;
	}
}

/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/VioletDragon.java. Hatches from an egg that was hit by 5 poison traps.
 * Its breath poisons for level + 1 turns. Bites at 0.8 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class VioletDragon extends PetDragon {

	{
		spriteClass = PetSprites.VioletDragonSprite.class;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		HT = level * 14;
		defenseSkill = 5 + level * level;
	}

	@Override
	protected float regenChance() {
		return 0.2f;
	}

	@Override
	protected int drMax() {
		return level * 5;
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * 0.8f;
	}

	@Override
	protected void onReady() {
		GLog.w(Messages.get(this, "ready"));
	}

	@Override
	protected void breathEffect(Char enemy, int dmg) {
		if (enemy.isAlive()) Buff.affect(enemy, Poison.class).set(level + 1);
	}

	@Override
	public boolean eats(Object food) {
		return PetFood.meat(food) || PetFood.nut(food);
	}
}

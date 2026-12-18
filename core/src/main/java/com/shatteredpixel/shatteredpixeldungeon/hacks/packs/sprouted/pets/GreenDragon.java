/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/GreenDragon.java. Hatches from an egg that was struck by lightning 5 times.
 * Its breath is lightning: half as strong again on a target standing in water. Bites at 0.8 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Nut;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class GreenDragon extends PetDragon {

	{
		spriteClass = PetSprites.GreenDragonSprite.class;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		HT = level * 10;
		defenseSkill = 5 + level * level;
	}

	@Override
	protected float regenChance() {
		return 0.2f;
	}

	@Override
	protected int drMax() {
		return level * 3;
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * 0.8f;
	}

	@Override
	protected float timeToZap() {
		return 2f;
	}

	@Override
	protected boolean zapsAtOnce() {
		return true;
	}

	@Override
	protected void onReady() {
		GLog.w(Messages.get(this, "ready"));
	}

	@Override
	protected int breathDamage(Char enemy) {
		return PetFairy.lightning(enemy, super.breathDamage(enemy));
	}

	@Override
	protected Object breathSource() {
		return new DM100.LightningBolt();
	}

	@Override
	protected void breathEffect(Char enemy, int dmg) {
		if (enemy.sprite != null){
			enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
			enemy.sprite.flash();
		}
	}

	@Override
	public boolean eats(Object food) {
		return food instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.MonsterMeat
				|| PetFood.cooked(food) || PetFood.seed(food) || food instanceof Nut || PetFood.berry(food);
	}
}

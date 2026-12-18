/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/BlueDragon.java. Hatches from an egg that was frozen 5 times (once, in December).
 * Its breath freezes the target. It sings in December.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedClock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.MonsterMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class BlueDragon extends PetDragon {

	{
		spriteClass = PetSprites.BlueDragonSprite.class;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		HT = (3 + level) * 12;
		defenseSkill = 1 + level * level;
	}

	@Override
	protected int drMax() {
		return level * 4;
	}

	private static boolean december(){
		return SproutedClock.month() == SproutedClock.DECEMBER;
	}

	@Override
	protected void onReady() {
		GLog.w(Messages.get(this, december() ? "ready_december" : "ready"));
	}

	@Override
	protected String roar() {
		return december() ? Messages.get(this, "roar_december") : super.roar();
	}

	@Override
	protected void breathEffect(Char enemy, int dmg) {
		if (enemy.isAlive()) Buff.prolong(enemy, Frost.class, Frost.DURATION * Random.Float(1f, 1.5f));
		CellEmitter.get(enemy.pos).start(SnowParticle.FACTORY, 0.2f, 6);
	}

	@Override
	public boolean eats(Object food) {
		return food instanceof MonsterMeat || PetFood.cooked(food) || food instanceof FrozenCarpaccio || PetFood.seed(food);
	}
}

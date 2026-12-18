/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * DeathCap: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a deadly mushroom that hurts every enemy on the floor and you, and blinds you.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class DeathCap extends Mushroom {

	{
		image = PantrySheet.DEATHCAP;
		energy = (Hunger.STARVING - Hunger.HUNGRY) / 10f;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		GLog.w(Messages.get(this, "effect"));
		boolean lucky = Random.Int(10) == 1;
		for (Mob mob : Pantry.hostiles()) {
			mob.damage(Math.max(lucky ? 5 : 3, Math.round(mob.HP / 2f)), this);
			if (!lucky && mob.isAlive()) mob.aggro(hero);
		}
		hero.damage(Math.max(1, Math.round(hero.HP / 4f)), this);
		Buff.prolong(hero, Blindness.class, lucky ? Random.Int(5, 7) : Random.Int(6, 9));
	}
}

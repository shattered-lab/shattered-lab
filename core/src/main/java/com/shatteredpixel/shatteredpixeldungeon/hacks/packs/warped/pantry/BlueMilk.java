/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * BlueMilk: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a mushroom that slows every enemy on the floor and hastens you.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.BerryRegeneration;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class BlueMilk extends Mushroom {

	{
		image = PantrySheet.BLUE_MILK;
		energy = (Hunger.STARVING - Hunger.HUNGRY) / 10f;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		GLog.w(Messages.get(this, "effect"));
		boolean lucky = Random.Int(10) == 1;
		for (Mob mob : Pantry.hostiles()) {
			Buff.affect(mob, Slow.class, Slow.DURATION);
			//most of the time the milk heals them too
			if (!lucky) Buff.affect(mob, BerryRegeneration.class).set(mob.HT);
		}
		Buff.affect(hero, Haste.class, 20f);
		Buff.affect(hero, BerryRegeneration.class).set(hero.HT);
	}
}

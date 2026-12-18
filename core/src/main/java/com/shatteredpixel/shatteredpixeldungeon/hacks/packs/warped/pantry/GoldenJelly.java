/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * GoldenJelly: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a sticky mushroom that roots every enemy on the floor and makes you dizzy.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class GoldenJelly extends Mushroom {

	{
		image = PantrySheet.GOLDEN_JELLY;
		energy = (Hunger.STARVING - Hunger.HUNGRY) / 10f;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		GLog.w(Messages.get(this, "effect"));
		boolean lucky = Random.Int(10) == 1;
		for (Mob mob : Pantry.hostiles()) {
			Buff.prolong(mob, Roots.class, lucky ? 20 : 10);
		}
		Buff.affect(hero, Vertigo.class, lucky ? 1f : 3f);
	}
}

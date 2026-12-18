/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Earthstar: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a mushroom from another world that makes every enemy bleed and limp, and you too.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Earthstar extends Mushroom {

	{
		image = PantrySheet.EARTHSTAR;
		energy = (Hunger.STARVING - Hunger.HUNGRY) / 10f;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		GLog.w(Messages.get(this, "effect"));
		for (Mob mob : Pantry.hostiles()) {
			Buff.affect(mob, Bleeding.class).set(Math.max(0, (Dungeon.depth + 3) - mob.drRoll() / 2));
			Buff.prolong(mob, Cripple.class, Cripple.DURATION * 2);
		}
		hero.damage(Math.max(1, Math.round(hero.HP / 2f)), this);
		//the hero's own bleed is mitigated by armor, like the mobs' above
		Buff.affect(hero, Bleeding.class).set(Math.max(0, Dungeon.depth - hero.drRoll() / 2));
		Buff.prolong(hero, Cripple.class, Cripple.DURATION);
	}
}

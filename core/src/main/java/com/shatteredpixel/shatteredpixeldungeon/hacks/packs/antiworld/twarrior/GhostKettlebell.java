/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * What the Weightlifter gets from useful potions: used like food, it gives temporary strength, more and for
 * longer with the cool weights talent.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class GhostKettlebell extends Food {

	{
		image = TWSheet.GHOST_KETTLEBELL;
		energy = 0;
	}

	@Override
	protected void satisfy(Hero hero){
		int n = hero.pointsInTalent(Talent.COOL_WEIGHTS);
		TWBuffs.GhostStrength b = Buff.append(hero, TWBuffs.GhostStrength.class, TaintedWarriorClass.weightDuration(n));
		b.amount = TaintedWarriorClass.weightStrength(n);
	}
}

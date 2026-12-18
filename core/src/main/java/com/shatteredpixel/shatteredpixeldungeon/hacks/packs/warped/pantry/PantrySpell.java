/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PantrySpell: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Base of the pack's spells that need no target: casting one uses it up and takes a turn.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;

public abstract class PantrySpell extends Spell {

	//call when the spell has been cast
	protected void used() {
		detach(curUser.belongings.backpack);
		Invisibility.dispel();
		updateQuickslot();
		curUser.spendAndNext(Actor.TICK);
		Catalog.countUse(getClass());
		if (Random.Float() < talentChance) {
			Talent.onScrollUsed(curUser, curUser.pos, talentFactor, getClass());
		}
	}

	@Override
	public int energyVal() {
		return 4 * quantity;
	}
}

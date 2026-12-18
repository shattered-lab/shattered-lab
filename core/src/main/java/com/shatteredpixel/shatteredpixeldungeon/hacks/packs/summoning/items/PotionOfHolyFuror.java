/*
 * Shattered Lab, content pack "Summoning: items".
 * PotionOfHolyFuror: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: blesses the hero for four times as long as usual. A stand-alone potion (the fork's was an exotic potion): always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;

public class PotionOfHolyFuror extends Potion {

	{
		image = SummonSheet.POTION_HOLY_FUROR;
	}

	@Override
	public void reset() {
		super.reset();
		image = SummonSheet.POTION_HOLY_FUROR;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void apply(Hero hero) {
		Buff.prolong(hero, Bless.class, Bless.DURATION * 4f);
	}

	@Override
	public int value() {
		return 60 * quantity;
	}

	@Override
	public int energyVal() {
		return 12 * quantity;
	}
}

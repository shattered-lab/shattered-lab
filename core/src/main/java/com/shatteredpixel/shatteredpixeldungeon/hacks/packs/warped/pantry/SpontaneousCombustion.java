/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * SpontaneousCombustion: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: sets the caster on fire.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class SpontaneousCombustion extends PantrySpell {

	{
		image = PantrySheet.SPONTANEOUS_COMBUSTION;
	}

	@Override
	protected void onCast(Hero hero) {
		Buff.affect(hero, Burning.class).reignite(hero);
		GLog.w(Messages.get(this, "catch_fire"));
		used();
	}

	@Override
	public int value() {
		return 8 * quantity;
	}
}

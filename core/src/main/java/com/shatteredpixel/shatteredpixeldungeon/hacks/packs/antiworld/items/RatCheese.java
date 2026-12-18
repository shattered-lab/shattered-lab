/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Rat cheese: a meal that makes the hero invisible for 5 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class RatCheese extends Food {

	{
		image = AntiSheet.RAT_CHEESE;
		energy = Hunger.HUNGRY;
	}

	@Override
	protected void satisfy( Hero hero ){
		super.satisfy( hero );
		Buff.prolong( hero, Invisibility.class, 5f + eatingTime() );
	}

	@Override
	public int value(){
		return 8 * quantity;
	}
}

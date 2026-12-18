/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Super food: a feast. Well fed for 600 turns and five different random positive effects for 20 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class SuperFood extends Food {

	{
		image = AntiSheet.SUPER_FOOD;
		energy = Hunger.STARVING;
	}

	@Override
	protected void satisfy( Hero hero ){
		super.satisfy( hero );
		DevilPineapple.wellFed( hero, 600 );
		AstronomersSnack.randomBuffs( hero, 5, 20 + eatingTime() );
	}
}

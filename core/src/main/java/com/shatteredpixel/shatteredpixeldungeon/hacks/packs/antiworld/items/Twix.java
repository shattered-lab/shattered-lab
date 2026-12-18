/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Twix stick: 150 food and one alchemical energy.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class Twix extends Food {

	{
		image = AntiSheet.TWIX;
		energy = 150;
	}

	@Override
	protected void satisfy( Hero hero ){
		super.satisfy( hero );
		Dungeon.energy++;
	}
}

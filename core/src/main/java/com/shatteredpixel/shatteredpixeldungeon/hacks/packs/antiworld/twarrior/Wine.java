/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * One of the fork's unlock items of the Tainted Warrior (here a library item): +1 strength for 40 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class Wine extends Food {

	{
		image = TWSheet.WINE;
		energy = 0;
	}

	@Override
	protected void satisfy(Hero hero){
		Buff.append(hero, TWBuffs.WineStrength.class, 40 + eatingTime());
	}
}

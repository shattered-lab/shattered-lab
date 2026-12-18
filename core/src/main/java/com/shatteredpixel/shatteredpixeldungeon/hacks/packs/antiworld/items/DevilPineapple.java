/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Devil pineapple: a full meal that costs two thirds of the current HP and makes the hero well fed for
 * 120 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WellFed;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class DevilPineapple extends Food {

	public static final int WELL_FED = 120;

	{
		image = AntiSheet.DEVIL_PINEAPPLE;
		energy = Hunger.STARVING;
	}

	@Override
	protected void satisfy( Hero hero ){
		super.satisfy( hero );
		hero.HP -= hero.HP * 2 / 3;
		wellFed( hero, WELL_FED );
	}

	//the fork's WellFed.setDuration
	static void wellFed( Hero hero, int turns ){
		Buff.detach( hero, WellFed.class );
		Buff.affect( hero, WellFed.class ).extend( turns );
	}
}

/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Sake: 100 food; costs half the current HP and doubles the hero's attack damage for 40 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class Sake extends Food {

	public static final float TURNS = 40;

	{
		image = AntiSheet.SAKE;
		energy = 100;
	}

	@Override
	protected void satisfy( Hero hero ){
		super.satisfy( hero );
		hero.HP -= hero.HP / 2;
		Buff.prolong( hero, AntiBuffs.DoubleDamage.class, TURNS + eatingTime() );
	}
}

/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/food/Moonberry.java): the dungeon moon berry. A small food (10), and Moon Fury: the next hit deals
 * four times the damage. Half the time it also gives barkskin of twice the hero's max HP, losing 1 a turn.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class Moonberry extends Food {

	{
		image = ItemSheet.MOONBERRY;
		//the fork's (STARVING - HUNGRY) / 10 of its own hunger scale
		energy = 10f;
		bones = false;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_EAT )) {
			fury( hero, Random.Int( 2 ) == 1 );
		}
	}

	//F Moonberry.execute: the fury always, the barkskin in one case of two
	protected void fury( Hero hero, boolean barkskin ) {
		GLog.w( Messages.get( this, "fury" ) );
		Buff.affect( hero, MoonFury.class );
		if (barkskin) {
			Buff.affect( hero, Barkskin.class ).set( hero.HT * 2, 1 );
		}
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}

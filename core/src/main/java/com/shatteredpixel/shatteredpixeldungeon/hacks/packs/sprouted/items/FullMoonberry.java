/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/food/FullMoonberry.java): the dungeon full moon berry, a reward of the key levels at night. As the
 * moon berry, and the fury lasts for several hits (FullMoonFury); it also gives light.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

public class FullMoonberry extends Moonberry {

	{
		image = ItemSheet.FULL_MOONBERRY;
	}

	@Override
	protected void fury( Hero hero, boolean barkskin ) {
		super.fury( hero, barkskin );
		Buff.affect( hero, FullMoonFury.class );
		Buff.affect( hero, Light.class, Light.DURATION );
	}
}

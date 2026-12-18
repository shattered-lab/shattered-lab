/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Blueberry (the fork's Blueberry, renamed: the warped pantry has its own): a berry that heals 10 HP over
 * time and blesses for 10 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Berry;

public class AntiBlueberry extends Berry {

	public static final int HEAL = 10, BLESS = 10;

	{
		image = AntiSheet.BLUEBERRY;
	}

	@Override
	protected void satisfy( Hero hero ){
		super.satisfy( hero );
		Buff.affect( hero, Healing.class ).setHeal( HEAL, 0, 1 );
		Buff.prolong( hero, Bless.class, BLESS + eatingTime() );
	}
}

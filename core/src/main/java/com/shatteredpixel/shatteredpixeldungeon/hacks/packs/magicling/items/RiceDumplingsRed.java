/*
 * Shattered Lab, content pack "Magic Ling: items".
 * RiceDumplingsRed: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

public class RiceDumplingsRed extends RiceDumplings {

	{
		image = MLItemSheet.DUMPLING_RED;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.DUMPLING_RED;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		Buff.affect(hero, Healing.class).setHeal((int) (0.6f * hero.HT + 14), 0.25f, 0);
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: items".
 * RiceDumplingsPink: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

public class RiceDumplingsPink extends RiceDumplings {

	{
		image = MLItemSheet.DUMPLING_PINK;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.DUMPLING_PINK;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		Buff.affect(hero, ArcaneArmor.class).set(hero.lvl + 10, 10);
	}
}

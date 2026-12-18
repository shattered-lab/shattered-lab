/*
 * Shattered Lab, content pack "Magic Ling: items".
 * RiceDumplingsLink: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

public class RiceDumplingsLink extends RiceDumplings {

	{
		image = MLItemSheet.DUMPLING_LINK;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.DUMPLING_LINK;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		Buff.affect(hero, AdrenalineSurge.class).reset(1, AdrenalineSurge.DURATION / 2);
	}
}

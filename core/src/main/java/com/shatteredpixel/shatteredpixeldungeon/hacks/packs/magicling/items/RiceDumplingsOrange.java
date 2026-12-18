/*
 * Shattered Lab, content pack "Magic Ling: items".
 * RiceDumplingsOrange: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

public class RiceDumplingsOrange extends RiceDumplings {

	{
		image = MLItemSheet.DUMPLING_ORANGE;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.DUMPLING_ORANGE;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		Buff.affect(hero, ArtifactRecharge.class).set(30).ignoreHornOfPlenty = false;
	}
}

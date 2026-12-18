/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/SanChikarahTranscend.java): the piece of the SanChikarah on the Chasm's far pedestal. Dropped on the
 * Chasm, it no longer counts as taken (a new one waits on the next visit); a fall in the Chasm breaks it
 * (ChasmBottomLevel).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;

public class SanChikarahTranscend extends SanChikarahPiece {

	@Override
	public int levelDepth() {
		return SproutedBranch.CHASM;
	}

	@Override
	public void doDrop( Hero hero ) {
		if (Dungeon.level != null && onOwnLevel()) {
			SproutedState s = SproutedState.peek();
			if (s != null) s.dropped.remove( flag() );
		}
		super.doDrop( hero );
	}
}

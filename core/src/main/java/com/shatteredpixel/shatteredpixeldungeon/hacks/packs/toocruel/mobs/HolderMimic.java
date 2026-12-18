// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's HolderMimic (tcpd/actors/mobs/HolderMimic.kt): a weak mimic, at three quarters of a mimic's level, that
// only drops what it holds (its HoldingHeap buffs: items, chests, monsters).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MimicSprite;

public class HolderMimic extends Mimic {

	{
		spriteClass = MimicSprite.class;
	}

	//MIMICS_GRIND: as strong as a golden mimic (the fork's missing else left it at three quarters)
	@Override
	public void setLevel(int level){
		if (TooCruel.on(Tc.MIMICS_GRIND)) super.setLevel(Math.round(level * 1.33f));
		else super.setLevel(Math.round(level * 0.75f));
	}

	//no prize of its own, unless MIMICS_GRIND
	@Override
	protected void generatePrize(boolean useDecks){
		if (TooCruel.on(Tc.MIMICS_GRIND)) super.generatePrize(useDecks);
	}
}

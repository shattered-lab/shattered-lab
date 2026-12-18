/* Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), with Warped PD by GabriWar. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.HG;

public class HG_T6 extends HG {
	{
		image = AlchemySheet.HG_T6;

		tier = 6;
	}

	@Override
	public String desc(){
		if (!com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs.enabled(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs.byId("rearranged_alchemy"))) return super.desc();
		return super.desc() + "\n\n" + AlchemyRecipes.hint(getClass());
	}
}

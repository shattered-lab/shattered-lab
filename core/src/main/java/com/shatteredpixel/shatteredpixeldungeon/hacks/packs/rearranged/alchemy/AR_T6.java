/* Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), with Warped PD by GabriWar. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.AR;

public class AR_T6 extends AR {
	{
		image = AlchemySheet.AR_T6;

		tier = 6;
	}

	@Override
	public String desc(){
		return super.desc() + "\n\n" + AlchemyRecipes.hint(getClass());
	}
}

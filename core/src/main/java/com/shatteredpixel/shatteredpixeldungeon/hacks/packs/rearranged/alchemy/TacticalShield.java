/* Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), with Warped PD by GabriWar. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.HG;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class TacticalShield extends HG {
	{
		image = AlchemySheet.TACTICAL_SHIELD;

		tier = 7;
	}

	@Override
	public int max(int lvl) {
		return  Math.round(3f*(tier+1)) +
				lvl*(tier-1);
	}

	@Override
	public int defenseFactor( Char owner ) {
		return 6+2*buffedLvl();			 //6 extra defence, plus 2 per level
	}

	public String statsInfo(){
		if (isIdentified()){
			return Messages.get(this, "stats_desc", 6+2*buffedLvl());
		} else {
			return Messages.get(this, "typical_stats_desc", 6);
		}
	}

	@Override
	public String desc(){
		return super.desc() + "\n\n" + AlchemyRecipes.hint(getClass());
	}
}

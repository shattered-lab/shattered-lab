/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * What remains of a fallen knight: using it protects the user from the next hit.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class BrokenShield extends RemainsItem {

	{
		image = KnightSheet.BROKEN_SHIELD;
	}

	@Override
	protected void doEffect(Hero hero){
		Buff.affect(hero, DRBuff.class);
	}

	//taken by Hero.defenseProc through KnightClass: the next hit does no damage
	public static class DRBuff extends Buff {

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.ARMOR;
		}
	}
}

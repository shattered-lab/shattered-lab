/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Bundle;

public class BlessLingJing extends Buff {
	private int turns;
	public static class LanterBarrier extends Barrier {}

	@Override
	public boolean act(){
		if (Statistics.deepestFloor>=11 || !(target instanceof Hero)
				|| ((Hero)target).belongings.getItem(LingJing.class)==null){
			Buff.detach(target,LanterBarrier.class);
			detach();
			return true;
		}
		if (target.HP==target.HT && target.buff(LanterBarrier.class)==null && ++turns>=15){
			Buff.affect(target,LanterBarrier.class).setShield(20);
			turns = 0;
		}
		spend(TICK);
		return true;
	}

	public void storeInBundle(Bundle b){
		super.storeInBundle(b);
		b.put("turns",turns);
	}

	public void restoreFromBundle(Bundle b){
		super.restoreFromBundle(b);
		turns = b.getInt("turns");
	}
}

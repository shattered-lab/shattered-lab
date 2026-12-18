// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's PermaBlind buff (tcpd/actors/buffs/PermaBlind.kt), Blindness: the hero is blind with no wall or chasm
// next to them, and gets vertigo after 3 such turns. Each wall or chasm cell next to the hero gives a turn back.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

public class PermaBlind extends Buff {

	private static final int CONFUSE_TIMEOUT = 3;
	private static final String CONFUSE = "confuse";

	{
		actPriority = HERO_PRIO - 1;
		//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	private int turnsToConfuse = CONFUSE_TIMEOUT;

	public int turnsToConfuse(){
		return turnsToConfuse;
	}

	@Override
	public boolean act(){
		//the Library pauses the run's modifiers
		if (TooCruel.paused()){
			spend(TICK);
			return true;
		}
		boolean weak = true;
		for (int c : PathFinder.NEIGHBOURS8){
			int cell = target.pos + c;
			if (Dungeon.level.solid[cell] || Dungeon.level.pit[cell]){
				weak = false;
				turnsToConfuse = Math.min(turnsToConfuse + 1, CONFUSE_TIMEOUT);
			}
		}
		if (weak){
			Buff.prolong(target, Blindness.class, 1f);
			if (--turnsToConfuse <= 0){
				Buff.prolong(target, Vertigo.class, 1f);
			}
		}
		spend(TICK);
		return true;
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(CONFUSE, turnsToConfuse);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		turnsToConfuse = bundle.getInt(CONFUSE);
	}
}

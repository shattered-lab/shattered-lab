// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's SimplifiedProgressionBuff (tcpd/actors/buffs/SimplifiedProgressionBuff.kt): the hero's level is the
// deepest floor reached, and nothing else gives experience.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.NoLevelCap;

public class SimplifiedProgressionBuff extends Buff implements TcBuffs.XpMultiplier, TcBuffs.SwitchLevel {

	{
		//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	@Override
	public float xpMultiplier(Class<?> source){
		return source == SimplifiedProgressionBuff.class ? 1f : 0f;
	}

	//the level the hero should have: the deepest floor, up to the level cap (Experienced's No level cap rule lifts it)
	public static int targetLevel(){
		return Math.min(Statistics.deepestFloor, NoLevelCap.maxLevel());
	}

	@Override
	public void onSwitchLevel(){
		Hero h = Party.of(this);
		if (h == null) return;
		int newLvl = targetLevel();
		while (h.lvl < newLvl){
			int before = h.lvl;
			h.earnExp(h.maxExp(), SimplifiedProgressionBuff.class);
			//a safety net only: every call gives a level
			if (h.lvl == before) break;
		}
	}
}

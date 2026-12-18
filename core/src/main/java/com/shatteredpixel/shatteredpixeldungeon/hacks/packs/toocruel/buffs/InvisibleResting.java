// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's InvisibleResting buff (tcpd/actors/buffs/InvisibleResting.kt), Let Them Rest: the hero is invisible while
// resting or asleep.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class InvisibleResting extends Buff {

	{
		//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	@Override
	public boolean act(){
		Char t = target;
		boolean sleeping = (t instanceof Hero && ((Hero) t).resting)
				|| (t instanceof Mob && ((Mob) t).state == ((Mob) t).SLEEPING)
				|| t.buff(MagicalSleep.class) != null
				|| t.buff(Sleep.class) != null;

		//the Library pauses the run's modifiers
		if (sleeping && !TooCruel.paused()){
			Buff.prolong(t, Hiding.class, 1f);
		}

		spend(TICK);
		return true;
	}

	public static class Hiding extends Invisibility {
		{
			announced = false;
			//act after the main buff to avoid flickering
			actPriority = BUFF_PRIO - 1;
		}

		@Override
		public int icon(){
			return BuffIndicator.NONE;
		}
	}
}

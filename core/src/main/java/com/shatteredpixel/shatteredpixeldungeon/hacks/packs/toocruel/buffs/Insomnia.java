// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Insomnia buffs (tcpd/actors/buffs/Insomnia.kt). On the hero: resting wakes it at once and raises 4
// wraiths that can't be hurt and fade away in 2 to 6 turns. InsomniaSpeed wakes a monster and doubles its speed;
// InsomniaSlowdown halves it again for 5 turns after it saw an enemy.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class Insomnia extends Buff {

	public static final int WRAITHS = 4;

	{
		//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	@Override
	public boolean act(){
		if (target instanceof Hero){
			Hero hero = (Hero) target;
			//the Library pauses the run's modifiers: rest there
			if (hero.resting && !TooCruel.paused()){
				hero.interrupt();
				Sample.INSTANCE.play(Assets.Sounds.CURSED);
				for (int i = 0; i < WRAITHS; i++){
					Wraith wraith = Wraith.spawnAt(hero.pos);
					if (wraith != null){
						Buff.affect(wraith, DelayedDecay.class).set(Random.IntRange(2, 6) * TICK, true, true);
						Buff.affect(wraith, AscensionChallenge.AscensionBuffBlocker.class);
					}
				}
				//the fork had no text for this
				GLog.n(Messages.get(this, "wakeup"));
			}
		} else {
			detach();
		}
		spend(TICK);
		return true;
	}

	public static class Speed extends Buff implements TcBuffs.Timescale {

		{
			revivePersists = true;
		}

		@Override
		public float speedFactor(){
			return 2f;
		}

		//once, when it is given: a sleeping monster wakes up
		@Override
		public boolean act(){
			if (target instanceof Mob){
				Mob mob = (Mob) target;
				if (mob.state == mob.SLEEPING){
					mob.beckon(mob.pos);
				}
			}
			return super.act();
		}
	}

	public static class Slowdown extends FlavourBuff implements TcBuffs.Timescale {

		public static final float DURATION = 5f;

		@Override
		public float speedFactor(){
			return 0.5f;
		}
	}
}

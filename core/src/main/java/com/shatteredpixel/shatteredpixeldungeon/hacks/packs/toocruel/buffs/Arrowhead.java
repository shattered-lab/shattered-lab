// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Arrowhead buff (tcpd/actors/buffs/Arrowhead.kt): every enemy that dies gives the hero a stack; the
// hero takes 30% more damage per stack (not from hunger), monsters take 10% more per stack. A stack is lost after
// 20 turns without a kill (420 with Thunderstruck, which starts the run with 9001 stacks).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class Arrowhead extends Buff implements TcBuffs.DamageAmplification {

	{
		type = buffType.POSITIVE;
		//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	private static final String STACKS = "arrowhead_stacks";

	private int stacks = 0;

	private static float stackCooldown(){
		return TooCruel.on(Tc.THUNDERSTRUCK) ? 420 : 20;
	}

	@Override
	public boolean act(){
		//the Library pauses the run's modifiers
		if (TooCruel.paused()){
			spend(TICK);
			return true;
		}
		stacks--;
		if (stacks <= 0){
			detach();
			return true;
		}
		spend(stackCooldown());
		return true;
	}

	public int stacks(){
		return stacks;
	}

	public Arrowhead addStack(){
		stacks++;
		postpone(stackCooldown());
		return this;
	}

	public Arrowhead set(int stacks){
		this.stacks = stacks;
		postpone(stackCooldown());
		return this;
	}

	@Override
	public float damageMultiplier(Object source){
		if (source instanceof Hunger) return 1f;
		return 1 + stacks * 0.3f;
	}

	@Override
	public int icon(){
		return BuffIndicator.FURY;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", stacks, Math.round(stacks * 100 * 0.3f), Math.round(stacks * 100 * 0.1f));
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(STACKS, stacks);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		stacks = bundle.getInt(STACKS);
	}

	//on every monster: it takes 10% more damage per stack of the hero
	public static class MobArrowhead extends Buff implements TcBuffs.DamageAmplification {

		{
			revivePersists = true;
		}

		@Override
		public float damageMultiplier(Object source){
			Arrowhead a = Party.of(this) == null ? null : Party.of(this).buff(Arrowhead.class);
			if (a == null) return 1f;
			return 1 + a.stacks * 0.1f;
		}
	}
}

// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's RevengeRage (tcpd/actors/buffs/RevengeRage.kt): a monster that saw another one killed with excess
// damage adds that excess to every hit it lands (up to 9001), for good.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.WindParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;

public class RevengeRage extends Buff implements TcBuffs.AttackAmplification {

	{
		type = buffType.POSITIVE;
	}

	private static final String BOOST = "attack_boost";

	private int boost = 0;

	public void add(int amount){
		boost += amount;
		boost = Math.min(boost, 9001);
	}

	public int boost(){
		return boost;
	}

	@Override
	public float flatAttackBonusPostMult(){
		return boost;
	}

	@Override
	public int icon(){
		return BuffIndicator.FURY;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", boost);
	}

	//red wind around the monster (the fork's coloured WindParticle factory); none while its sprite is hidden, and it
	//stops when the monster dies
	private final Emitter.Factory redWind = new Emitter.Factory(){
		@Override
		public void emit(Emitter emitter, int index, float x, float y){
			if (target == null || !target.isAlive() || target.sprite == null){
				emitter.on = false;
				emitter.autoKill = true;
				return;
			}
			if (!target.sprite.visible) return;
			WindParticle p = (WindParticle) emitter.recycle(WindParticle.class);
			p.color(0xFF0000);
			p.reset(x, y);
		}
	};

	private Emitter emitter;

	@Override
	public void fx(boolean on){
		if (emitter != null){
			emitter.on = false;
			emitter.autoKill = true;
			emitter = null;
		}
		if (on && target.sprite != null){
			emitter = target.sprite.emitter();
			if (emitter != null) emitter.pour(redWind, 0.1f);
		}
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(BOOST, boost);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		boost = bundle.getInt(BOOST);
	}
}

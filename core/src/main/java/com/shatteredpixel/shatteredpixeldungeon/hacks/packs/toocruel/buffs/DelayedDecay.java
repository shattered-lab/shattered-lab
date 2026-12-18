// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's DelayedDecay buff (tcpd/actors/buffs/DelayedDecay.kt): the char is removed after a delay, past the damage
// system and without experience; until then it can be made invulnerable.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class DelayedDecay extends Buff implements TcBuffs.Invulnerability {

	private static final String FX = "show_death_fx";
	private static final String INVULNERABLE = "invulnerable";

	private boolean fx = false;
	private boolean invulnerable = false;

	public void set(float delay, boolean fx, boolean invulnerable){
		timeToNow();
		postpone(delay);
		this.invulnerable = invulnerable;
		this.fx = fx;
	}

	@Override
	public boolean act(){
		if (fx && Dungeon.level.heroFOV[target.pos]){
			Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.25f);
			if (target.sprite != null) target.sprite.emitter().burst(ShadowParticle.UP, 10);
		}
		invulnerable = false;
		if (target instanceof Mob){
			((Mob) target).EXP = 0;
			//the fork only took the experience away; Mob.destroy still counted an enemy as slain (kills, badges,
			//Monk energy, the Lab's gold perk), so resting with Insomnia farmed them. A decayed mob is no kill.
			target.alignment = Char.Alignment.NEUTRAL;
		}
		target.destroy();
		if (target.sprite != null) target.sprite.die();
		spend(TICK);
		return true;
	}

	@Override
	public boolean isInvulnerable(Class<?> effect){
		return invulnerable;
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(FX, fx);
		bundle.put(INVULNERABLE, invulnerable);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		fx = bundle.getBoolean(FX);
		invulnerable = bundle.getBoolean(INVULNERABLE);
	}
}

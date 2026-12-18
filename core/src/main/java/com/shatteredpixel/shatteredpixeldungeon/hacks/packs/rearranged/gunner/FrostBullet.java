/*
 * Shattered Lab, content pack "Re-ARranged: Gunner".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Cold shot (Gunslinger talent "elemental bullets"): for 100 turns every bullet that hits chills the
 * target for 2 turns (75%) or freezes it for 10 (25%). The icon is the game's thrown weapon icon, tinted blue.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

public class FrostBullet extends FlavourBuff {

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	public static final float DURATION = 100f;

	public void proc(Char enemy){
		if (Random.Float() < 0.75f){
			Buff.affect(enemy, Chill.class, 2f);
		} else {
			//freezes after the hit, so the bullet's own damage doesn't break the ice
			Buff.affect(enemy, DelayedFreeze.class, 0f);
		}
		if (enemy.sprite != null) enemy.sprite.emitter().burst(SnowParticle.FACTORY, 2);
	}

	//the fork's anonymous delayed freeze, named so a save can restore it
	public static class DelayedFreeze extends FlavourBuff {

		{
			actPriority = VFX_PRIO;
		}

		@Override
		public boolean act(){
			Buff.affect(target, Frost.class, Math.round(Frost.DURATION / 2));
			return super.act();
		}
	}

	@Override
	public int icon(){
		return BuffIndicator.THROWN_WEP;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(0.2f, 0.2f, 1f);
	}

	@Override
	public float iconFadePercent(){
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}
}

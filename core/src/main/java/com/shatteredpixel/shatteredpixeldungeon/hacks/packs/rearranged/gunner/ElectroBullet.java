/*
 * Shattered Lab, content pack "Re-ARranged: Gunner".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Shock rounds (Gunslinger talent "elemental bullets"): for 100 turns every bullet that hits has a 25%
 * chance to paralyse the target for 2 turns. The icon is the game's thrown weapon icon, tinted yellow.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class ElectroBullet extends FlavourBuff {

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	public static final float DURATION = 100f;

	public void proc(Char enemy){
		if (Random.Float() < 0.25f){
			Buff.affect(enemy, Paralysis.class, 2f);
			if (enemy.sprite != null){
				enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
				enemy.sprite.flash();
			}
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		}
	}

	@Override
	public int icon(){
		return BuffIndicator.THROWN_WEP;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(1f, 1f, 0f);
	}

	@Override
	public float iconFadePercent(){
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}
}

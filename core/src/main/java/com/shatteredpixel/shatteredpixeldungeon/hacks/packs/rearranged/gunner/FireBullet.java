/*
 * Shattered Lab, content pack "Re-ARranged: Gunner".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Incendiary rounds (Gunslinger talent "elemental bullets"): for 100 turns every bullet that hits has a
 * 50% chance to set the target on fire (Gun.Bullet.proc via GunTalents). The fork's bullet icon is the
 * game's thrown weapon icon here, tinted red.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

public class FireBullet extends FlavourBuff {

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	public static final float DURATION = 100f;

	public void proc(Char enemy){
		if (Random.Float() < 0.5f){
			Buff.affect(enemy, Burning.class).reignite(enemy);
		}
		if (enemy.sprite != null) enemy.sprite.emitter().burst(FlameParticle.FACTORY, 2);
	}

	@Override
	public int icon(){
		return BuffIndicator.THROWN_WEP;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(1f, 0.2f, 0.2f);
	}

	@Override
	public float iconFadePercent(){
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}
}

/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * Nunchakus: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Nunchakus extends PackWeapon {

	{
		image = MeleeSheet.NUNCHAKUS;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1.1f;

		tier = 3;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (Random.Int(100) < 25) {
			Buff.prolong(defender, Paralysis.class, 2);
		}
		return super.proc(attacker, defender, damage);
	}

	//a whirl: two strikes in one motion, the first at full weight, the second at three quarters; neither can miss
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike(hero, target, (h, enemy) -> {
			final int boost = augment.damageFactor( 2 + buffedLvl() / 2 );
			new Flare( 5, 14 ).color( 0xCCCCCC, true ).show( h.sprite, 0.4f ).angularSpeed = 720;
			if (h.attack( enemy, 1f, boost, Char.INFINITE_ACCURACY )){
				SpatialSound.play( Assets.Sounds.HIT_CRUSH, enemy, 1f, 1.2f );
				if (enemy.isAlive() && h.attack( enemy, 0.75f, boost, Char.INFINITE_ACCURACY )){
					Wound.hit( enemy );
					SpatialSound.play( Assets.Sounds.HIT_CRUSH, enemy, 1f, 1.4f );
				}
				if (!enemy.isAlive()) onAbilityKill( h, enemy );
			}
		});
	}

	@Override
	public String abilityInfo() {
		return boostInfo(2 + (levelKnown ? buffedLvl() / 2 : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, 2 + level / 2);
	}
}

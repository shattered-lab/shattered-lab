/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * Spork: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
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

public class Spork extends PackWeapon {

	{
		image = MeleeSheet.SPORK;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.3f;

		tier = 3;
		DLY = 0.5f;
		ACC = 1.2f;
	}

	@Override
	public int max(int lvl) {
		return  3*(tier+1) +    //12 base, balanced by speed
				lvl*(tier+1);   //scaling unchanged
	}

	//the target is driven through and keeps bleeding
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike(hero, target, (h, enemy) -> {
			final int boost = augment.damageFactor( 4 + buffedLvl() );
			final float bleed = 3 + buffedLvl() / 2f;
			if (h.attack( enemy, 1f, boost, Char.INFINITE_ACCURACY )){
				SpatialSound.play( Assets.Sounds.HIT_STAB, enemy, 1f, 1.3f );
				if (enemy.isAlive()){
					Buff.affect( enemy, Bleeding.class ).set( bleed );
					Splash.at( enemy.pos, 0xAA1111, 5 );
				} else {
					onAbilityKill( h, enemy );
				}
			}
		});
	}

	@Override
	public String abilityInfo() {
		int b = 4 + (levelKnown ? buffedLvl() : 0);
		return boostInfo(b, Math.round( 3 + (levelKnown ? buffedLvl() : 0) / 2f ));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, 4 + level);
	}
}

/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * RoyalSpork: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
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

public class RoyalSpork extends PackWeapon {

	{
		image = MeleeSheet.ROYAL_SPORK;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.4f;

		tier = 4;
		DLY = 0.15f;
		ACC = 1f;
	}

	@Override
	public int max(int lvl) {
		return  2*(tier+1) +    //10 base, balanced by speed
				lvl*(tier+1);   //scaling unchanged
	}

	//a royal skewer, both victims bleed
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike(hero, target, (h, enemy) -> {
			final int boost = augment.damageFactor( 3 + buffedLvl() );
			final float bleed = 2 + buffedLvl() / 3f;
			//the target and whoever stands directly behind it are run through on the same thrust
			Char behind = null;
			Ballistica line = new Ballistica( h.pos, enemy.pos, Ballistica.STOP_SOLID );
			if (line.dist + 1 < line.path.size()) behind = Actor.findChar( line.path.get( line.dist + 1 ) );
			for (Char ch : new Char[]{ enemy, behind }){
				if (ch == null || ch == h || ch.alignment != Char.Alignment.ENEMY || !ch.isAlive()) continue;
				if (h.attack( ch, 1f, boost, Char.INFINITE_ACCURACY )){
					SpatialSound.play( Assets.Sounds.HIT_STAB, ch, 1f, 1.4f );
					Wound.hit( ch );
					if (ch.isAlive()){
						Buff.affect( ch, Bleeding.class ).set( bleed );
						Splash.at( ch.pos, 0xAA1111, 4 );
					} else {
						onAbilityKill( h, ch );
					}
				}
			}
		});
	}

	@Override
	public String abilityInfo() {
		int b = 3 + (levelKnown ? buffedLvl() : 0);
		return boostInfo(b, Math.round( 2 + (levelKnown ? buffedLvl() : 0) / 3f ));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, 3 + level);
	}
}

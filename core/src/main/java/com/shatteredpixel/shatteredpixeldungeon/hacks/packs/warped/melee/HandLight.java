/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * HandLight: from Warped Pixel Dungeon (GabriWar, GPLv3), via Re-ARranged Pixel Dungeon.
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

public class HandLight extends PackWeapon {

	{
		image = MeleeSheet.HAND_LIGHT;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1.1f;

		tier = 4;
		RCH = 2;    //extra reach
	}

	@Override
	public int max(int lvl) {
		return  5*(tier) +      //20 base, down from 25
				lvl*(tier);     //+4 per level, down from +5
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//deals its damage a second time against magically shielded targets
		if (defender.shielding() > 0){
			defender.damage(damage, this);
		}
		//blinds on hit, or deals 50% bonus damage to already blinded targets
		if (defender.buff(Blindness.class) != null) {
			defender.damage(Math.round(damage * 0.5f), this);
		} else {
			Buff.prolong(defender, Blindness.class, 3f);
		}
		return super.proc(attacker, defender, damage);
	}

	//a sear: the light is pressed into the target, which burns, and flares so bright everyone beside it is blinded
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike(hero, target, (h, enemy) -> {
			final int boost = augment.damageFactor( 4 + buffedLvl() );
			if (h.attack( enemy, 1f, boost, Char.INFINITE_ACCURACY )){
				if (enemy.sprite != null){
					new Flare( 8, 24 ).color( 0xFFFFFF, true ).show( enemy.sprite, 0.6f );
					enemy.sprite.emitter().burst( FlameParticle.FACTORY, 6 );
				}
				SpatialSound.play( Assets.Sounds.BURNING, enemy, 1f, 1.1f );
				if (enemy.isAlive()) Buff.affect( enemy, Burning.class ).reignite( enemy );
				else onAbilityKill( h, enemy );
				for (int n : PathFinder.NEIGHBOURS8){
					Char near = Actor.findChar( enemy.pos + n );
					if (near != null && near != h && near.alignment == Char.Alignment.ENEMY){
						Buff.prolong( near, Blindness.class, 3f );
						if (near.sprite != null) near.sprite.emitter().burst( Speck.factory( Speck.LIGHT ), 2 );
					}
				}
			}
		});
	}

	@Override
	public String abilityInfo() {
		return boostInfo(4 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, 4 + level);
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * FiveRen: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 5 spear-length mooncake: slow, reach 2, and sometimes corrodes. Duelist ability: the spear's spike.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class FiveRen extends MLWeapon {

	{
		image = MLSheet.FIVE_REN;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 0.9f;

		tier = 5;
		DLY = 1.5f; //0.67x speed
		RCH = 2;    //extra reach
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (Random.Int( 7 ) >= 5 && Random.Int( 10 ) == 1){
			Buff.affect( defender, Corrosion.class ).set( 5f, Dungeon.depth / 3 );
			if (Dungeon.level.heroFOV[defender.pos]){
				defender.sprite.centerEmitter().start( com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory( com.shatteredpixel.shatteredpixeldungeon.effects.Speck.HEART ), 0.2f, 5 );
				Sample.INSTANCE.play( Assets.Sounds.CHARMS );
			}
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	public int max(int lvl) {
		return  Math.round(6.67f*(tier+1)) +    //40 base
				lvl*Math.round(1.33f*(tier+1)); //+8 per level
	}

	//+(9+2*lvl) damage
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		Spear.spikeAbility( hero, target, 1, augment.damageFactor( 9 + Math.round( 2f*buffedLvl() ) ), this );
	}

	@Override
	public String abilityInfo() {
		return boostInfo( levelKnown ? 9 + Math.round( 2f*buffedLvl() ) : 9 );
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat( level, 9 + Math.round( 2f*level ) );
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * WitheWoodSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 5 hammer: a third of its blows dizzy, terrify and ignite. Duelist ability: the mace's heavy blow.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class WitheWoodSword extends MLWeapon {

	{
		image = MLSheet.WITHERED;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;
		tier = 5;
		DLY = 1.5f;
	}

	@Override
	protected int baseChargeUse( Hero hero, Char target ){
		if (target == null || (target instanceof Mob && ((Mob) target).surprisedBy( hero ))) {
			return 1;
		} else {
			return 2;
		}
	}

	@Override
	public int max(int lvl) {
		return  4*(tier+1) +    //24 base
				lvl*(tier+1);
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (Random.Int( 6 ) >= 4){
			Buff.prolong( defender, Vertigo.class, 12f + level() );
			Buff.prolong( defender, Terror.class, 12f + level() );
			Buff.affect( defender, Burning.class ).reignite( defender, 5f + level() );
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		Mace.heavyBlowAbility( hero, target, 1, augment.damageFactor( 6 + Math.round( 1.5f*buffedLvl() ) ), this );
	}

	@Override
	public String abilityInfo() {
		return boostInfo( levelKnown ? 6 + Math.round( 1.5f*buffedLvl() ) : 6 );
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat( level, 6 + Math.round( 1.5f*level ) );
	}
}

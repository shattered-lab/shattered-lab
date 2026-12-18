/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * Seekingspear: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 4 spear, reach 2: sneak attacks hit half again as hard. Duelist ability: the spear's spike.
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
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class Seekingspear extends MLWeapon {

	{
		image = MLSheet.SEEKING;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 0.9f;
		tier = 4;
		RCH = 2;
	}

	@Override
	public int min(int lvl) {
		return 4 + lvl * 2;
	}

	@Override
	public int max(int lvl) {
		return 16 + lvl * 4;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (attacker instanceof Hero && defender instanceof Mob && ((Mob) defender).surprisedBy( attacker )){
			damage = (int)(damage * 1.5f + 0.25f * buffedLvl());
			attacker.sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "crit" ) );
		}
		return super.proc( attacker, defender, damage );
	}

	//+(12+2.5*lvl) damage
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		Spear.spikeAbility( hero, target, 1, augment.damageFactor( 12 + Math.round( 2.5f*buffedLvl() ) ), this );
	}

	@Override
	public String abilityInfo() {
		return boostInfo( levelKnown ? 12 + Math.round( 2.5f*buffedLvl() ) : 12 );
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat( level, 12 + Math.round( 2.5f*level ) );
	}
}

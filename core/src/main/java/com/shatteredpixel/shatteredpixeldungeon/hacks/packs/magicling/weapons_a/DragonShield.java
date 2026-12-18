/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * DragonShiled: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 5 shield: a third of its blows set the enemy aflame; the Duelist ability is the round shield's guard.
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

public class DragonShield extends MLWeapon {

	{
		image = MLSheet.DRAGON_SHIELD;
		tier = 5;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (Random.Int( 6 ) >= 4){
			Buff.affect( defender, Burning.class ).reignite( defender, 8f );
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	public int max(int lvl) {
		return  Math.round(2.5f*(tier+4)) +     //23 base
				lvl*(tier-1);                   //+4 per level
	}

	@Override
	public int defenseFactor( Char owner ) {
		return 1+4*buffedLvl();
	}

	@Override
	public String statsInfo(){
		if (isIdentified()){
			return Messages.get(this, "stats_desc", 1+4*buffedLvl());
		} else {
			return Messages.get(this, "typical_stats_desc", 1);
		}
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		RoundShield.guardAbility( hero, 10, this );
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, "ability_desc" );
	}
}

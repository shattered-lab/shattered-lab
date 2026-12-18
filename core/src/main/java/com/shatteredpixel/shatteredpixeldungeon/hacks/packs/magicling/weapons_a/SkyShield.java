/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * SkyShield: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 3 shield; the Duelist ability is the round shield's guard (4 turns).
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

public class SkyShield extends MLWeapon {

	{
		image = MLSheet.SKY_SHIELD;
		tier = 3;
	}

	@Override
	public int max(int lvl) {
		return  Math.round(1.5f*(tier+1)) +     //6 base
				lvl*(tier-1);                   //+2 per level
	}

	@Override
	public int defenseFactor( Char owner ) {
		return 6+buffedLvl();
	}

	@Override
	public String statsInfo(){
		if (isIdentified()){
			return Messages.get(this, "stats_desc", 6+buffedLvl());
		} else {
			return Messages.get(this, "typical_stats_desc", 6);
		}
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		RoundShield.guardAbility( hero, 4, this );
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, "ability_desc" );
	}
}

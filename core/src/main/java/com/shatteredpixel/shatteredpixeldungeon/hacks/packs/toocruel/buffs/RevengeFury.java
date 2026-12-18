// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's RevengeFury (tcpd/actors/buffs/RevengeFury.kt): for 10 turns after seeing another enemy die, a monster
// deals double damage and takes 20% more (bosses don't); each death seen adds one more.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class RevengeFury extends FlavourBuff implements TcBuffs.AttackAmplification, TcBuffs.DamageAmplification {

	public static final float DURATION = 10f;

	@Override
	public float attackMultiplier(){
		return 2f;
	}

	@Override
	public float damageMultiplier(Object source){
		if (target.properties().contains(Char.Property.BOSS)) return 1f;
		return 1.2f;
	}

	@Override
	public int icon(){
		return BuffIndicator.RAGE;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", dispTurns());
	}
}

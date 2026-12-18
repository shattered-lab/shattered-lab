// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's ForcedPacifismBuff (tcpd/actors/buffs/ForcedPacifismBuff.kt): enemies outside boss floors and special
// levels take no damage. Bosses, their minions and minibosses never get it.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;

public class ForcedPacifismBuff extends Buff implements TcBuffs.DamageAmplification {

	//the fork attached the buff first and refused afterwards, so bosses, minions and minibosses kept it: the Ghost's
	//minibosses could not be hurt at all. Here they are refused before it attaches.
	@Override
	public boolean attachTo(Char target){
		if (target.properties().contains(Char.Property.BOSS)
				|| target.properties().contains(Char.Property.BOSS_MINION)
				|| target.properties().contains(Char.Property.MINIBOSS)){
			return false;
		}
		return super.attachTo(target);
	}

	@Override
	public boolean act(){
		if (TooCruel.isSpecial()){
			detach();
		}
		//and when the monster is gone (the fork's buff kept acting after its death)
		if (target.alignment != Char.Alignment.ENEMY || !target.isAlive()){
			detach();
		}
		spend(TICK);
		return true;
	}

	@Override
	public float damageMultiplier(Object source){
		return 0f;
	}
}

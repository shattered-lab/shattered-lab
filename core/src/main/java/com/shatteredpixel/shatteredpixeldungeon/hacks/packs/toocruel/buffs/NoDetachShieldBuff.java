// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's NoDetachShieldBuff (tcpd/actors/buffs/NoDetachShieldBuff.kt): a shield that stays on at 0 and goes
// through shielding() and decShield(), so Golden Colossus can keep its shield in gold.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;

public class NoDetachShieldBuff extends ShieldBuff {

	{
		detachesAtZero = false;
	}

	@Override
	public int absorbDamage(int dmg){
		if (shielding() <= 0) return dmg;

		if (shielding() >= dmg){
			decShield(dmg);
			dmg = 0;
		} else {
			dmg -= shielding();
			decShield(shielding());
		}
		return dmg;
	}
}

/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Savior's ally: an enemy the gamma ray gun won over for good. It has no icon (as in the fork); hearts
 * float over it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class SaviorAllyBuff extends AllyBuff {

	{
		type = buffType.NEUTRAL;
	}

	@Override
	public void fx( boolean on ) {
		if (on) target.sprite.add(CharSprite.State.HEARTS);
		else    target.sprite.remove(CharSprite.State.HEARTS);
	}
}

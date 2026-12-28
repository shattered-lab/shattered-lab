/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Vicious: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from Unleashed PD.
 * Heavy bonus damage, but the spikes sometimes cut the wielder.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class Vicious extends Weapon.Enchantment {

	private static ItemSprite.Glowing BLOODY = new ItemSprite.Glowing( 0x991111 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, weapon.buffedLvl() );

		defender.damage( Math.round( Random.NormalIntRange( weapon.min(), weapon.max() ) * 0.5f ), this );

		//self-injury chance drops as the weapon is mastered
		float backfireChance = 1f / ((level / 2f) + 5f);
		if (attacker.isAlive() && Random.Float() < backfireChance) {
			attacker.damage( Random.NormalIntRange( 0, Math.max( 1, damage / 2 ) ), this );
			if (attacker.isAlive()) {
				Buff.affect( attacker, Bleeding.class ).set( Random.NormalIntRange( 2, 5 ) );
				Buff.prolong( attacker, Cripple.class, Cripple.DURATION );
			}
			if (Party.isHero(attacker)) {
				GLog.w( Messages.get( this, "backfire" ) );
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return BLOODY;
	}
}

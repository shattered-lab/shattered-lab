/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Ancient: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from Unleashed PD.
 * Self-upgrades on kills; Warped caps it at 3 upgrades.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Ancient extends Weapon.Enchantment {

	private static final int KILLS_NEEDED = 10;
	private static final int SELF_UPGRADE_CAP = 3;

	private static ItemSprite.Glowing LTGRAY = new ItemSprite.Glowing( 0x888888 );

	private int numKills = 0;
	private int selfUpgrades = 0;

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, weapon.buffedLvl() );

		if (Random.Float() < ((level + 1f) / (level + 3f)) * procChanceMultiplier( attacker )) {
			defender.damage( Random.NormalIntRange( 1, level + 2 ), this );
		}

		//a shot is gone once it lands: the gun that fired it is what grows
		Weapon source = weapon instanceof Gun.Bullet ? ((Gun.Bullet) weapon).gun() : weapon;
		if (damage >= defender.HP && selfUpgrades < SELF_UPGRADE_CAP && UpgradeLimit.allows( source )) { //the bonus is already dealt
			numKills++;
			if (numKills >= KILLS_NEEDED) {
				numKills = 0;
				//later attunements get progressively harder to earn
				if (selfUpgrades == 0 || Random.Int( selfUpgrades + 1 ) == 0) {
					selfUpgrades++;
					source.upgrade();
					GLog.p( Messages.get( this, "attune", source.name() ) );
				}
			}
		}
		return damage;
	}

	private static final String NUM_KILLS = "num_kills";
	private static final String SELF_UPGRADE = "self_upgrades";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( NUM_KILLS, numKills );
		bundle.put( SELF_UPGRADE, selfUpgrades );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		numKills = bundle.getInt( NUM_KILLS );
		selfUpgrades = bundle.getInt( SELF_UPGRADE );
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return LTGRAY;
	}
}

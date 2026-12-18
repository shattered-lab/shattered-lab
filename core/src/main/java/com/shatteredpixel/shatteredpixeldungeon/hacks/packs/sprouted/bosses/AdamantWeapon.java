/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/AdamantWeapon.java): a piece of adamantite, the Skeleton King's drop. In the fork the second blacksmith used
 * adamantite to let items be upgraded past +15; the optional Upgrade Limit rule now enables that action.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;

public class AdamantWeapon extends Adamantite {

	{
		image = BossSheet.ADAMANT_WEAPON;
	}

	@Override
	protected Class<? extends Item> targetType() {
		return MeleeWeapon.class;
	}
}

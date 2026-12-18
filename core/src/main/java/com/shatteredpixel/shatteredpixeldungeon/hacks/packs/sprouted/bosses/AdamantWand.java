/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/AdamantWand.java): a piece of adamantite, the Wandmaker's reward in the fork, not ported: only on the Library shelf. In the fork the second blacksmith used
 * adamantite to let items be upgraded past +15; the optional Upgrade Limit rule now enables that action.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;

public class AdamantWand extends Adamantite {

	{
		image = BossSheet.ADAMANT_WAND;
	}

	@Override
	protected Class<? extends Item> targetType() {
		return Wand.class;
	}
}

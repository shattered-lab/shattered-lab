/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the holy hand grenades of the Battle level's chest (200, F BattleLevel.createItems). They belong to the
 * Battle level: leaving it with the ancient prison key takes them back (the fork took every holy hand grenade
 * the hero had; these are kept apart so that grenades found elsewhere stay). Otherwise Warped's grenade.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana.HolyHandGrenade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class BattleGrenade extends HolyHandGrenade {

	@Override
	public String desc() {
		return super.desc() + "\n\n" + Messages.get( BattleGrenade.class, "bound" );
	}
}

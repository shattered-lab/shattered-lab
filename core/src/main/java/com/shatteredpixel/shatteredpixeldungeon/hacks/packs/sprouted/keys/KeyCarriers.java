/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * rule "Key carriers". As in the fork, a gnoll archer waits on floor 4, a mossy skeleton on floor 9 and a gold
 * thief on floor 19; the first of each killed drops its ancient key, and the first piranha killed once the
 * hero has been past floor 10 drops the caves key. Each key comes once per run (KeyHooks).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;

public class KeyCarriers extends ModRule {

	public static final String ID = "sprouted_key_carriers";

	@Override
	public String id() {
		return ID;
	}
}

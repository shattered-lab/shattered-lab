/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/AncientCoin.java): The Thief King's trophy, opening a portal to boss arenas room 18 (LairTrophy).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

public class AncientCoin extends LairTrophy {

	public static final String DROP = "coin";

	{
		image = BossSheet.ANCIENT_COIN;
	}

	@Override
	public int room() {
		return 18;
	}

	@Override
	public String dropName() {
		return DROP;
	}
}

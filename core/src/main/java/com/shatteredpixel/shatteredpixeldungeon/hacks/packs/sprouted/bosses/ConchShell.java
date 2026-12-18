/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/ConchShell.java): The Crab King's trophy, opening a portal to boss arenas room 17 (LairTrophy).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

public class ConchShell extends LairTrophy {

	public static final String DROP = "conch";

	{
		image = BossSheet.CONCH_SHELL;
	}

	@Override
	public int room() {
		return 17;
	}

	@Override
	public String dropName() {
		return DROP;
	}
}

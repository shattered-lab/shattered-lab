/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/Bone.java): The Skeleton King's trophy, opening a portal to boss arenas room 16 (LairTrophy).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

public class Bone extends LairTrophy {

	public static final String DROP = "bone";

	{
		image = BossSheet.BONE;
	}

	@Override
	public int room() {
		return 16;
	}

	@Override
	public String dropName() {
		return DROP;
	}
}

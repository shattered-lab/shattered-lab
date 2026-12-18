/*
 * Shattered Lab, content pack "Summoning: staffs", from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3).
 * A creature summoned by a staff: a Minion that follows the hero, or a StationaryMinion that stays put.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

public interface Summon {

	//the stats the staff gave it; its attunement counts against the hero's while it is on the hero's floor
	MinionStats stats();
}

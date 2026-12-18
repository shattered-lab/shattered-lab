/*
 * Shattered Lab, content pack "Experienced: arena".
 * ArenaBranch: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * The arena as a branch: branch 4, depth 28 as in the fork (gold and shop prices grow with the depth).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.arena;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import java.util.ArrayList;
import java.util.Arrays;

public class ArenaBranch extends Branch {

	public static final int ID = 4;
	public static final int DEPTH = 28;

	@Override
	public int id() {
		return ID;
	}

	@Override
	public int entryDepth() {
		return DEPTH;
	}

	@Override
	public Level newLevel(int depth) {
		return depth == DEPTH ? new ArenaLevel() : null;
	}

	@Override
	public int signColor() {
		return 0xB9D661;
	}

	//city loading art, as the arena uses city texts and visuals
	@Override
	public int lookRegion(int depth) {
		return 4;
	}

	//every unique and dangerous enemy (the fork's depth 28 rotation, less its own thief)
	@Override
	public ArrayList<Class<? extends Mob>> mobRotation(int depth) {
		ArrayList<Class<? extends Mob>> enemies = new ArrayList<>();
		for (int i = 0; i < 50; i++){
			enemies.addAll(Arrays.asList(Crab.class, Guard.class, DM100.class, Shaman.random(), Spinner.class,
					Elemental.random(), Warlock.class, Golem.class, RipperDemon.class, Scorpio.class));
		}
		return enemies;
	}

	//past depth 26: the game's own teleports would land in the main dungeon; leave by the portal, the
	//ticket, the library card or the floor lift
	@Override
	public boolean noTeleport() {
		return true;
	}

	@Override
	public void onEnemyDeath(Mob mob, Object cause) {
		if (Dungeon.level instanceof ArenaLevel) ((ArenaLevel) Dungeon.level).onEnemyDeath(mob);
	}
}

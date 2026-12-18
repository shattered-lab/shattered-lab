/*
 * Shattered Lab, shared code of the Sprouted packs.
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c.
 *
 * The fork's portal items (the keys, the books, the trophies) each stored the depth and cell they were used
 * at and switched InterlevelScene into one of 13 PORT* modes, rebuilding the side level on every visit.
 * Here go() remembers the origin (depth, branch, cell) in a SproutedReturn buff and travels with the game's
 * RETURN mode, which carries the hero's allies (the pet) like stairs do; back() returns to the origin, or
 * to the boss arenas door in the Library when there is none (the level was entered from that door).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;

public class SproutedPortal {

	//to floor depth of branch; rebuild: a new level on every visit, as in the fork
	public static void go(Hero hero, int branch, int depth, boolean rebuild){
		if (hero == null || !hero.isAlive()) return;
		Buff.affect(hero, SproutedReturn.class).set(Dungeon.depth, Dungeon.branch, hero.pos);
		if (rebuild) Dungeon.generatedLevels.remove(Integer.valueOf(depth + 1000 * branch));
		travel(depth, branch, -1);
	}

	//back to where go() was used
	public static void back(Hero hero){
		if (hero == null || !hero.isAlive()) return;
		SproutedReturn r = hero.buff(SproutedReturn.class);
		if (r == null){
			Branches.toLibrary(Branches.byId(BossArenas.ID));
			return;
		}
		int depth = r.depth, branch = r.branch, pos = r.pos;
		r.detach();
		travel(depth, branch, pos);
	}

	//whether the hero came here through a portal item
	public static boolean away(Hero hero){
		return hero != null && hero.buff(SproutedReturn.class) != null;
	}

	private static void travel(int depth, int branch, int pos){
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = branch;
		InterlevelScene.returnPos = pos;
		Game.switchScene(InterlevelScene.class);
	}
}

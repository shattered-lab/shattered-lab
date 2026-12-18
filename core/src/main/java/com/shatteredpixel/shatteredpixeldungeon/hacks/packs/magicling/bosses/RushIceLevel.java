// From Warped Pixel Dungeon by GabriWar (GPLv3), adapted for Magic Ling Boss Rush.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen.FrozenBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;

//Boss Rush adapter for FrozenBossLevel (Demon Lord): descends to depth+1 on branch 0.
public class RushIceLevel extends FrozenBossLevel {

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		for (LevelTransition t : transitions) {
			if (t.type == LevelTransition.Type.REGULAR_EXIT) {
				t.destDepth = Dungeon.depth + 1;
				t.destBranch = 0;
				t.destType = LevelTransition.Type.REGULAR_ENTRANCE;
			}
		}
		return true;
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (transition.type == LevelTransition.Type.REGULAR_EXIT) {
			if (map[exitCell()] == Terrain.LOCKED_EXIT) return false;
			return RushArenas.descend(this, transition);
		}
		return RushArenas.activate(this, transition);
	}
}

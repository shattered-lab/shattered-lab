// From Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), adapted for Magic Ling Boss Rush.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.LabsBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;

//Boss Rush adapter for LabsBossLevel (Rebel): descends to depth+1 on branch 0 once Rebel is defeated.
public class RushLabLevel extends LabsBossLevel {

	@Override
	public void seal() {
		super.seal();
		BossRush.markBosses(this);
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (transition.type == LevelTransition.Type.REGULAR_EXIT) {
			return isCompleted && RushArenas.descend(this, transition);
		}
		return RushArenas.activate(this, transition);
	}
}

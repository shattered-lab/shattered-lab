// From Experienced Pixel Dungeon Redone (TrashboxBobylev, GPLv3), adapted for Magic Ling Boss Rush.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic.BlackMimicLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;

//Boss Rush adapter for BlackMimicLevel (Darkened Mimic): descends to depth+1 on branch 0.
public class RushMimicLevel extends BlackMimicLevel {

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		transitions.clear();
		int entranceCell = 16 + 25 * width();
		transitions.add(new LevelTransition(this, entranceCell, LevelTransition.Type.REGULAR_ENTRANCE));

		int exitCell = 16 + 2 * width();
		LevelTransition exit = new LevelTransition(this, exitCell, LevelTransition.Type.REGULAR_EXIT);
		exit.set(14, 0, 18, 2);
		transitions.add(exit);
		return true;
	}

	@Override
	public void seal() {
		super.seal();
		BossRush.markBosses(this);
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (locked) return false;
		if (transition.type == LevelTransition.Type.REGULAR_EXIT && solid[14 + 13 * width()]) {
			return false;
		}
		if (hero != null) {
			for (Tengu.BombAbility b : hero.buffs(Tengu.BombAbility.class)) {
				b.detach();
			}
		}
		return RushArenas.activate(this, transition);
	}
}

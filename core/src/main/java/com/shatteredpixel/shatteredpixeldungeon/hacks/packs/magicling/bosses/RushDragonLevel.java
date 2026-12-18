// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.LaveCavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;

//Boss Rush adapter for LaveCavesBossLevel (FireDragon): uses fork's Rush_codedMap crystal door
//and standard branch-0 REGULAR_ENTRANCE (845) / REGULAR_EXIT (334).
public class RushDragonLevel extends LaveCavesBossLevel {

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		//Fork Rush_codedMap replaces secret door at 854 with a crystal door (opened by FireDragon's CrystalKey)
		map[854] = Terrain.CRYSTAL_DOOR;
		transitions.clear();
		transitions.add(new LevelTransition(this, 845, LevelTransition.Type.REGULAR_ENTRANCE));
		transitions.add(new LevelTransition(this, 334, LevelTransition.Type.REGULAR_EXIT));
		return true;
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (locked) return false;
		if (transition.type == LevelTransition.Type.REGULAR_EXIT) {
			if (!slain) return false;
			return RushArenas.descend(this, transition);
		}
		return RushArenas.activate(this, transition);
	}
}

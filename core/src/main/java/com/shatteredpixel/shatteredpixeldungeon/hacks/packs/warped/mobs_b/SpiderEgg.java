/*
 * Shattered Lab, content pack "Warped: monsters II".
 * SpiderEgg: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (the spider family came to it from Remixed Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

//an egg that hatches a spider servant while the hero is looking at it
public class SpiderEgg extends Mob {

	private static final int HATCH_DELAY = 20;

	{
		spriteClass = BSprites.SpiderEgg.class;

		HP = HT = 2;
		defenseSkill = 0;

		baseSpeed = 0f;

		EXP = 0;
		maxLvl = -2;

		state = PASSIVE;
		properties.add( Property.IMMOVABLE );
	}

	public SpiderEgg() {
		spend( HATCH_DELAY );
	}

	@Override
	protected boolean act() {
		if (!Dungeon.level.heroFOV[pos]) {
			spend( HATCH_DELAY );
			return true;
		}

		if (SpiderServant.population() < SpiderServant.POPULATION_CAP) {
			int cell = hatchCell();
			if (cell != -1) {
				SpiderServant spider = new SpiderServant();
				spider.pos = cell;
				spider.state = spider.HUNTING;
				GameScene.add( spider );
				destroy();
				if (sprite != null) sprite.die();
				return true;
			}
		}

		spend( HATCH_DELAY );
		return true;
	}

	private int hatchCell() {
		if (Dungeon.level.passable[pos] && Actor.findChar( pos ) == null) return pos;
		for (int i : PathFinder.NEIGHBOURS8) {
			int c = pos + i;
			if (c >= 0 && c < Dungeon.level.length()
					&& Dungeon.level.passable[c] && Actor.findChar( c ) == null) {
				return c;
			}
		}
		return -1;
	}

	@Override
	public boolean reset() {
		return true;
	}
}

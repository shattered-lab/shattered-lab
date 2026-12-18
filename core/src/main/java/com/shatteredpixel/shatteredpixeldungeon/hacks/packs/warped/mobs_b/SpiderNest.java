/*
 * Shattered Lab, content pack "Warped: monsters II".
 * SpiderNest: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (the spider family came to it from Remixed Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

//a nest that keeps laying spider servants while the hero is looking at it
public class SpiderNest extends Mob {

	private static final int SPAWN_DELAY = 20;

	{
		spriteClass = BSprites.SpiderEgg.class;

		HP = HT = 10;
		defenseSkill = 2;

		baseSpeed = 0f;

		EXP = 0;
		maxLvl = 9;

		loot = PotionOfHealing.class;
		lootChance = 0.2f;

		state = PASSIVE;
		properties.add( Property.IMMOVABLE );
	}

	public SpiderNest() {
		spend( SPAWN_DELAY );
	}

	@Override
	protected boolean act() {
		if (Dungeon.level.heroFOV[pos] && SpiderServant.population() < SpiderServant.POPULATION_CAP) {
			int cell = spawnCell();
			if (cell != -1) {
				SpiderServant spider = new SpiderServant();
				spider.pos = cell;
				spider.state = spider.HUNTING;
				GameScene.add( spider );
			}
		}
		spend( SPAWN_DELAY );
		return true;
	}

	private int spawnCell() {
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

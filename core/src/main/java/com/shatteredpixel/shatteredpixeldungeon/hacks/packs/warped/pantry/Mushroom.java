/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Mushroom: base of the strange mushrooms (from Warped Pixel Dungeon by GabriWar, GPLv3, who took them
 * from Sprouted Pixel Dungeon by dachhack). Eating one shakes up every enemy on the level, so it is
 * refused on a boss floor.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public abstract class Mushroom extends Food {

	{
		bones = false;
	}

	@Override
	public void execute(Hero hero, String action) {
		if (action.equals(AC_EAT) && Dungeon.bossLevel()) {
			GLog.w(Messages.get(Mushroom.class, "preventing"));
			return;
		}
		super.execute(hero, action);
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}

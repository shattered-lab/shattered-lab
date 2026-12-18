/*
 * Shattered Lab, content pack "Antiworld: heretic".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * What remains of a fallen heretic in a later run's bones: using it costs any hero 25 satiety and gives him 3
 * experience.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;

public class BloodyPage extends RemainsItem {

	{
		image = HereticSheet.BLOODY_PAGE;
	}

	@Override
	protected void doEffect(Hero hero){
		Hunger hunger = hero.buff(Hunger.class);
		if (hunger != null) hunger.affectHunger(-25f);
		hero.earnExp(3, getClass());
	}
}

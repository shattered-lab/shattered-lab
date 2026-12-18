/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfBrain: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: conjures a random scroll. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfBrain extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_BRAIN;
	}

	@Override
	public void apply(Hero hero) {
		Dungeon.level.drop(Generator.random(Generator.Category.SCROLL), hero.pos).sprite.drop(hero.pos);
		GLog.p(Messages.get(this, "effect"));
	}

	@Override
	public int value() {
		return 30 * quantity;
	}

	@Override
	public int energyVal() {
		return 6 * quantity;
	}
}

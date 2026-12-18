/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Fish: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a fresh fish that also heals a little. The fork's four seasonal fish are one fish here, as the seasons are not ported.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class Fish extends Food {

	{
		image = PantrySheet.FISH;
		energy = Hunger.STARVING;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		//a fresh meal heals for 5% of max hp, at least 3
		int toHeal = Math.min(Math.max(3, hero.HT / 20), hero.HT - hero.HP);
		if (toHeal > 0) {
			hero.HP += toHeal;
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(toHeal), FloatingText.HEALING);
		}
	}

	@Override
	public int value() {
		return 12 * quantity;
	}
}

/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfMight: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: permanently raises strength by one and max health by five. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfMight extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_MIGHT;
	}

	@Override
	public void apply(Hero hero) {
		hero.STR++;
		hero.HT += 5;
		hero.HP += 5;
		hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, "1", FloatingText.STRENGTH);
		GLog.p(Messages.get(this, "msg", hero.STR()));
		Badges.validateStrengthAttained();
	}

	@Override
	public int value() {
		return 200 * quantity;
	}

	@Override
	public int energyVal() {
		return 40 * quantity;
	}
}

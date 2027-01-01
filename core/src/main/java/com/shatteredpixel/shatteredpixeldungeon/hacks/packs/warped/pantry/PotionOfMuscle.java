/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfMuscle: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon), in its January
 * 2027 form: a point of strength for three days, not for good. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfMuscle extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_MUSCLE;
	}

	@Override
	public void apply(Hero hero) {
		Buff.prolong(hero, MuscleTonic.class, MuscleTonic.DURATION);
		hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, "1", FloatingText.STRENGTH);
		GLog.p(Messages.get(this, "msg", hero.STR()));
		Badges.validateStrengthAttained();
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

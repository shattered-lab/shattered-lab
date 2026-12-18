/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * GoldenNut: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a gilded dungeon nut that permanently grants strength and health.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class GoldenNut extends Nut {

	{
		image = PantrySheet.GOLDEN_NUT;
		energy = Hunger.STARVING;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		boolean highest = Random.Int(2) == 1;
		int str = highest ? 5 : 2;
		int ht = highest ? 50 : 20;
		hero.HT += ht;
		hero.HP += ht;
		hero.STR += str;
		hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "status", str, ht));
		GLog.p(Messages.get(this, highest ? "highest_blessing" : "blessing"));
		Badges.validateStrengthAttained();
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}

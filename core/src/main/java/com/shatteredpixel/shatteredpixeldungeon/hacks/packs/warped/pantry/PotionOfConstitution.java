/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfConstitution: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a life-giving nectar that permanently raises max health and cures ailments. A food in the fork too, despite the name.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class PotionOfConstitution extends Food {

	{
		image = PantrySheet.CONSTITUTION;
		bones = true;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		hero.HT += Random.Int(5, 20);
		hero.HP += (hero.HT - hero.HP) / 2;
		Buff.detach(hero, Poison.class);
		Buff.detach(hero, Cripple.class);
		Buff.detach(hero, Weakness.class);
		Buff.detach(hero, Bleeding.class);
		hero.sprite.emitter().start(Speck.factory(Speck.HEALING), 0.4f, 4);
	}

	@Override
	public int value() {
		return 900 * quantity;
	}
}

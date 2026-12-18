/*
 * Shattered Lab, content pack "Magic Ling: items".
 * Cake: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Random;

public class Cake extends Food {

	{
		image = MLItemSheet.CAKE;
		energy = Hunger.HUNGRY - 50f;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.CAKE;
	}

	//how many times a hero has gained strength from cake (the fork kept it on Hero; here a hidden buff holds it)
	public static class CakeCount extends Buff {

		public int used;

		@Override
		public int icon() {
			return BuffIndicator.NONE;
		}

		private static final String USED = "used";

		@Override
		public void storeInBundle(com.watabou.utils.Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(USED, used);
		}

		@Override
		public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
			super.restoreFromBundle(bundle);
			used = bundle.getInt(USED);
		}
	}

	@Override
	protected void satisfy(Hero hero) {
		Buff.prolong(hero, Haste.class, 10f);
		CakeCount count = Buff.affect(hero, CakeCount.class);
		if (count.used < 2 && Random.Float() < 0.09f){
			hero.STR++;
			count.used++;
			hero.sprite.showStatus(CharSprite.POSITIVE, "+1");
			GLog.p(Messages.get(this, "eat_good"));
		} else if (count.used >= 2 && Random.Float() < 0.09f){
			Buff.affect(hero, Barrier.class).setShield(hero.HT / 4);
			GLog.p(Messages.get(this, "eat_good2"));
		} else {
			Buff.affect(hero, Healing.class).setHeal((int) (0.4f * hero.HT / 5), 0.25f, 0);
			RiceDumplings.cure(hero, false);
		}
		super.satisfy(hero);
	}

	@Override
	public int value() {
		return 50 * quantity;
	}
}

// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class StormRation extends Food {
	{
		image = MagicLingBosses.SHEET.base + 3;
	}
	public static class Insulated extends FlavourBuff {
		{
			type = buffType.POSITIVE;
		}
	}
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		Buff.prolong(hero, Insulated.class, 20f);
	}
	protected float eatingTime() { return Math.max(0, super.eatingTime() - 1); }
}

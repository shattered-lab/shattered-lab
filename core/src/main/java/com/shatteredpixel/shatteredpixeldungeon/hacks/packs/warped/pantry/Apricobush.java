/* Warped Pixel Dungeon by GabriWar (GPLv3), from Overgrown Pixel Dungeon by Anon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;

public class Apricobush extends Plant {
	{
		image = 128;
		seedClass = Seed.class;
	}

	@Override
	public void activate(Char ch){
		if (ch == null){
			Dungeon.level.drop(new Aprico(), pos).sprite.drop(pos);
			return;
		}
		boolean warden = ch instanceof Hero && ((Hero)ch).subClass == HeroSubClass.WARDEN;
		Buff.affect(ch, Healing.class).setHeal(ch.HT / (warden ? 2 : 4), 0.25f, 0);
		if (warden && ch.buff(Hunger.class) != null) ch.buff(Hunger.class).satisfy(200f);
	}

	public static class Seed extends Plant.Seed {
		{
			image = PantrySheet.SEED_APRICOBUSH;
			plantClass = Apricobush.class;
		}

		@Override
		public int value(){ return 30 * quantity; }
	}
}

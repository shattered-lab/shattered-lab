/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * 33 astronomers snack: a ration cooked with a seed and a runestone (3 energy). Three different random
 * positive effects for 10 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class AstronomersSnack extends Food {

	public static final int BUFF_TURNS = 10;
	public static final int ENERGY = 3;

	{
		image = AntiSheet.ASTRONOMERS_SNACK;
	}

	protected int buffCount(){
		return 3;
	}

	@Override protected float eatingTime() { return com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage.MageHooks.snackTime(super.eatingTime()); } //SHD

	@Override
	protected void satisfy( Hero hero ){
		super.satisfy( hero );
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage.MageHooks.cleanseSnack(hero); //SHD
		randomBuffs( hero, buffCount(), BUFF_TURNS + eatingTime() );
	}

	//distinct buffs out of eight safe positive ones (also the super food's)
	static void randomBuffs( Hero hero, int count, float duration ){
		int[] choices = {0, 1, 2, 3, 4, 5, 6, 7};
		Random.shuffle( choices );
		for (int i = 0; i < count; i++){
			switch (choices[i]){
				case 0: Buff.prolong( hero, Bless.class, duration ); break;
				case 1: Buff.prolong( hero, Haste.class, duration ); break;
				case 2: Buff.prolong( hero, Invisibility.class, duration ); break;
				case 3: Buff.prolong( hero, Levitation.class, duration ); break;
				case 4: Buff.prolong( hero, MindVision.class, duration ); break;
				case 5: Buff.prolong( hero, Recharging.class, duration ); break;
				case 6: Buff.prolong( hero, Stamina.class, duration ); break;
				case 7: Buff.prolong( hero, BlobImmunity.class, duration ); break;
			}
		}
	}

	//a seed, a runestone and a ration
	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {

		@Override
		public boolean testIngredients( ArrayList<Item> items ){
			if (items.size() != 3) return false;
			int seeds = 0, stones = 0, rations = 0;
			for (Item item : items){
				if (item.quantity() < 1) return false;
				if (item instanceof Plant.Seed) seeds++;
				else if (item instanceof Runestone) stones++;
				else if (item.getClass() == Food.class) rations++;
			}
			return seeds == 1 && stones == 1 && rations == 1;
		}

		@Override
		public int cost( ArrayList<Item> items ){
			return ENERGY;
		}

		@Override
		public Item brew( ArrayList<Item> items ){
			if (!testIngredients( items )) return null;
			for (Item item : items) item.quantity( item.quantity() - 1 );
			return sampleOutput( items );
		}

		@Override
		public Item sampleOutput( ArrayList<Item> items ){
			return new AstronomersSnack();
		}
	}
}

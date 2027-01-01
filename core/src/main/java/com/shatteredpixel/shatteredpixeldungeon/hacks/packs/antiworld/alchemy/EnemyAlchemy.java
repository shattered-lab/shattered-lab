/*
 * Shattered Lab, content pack "Antiworld: enemy alchemy".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * EnemyAlchemy: the rule (every killed enemy leaves a material of its family, one in ten a rare one as well), what
 * drunk extracts give their drinker, and the alchemy recipes.
 * Three common materials make an extract; an extract with a rare material makes a quintessence; a common material
 * with a fitting identified potion (and a rare one) makes a flask to throw. Each costs 4 energy.
 * Each extract gives +1 damage against its family and 1 less from its hits; a quintessence counts as two and makes
 * attacks 2% faster (20% at most).
 * Changes from the fork: there the drops belong to its Hard difficulty, here they are a rule of their own. What the
 * extracts gave was one count for the run; here it is a buff of the hero who drank them.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShroudingFog;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfSnapFreeze;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStormClouds;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class EnemyAlchemy {

	private EnemyAlchemy(){}

	public static final String RULE = "antiworld_enemy_alchemy";
	private static final int COST = 4;

	public static class Materials extends ModRule {
		@Override
		public String id(){
			return RULE;
		}
	}

	//what the extracts a hero has drunk give him
	public static class Mastery extends Buff {

		{
			revivePersists = true;
		}

		private final int[] extracts = new int[EnemyFamily.values().length];
		private int quintessences;

		public int of(EnemyFamily family){
			return extracts[family.ordinal()];
		}

		public int quintessences(){
			return quintessences;
		}

		@Override
		public boolean act(){
			diactivate();
			return true;
		}

		@Override
		public void storeInBundle(Bundle b){
			super.storeInBundle(b);
			for (EnemyFamily f : EnemyFamily.values()) b.put(f.name(), of(f));
			b.put("quintessences", quintessences);
		}

		@Override
		public void restoreFromBundle(Bundle b){
			super.restoreFromBundle(b);
			for (EnemyFamily f : EnemyFamily.values()) extracts[f.ordinal()] = b.getInt(f.name());
			quintessences = b.getInt("quintessences");
		}
	}

	static void drink(Hero hero, EnemyFamily family, boolean quintessence){
		Mastery m = Buff.affect(hero, Mastery.class);
		m.extracts[family.ordinal()] += quintessence ? 2 : 1;
		if (quintessence) m.quintessences++;
	}

	private static int count(Char hero, Char mob){
		if (!(hero instanceof Hero) || !(mob instanceof Mob)) return 0;
		Mastery m = hero.buff(Mastery.class);
		return m == null ? 0 : m.of(EnemyFamily.of((Mob) mob));
	}

	//Char.attack: flat damage of a hero's hit
	public static int damage(Char attacker, Char target){
		return count(attacker, target);
	}

	//Hero.defenseProc: what is left of an enemy's hit
	public static int taken(Hero hero, Char enemy, int damage){
		int less = count(hero, enemy);
		return less == 0 ? damage : Math.max(0, damage - less);
	}

	//Hero.attackDelay
	public static float attackSpeed(Hero hero){
		Mastery m = hero.buff(Mastery.class);
		return m == null ? 1f : 1f + Math.min(0.20f, m.quintessences * 0.02f);
	}

	//Branches.onEnemyDeath (Mob.die, enemies only)
	public static void dropFor(Mob mob){
		if (!ModRules.on(RULE) || Dungeon.level == null || mob.pos < 0 || mob.pos >= Dungeon.level.length()) return;
		EnemyFamily family = EnemyFamily.of(mob);
		drop(new EnemyResource(family, false), mob.pos);
		if (family.rareKey != null && Random.Float() < 0.10f) drop(new EnemyResource(family, true), mob.pos);
	}

	private static void drop(Item item, int cell){
		Heap heap = Dungeon.level.drop(item, cell);
		if (heap.sprite != null) heap.sprite.drop();
	}

	// ===== recipes =====

	static List<Recipe> recipes(){
		return Arrays.asList(new ExtractRecipe(), new QuintessenceRecipe(), new CounterRecipe());
	}

	static boolean fits(EnemyFamily family, Item potion){
		switch (family){
			case RODENT:    return potion instanceof PotionOfParalyticGas || potion instanceof PotionOfToxicGas;
			case GNOLL:     return potion instanceof PotionOfShroudingFog || potion instanceof PotionOfInvisibility;
			case SKELETON:  return potion instanceof PotionOfLiquidFlame;
			case SPIDER:    return potion instanceof PotionOfFrost;
			case DEMON:     return potion instanceof PotionOfPurity;
			case UNDEAD:    return potion instanceof PotionOfLiquidFlame || potion instanceof PotionOfFrost;
			case CONSTRUCT: return potion instanceof PotionOfCorrosiveGas || potion instanceof PotionOfStormClouds;
			case ELEMENTAL: return potion instanceof PotionOfFrost || potion instanceof PotionOfSnapFreeze;
			default:        return false;
		}
	}

	private static EnemyResource resource(ArrayList<Item> ingredients, boolean rare){
		for (Item item : ingredients) if (item instanceof EnemyResource && ((EnemyResource) item).rare() == rare) return (EnemyResource) item;
		return null;
	}

	private static void use(Item item){
		item.quantity(item.quantity() - 1);
	}

	//three common materials of one family, in any slots
	public static class ExtractRecipe extends Recipe {

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients){
			EnemyFamily family = null;
			int n = 0;
			for (Item item : ingredients){
				if (!(item instanceof EnemyResource) || ((EnemyResource) item).rare()) return false;
				EnemyFamily f = ((EnemyResource) item).family();
				if (family != null && family != f) return false;
				family = f;
				n += item.quantity();
			}
			return n >= 3;
		}

		@Override
		public int cost(ArrayList<Item> ingredients){
			return COST;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients){
			if (!testIngredients(ingredients)) return null;
			Item out = sampleOutput(ingredients);
			int needed = 3;
			for (Item item : ingredients){
				int used = Math.min(needed, item.quantity());
				item.quantity(item.quantity() - used);
				needed -= used;
			}
			return out;
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients){
			EnemyResource r = resource(ingredients, false);
			return r == null ? null : new EnemyExtract(r.family(), false);
		}
	}

	//an extract and a rare material of its family
	public static class QuintessenceRecipe extends Recipe {

		private static EnemyExtract extract(ArrayList<Item> ingredients){
			for (Item item : ingredients) if (item instanceof EnemyExtract && !((EnemyExtract) item).quintessence()) return (EnemyExtract) item;
			return null;
		}

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients){
			EnemyExtract extract = extract(ingredients);
			EnemyResource rare = resource(ingredients, true);
			return ingredients.size() == 2 && extract != null && rare != null && extract.family() == rare.family();
		}

		@Override
		public int cost(ArrayList<Item> ingredients){
			return COST;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients){
			if (!testIngredients(ingredients)) return null;
			Item out = sampleOutput(ingredients);
			for (Item item : ingredients) use(item);
			return out;
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients){
			EnemyExtract extract = extract(ingredients);
			return extract == null ? null : new EnemyExtract(extract.family(), true);
		}
	}

	//a common material, a fitting potion and, for the concentrated flask, a rare material
	public static class CounterRecipe extends Recipe {

		private static Potion potion(ArrayList<Item> ingredients){
			for (Item item : ingredients) if (item instanceof Potion && !(item instanceof EnemyExtract) && !(item instanceof EnemyCounterPotion)) return (Potion) item;
			return null;
		}

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients){
			EnemyResource common = resource(ingredients, false), rare = resource(ingredients, true);
			Potion potion = potion(ingredients);
			if (common == null || potion == null || !potion.isIdentified() || !fits(common.family(), potion)) return false;
			if (rare != null && rare.family() != common.family()) return false;
			return ingredients.size() == (rare == null ? 2 : 3);
		}

		@Override
		public int cost(ArrayList<Item> ingredients){
			return COST;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients){
			if (!testIngredients(ingredients)) return null;
			Item out = sampleOutput(ingredients);
			for (Item item : ingredients) use(item);
			return out;
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients){
			EnemyResource common = resource(ingredients, false);
			return common == null ? null : new EnemyCounterPotion(common.family(), resource(ingredients, true) != null);
		}
	}
}

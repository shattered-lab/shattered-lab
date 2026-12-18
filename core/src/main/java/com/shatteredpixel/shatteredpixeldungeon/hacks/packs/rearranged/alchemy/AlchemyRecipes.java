/* Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), with Warped PD by GabriWar. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee.LargeKatana;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ForceCube;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

public class AlchemyRecipes {
	public static final class BlueprintRecipe extends Recipe {
		private final Class<? extends Item> first, second;
		private final Class<? extends MeleeWeapon> target;
		private final int energy;

		BlueprintRecipe(Class<? extends Item> a, Class<? extends Item> b,
						Class<? extends MeleeWeapon> out, int cost){
			first = a;
			second = b;
			target = out;
			energy = cost;
		}

		@Override
		public boolean testIngredients(ArrayList<Item> items){
			if (items.size() != 3) return false;
			boolean a = false, b = false, evolution = false;
			for (Item item : items){
				if (item.quantity() <= 0) return false;
				if (!a && (item.getClass() == first || first == HG_T6.class && item instanceof HG_T6)) a = true;
				else if (!b && item.getClass() == second) b = true;
				else if (!evolution && item.getClass() == Evolution.class) evolution = true;
				else return false;
			}
			return items.get(0) != items.get(1) && items.get(0) != items.get(2) && items.get(1) != items.get(2);
		}

		@Override
		public int cost(ArrayList<Item> items){
			return energy;
		}

		@Override
		public BluePrint sampleOutput(ArrayList<Item> items){
			return new BluePrint(Reflection.newInstance(target));
		}

		@Override
		public BluePrint brew(ArrayList<Item> items){
			if (!testIngredients(items)) return null;
			for (Item item : items) item.quantity(item.quantity()-1);
			return sampleOutput(items);
		}
	}

	static final java.util.List<BlueprintRecipe> ALL = Arrays.asList(
			new BlueprintRecipe(RunicBlade.class, UpgradeDust.class, TrueRunicBlade.class, 0),
			new BlueprintRecipe(Glaive.class, UpgradeDust.class, Lance.class, 0),
			new BlueprintRecipe(Greatshield.class, UpgradeDust.class, ObsidianShield.class, 0),
			new BlueprintRecipe(Whip.class, UpgradeDust.class, ChainWhip.class, 0),
			new BlueprintRecipe(Lance.class, ObsidianShield.class, LanceNShield.class, 5),
			new BlueprintRecipe(ChainWhip.class, Flail.class, ChainFlail.class, 5),
			new BlueprintRecipe(AssassinsBlade.class, UpgradeDust.class, UnformedBlade.class, 0),
			new BlueprintRecipe(AR_T5.class, UpgradeDust.class, AR_T6.class, 0),
			new BlueprintRecipe(SR_T5.class, UpgradeDust.class, SR_T6.class, 0),
			new BlueprintRecipe(HG_T5.class, UpgradeDust.class, HG_T6.class, 0),
			new BlueprintRecipe(Spear.class, RoundShield.class, SpearNShield.class, 5),
			new BlueprintRecipe(HG_T6.class, ObsidianShield.class, TacticalShield.class, 5),
			new BlueprintRecipe(Glaive.class, AssassinsBlade.class, AssassinsSpear.class, 5),
			new BlueprintRecipe(Gauntlet.class, ForceCube.class, ForceGlove.class, 5),
			new BlueprintRecipe(Bible.class, UpgradeDust.class, UnholyBible.class, 0),
			new BlueprintRecipe(Greatsword.class, UpgradeDust.class, HugeSword.class, 0),
			new BlueprintRecipe(WarHammer.class, UpgradeDust.class, MeisterHammer.class, 0),
			new BlueprintRecipe(Gauntlet.class, UpgradeDust.class, BeamSaber.class, 0),
			new BlueprintRecipe(Bible.class, HugeSword.class, HolySword.class, 5),
			new BlueprintRecipe(Greatsword.class, Greatsword.class, DualGreatSword.class, 5),
			new BlueprintRecipe(LargeKatana.class, UpgradeDust.class, SharpKatana.class, 0),
			new BlueprintRecipe(GL_T5.class, UpgradeDust.class, GL_T6.class, 0),
			new BlueprintRecipe(RL_T5.class, UpgradeDust.class, RL_T6.class, 0));

	static String hint(Class<?> weapon){
		for (BlueprintRecipe r : ALL){
			if (r.target.isAssignableFrom(weapon)){
				return Messages.get(BluePrint.class, "recipe", Reflection.newInstance(r.first).name(),
						Reflection.newInstance(r.second).name(), new Evolution().name(), r.energy);
			}
		}
		return "";
	}
}

/*
 * Shattered Lab
 * Content pack "Re-ARranged: trinkets, spells & katanas": trinkets, spells, katanas and other items from
 * Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), which is based on ARranged Pixel Dungeon by the same
 * author.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.artifacts.MedicKit;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.magic.Afterimage;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.magic.Stunning;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.trinkets.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.UnstableSpell;

public class RearrangedExtras extends ContentPack {

	private static class SpellRecipe extends Recipe.SimpleRecipe {
		SpellRecipe(Class<? extends Item> first, Class<? extends Item> second, int amount,
		            int energy, Class<? extends Item> result, int quantity){
			inputs = new Class[]{first, second};
			inQuantity = new int[]{1, amount};
			cost = energy;
			output = result;
			outQuantity = quantity;
		}

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients){
			return ingredients.size() == 2 && super.testIngredients(ingredients);
		}
	}

	private final java.util.List<Recipe> recipes = java.util.Arrays.asList(
			new SpellRecipe(StoneOfAugmentation.class, LiquidMetal.class, 20, 3, UpgradeDust.class, 3),
			new SpellRecipe(ScrollOfTransmutation.class, UnstableSpell.class, 1, 4, Evolution.class, 1));

	@Override
	public java.util.List<Recipe> recipes(){
		return recipes;
	}

	@Override
	public String id(){
		return "rearranged_extras";
	}

	@Override
	public Image icon(){
		return new ItemSprite(ExtrasSheet.NORMAL_KATANA);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_trinkets")
				.rowOf(BrokenMagnifyingGlass.class, CrystalBall.class, GrindStone.class, MagicalCompass.class,
						Necklace.class, PinkGem.class, SuspiciousKey.class));
		out.add(new LibraryCatalog.Section("sec_spells")
				.rowOf(ElectricityImbue.class, FireImbueSpell.class, FireMaker.class, IceMaker.class, Xray.class)
				.rowOf(HandyBarricade.class, RapidGrowth.class, UpgradeDust.class, Evolution.class,
						UnstableIdentification.class));
		out.add(new LibraryCatalog.Section("sec_artifacts")
				.rowOf(MedicKit.class));
		out.add(new LibraryCatalog.Section("sec_t1")
				.rowOf(WornKatana.class, Machete.class));
		out.add(new LibraryCatalog.Section("sec_t2")
				.rowOf(ShortKatana.class, DualDagger.class, Nunchaku.class));
		out.add(new LibraryCatalog.Section("sec_t3")
				.rowOf(NormalKatana.class));
		out.add(new LibraryCatalog.Section("sec_t4")
				.rowOf(LongKatana.class));
		out.add(new LibraryCatalog.Section("sec_t5")
				.rowOf(LargeKatana.class, EnhancedMachete.class));
		out.add(new LibraryCatalog.Section("sec_enchants")
				.row(LibraryCatalog.enchanted(Stunning.class, false)));
		out.add(new LibraryCatalog.Section("sec_glyphs")
				.row(LibraryCatalog.inscribed(Afterimage.class, false)));
		return out;
	}

	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();

		//trinkets are offered by the trinket catalyst, which draws from the TRINKET category
		for (Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket> c : java.util.Arrays.asList(
				BrokenMagnifyingGlass.class, CrystalBall.class, GrindStone.class, MagicalCompass.class,
				Necklace.class, PinkGem.class, SuspiciousKey.class)){
			out.add(new Loot(Generator.Category.TRINKET, c));
		}

		//spells are no category's kind, so they lie on floors among the regular items. The fork brewed
		//them in alchemy. Keep the existing rare drops as well.
		out.add(Loot.anywhere(ElectricityImbue.class, 0.15f));
		out.add(Loot.anywhere(FireImbueSpell.class, 0.1f));
		out.add(Loot.anywhere(FireMaker.class, 0.2f));
		out.add(Loot.anywhere(IceMaker.class, 0.2f));
		out.add(Loot.anywhere(Xray.class, 0.15f));
		out.add(Loot.anywhere(HandyBarricade.class, 0.2f));
		out.add(Loot.anywhere(RapidGrowth.class, 0.2f));
		out.add(Loot.anywhere(UpgradeDust.class, 0.15f));
		out.add(Loot.anywhere(Evolution.class, 0.1f));
		out.add(Loot.anywhere(UnstableIdentification.class, 0.2f));

		out.add(new Loot(Generator.Category.ARTIFACT, MedicKit.class));

		out.add(new Loot(Generator.Category.WEP_T1, WornKatana.class));
		out.add(new Loot(Generator.Category.WEP_T1, Machete.class));
		out.add(new Loot(Generator.Category.WEP_T2, ShortKatana.class));
		out.add(new Loot(Generator.Category.WEP_T2, DualDagger.class));
		out.add(new Loot(Generator.Category.WEP_T2, Nunchaku.class));
		out.add(new Loot(Generator.Category.WEP_T3, NormalKatana.class));
		out.add(new Loot(Generator.Category.WEP_T4, LongKatana.class));
		out.add(new Loot(Generator.Category.WEP_T5, LargeKatana.class));
		//the fork gave the enhanced machete only as an upgrade of the machete, so it is a rare find
		out.add(new Loot(Generator.Category.WEP_T5, EnhancedMachete.class, 0.3f, 0));
		return out;
	}

	@Override
	public ArrayList<Magic> magic(){
		ArrayList<Magic> out = new ArrayList<>();
		out.add(new Magic(Stunning.class, Magic.RARE));
		out.add(new Magic(Afterimage.class, Magic.UNCOMMON));
		return out;
	}
}

/*
 * Shattered Lab, content pack "Warped: food, potions & spells": food, potions, elixirs and spells from Warped
 * Pixel Dungeon by GabriWar (GPLv3), a fork of Shattered Pixel Dungeon. Its berries and mushrooms came to
 * Warped from Sprouted Pixel Dungeon by dachhack.
 *
 * The potions and elixirs are stand-alone: always known, with a fixed look, never part of the random
 * potion colours. Not ported: the farming foods and potions (seeds, flour, soil), everything that needs
 * the fork's temperature, seasons, thirst or homestead, the potions with a buff that works through
 * hooks in the fork's character code, the moon berries and the upgrade dust (same reason), the
 * nature's lullaby (living plants), the feather fall (we have the elixir) and the magical porter.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WarpedPantry extends ContentPack {

	@Override
	public String id() {
		return "warped_pantry";
	}

	@Override
	public Image icon() {
		return new ItemSprite(PantrySheet.POTION_MENDING);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_food")
				.rowOf(Aprico.class, Grape.class, Peanut.class, Dates.class, Bread.class, Fish.class, MonsterMeat.class, EagleEgg.class)
				.rowOf(Nut.class, ToastedNut.class, GoldenNut.class, PotionOfConstitution.class));
		out.add(new LibraryCatalog.Section("sec_berries")
				.rowOf(Blackberry.class, Blueberry.class, Cloudberry.class));
		out.add(new LibraryCatalog.Section("sec_mushrooms")
				.rowOf(BlueMilk.class, DeathCap.class, Earthstar.class, GoldenJelly.class, JackOLantern.class, PixieParasol.class));
		out.add(new LibraryCatalog.Section("sec_potions")
				.rowOf(PotionOfMight.class, PotionOfMending.class, PotionOfOverHealing.class, PotionOfBanana.class, PotionOfLantern.class, PotionOfTomatoSoup.class, PotionOfTime.class, PotionOfLightning.class)
				.rowOf(PotionOfSun.class, PotionOfLove.class, PotionOfHypno.class, PotionOfKiwi.class, PotionOfBrain.class, PotionOfButterbread.class, PotionOfMuscle.class));
		out.add(new LibraryCatalog.Section("sec_mass")
				.rowOf(PotionOfAbsoluteZero.class, PotionOfAsh.class, PotionOfBallLightning.class, PotionOfBleeding.class, PotionOfControl.class, PotionOfDeath.class, PotionOfGloop.class, PotionOfHail.class)
				.rowOf(PotionOfSupernova.class, PotionOfPressure.class));
		out.add(new LibraryCatalog.Section("sec_elixirs")
				.rowOf(ElixirOfRestoration.class, ElixirOfVitality.class));
		out.add(new LibraryCatalog.Section("sec_spells")
				.rowOf(CrimsonEpithet.class, DoomCall.class, EnchantmentInfusion.class, Evolution.class, ForcePush.class, Forcefield.class, HolyBlast.class, SpontaneousCombustion.class)
				.rowOf(SeasonChange.class, FeatherFall.class));
		out.add(new LibraryCatalog.Section("sec_garden").rowOf(Apricobush.Seed.class, Waterweed.Seed.class));
		return out;
	}

	@Override
	public java.util.List<Class<? extends com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater>> libraryWells(){
		return java.util.Collections.singletonList(WaterOfTransmutation.class);
	}

	@Override
	public ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Recipe> recipes() {
		ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Recipe> out = new ArrayList<>();
		out.add(new FeatherFall.Recipe());
		return out;
	}

	//rare finds: foods go under the food category, everything else lies among the regular items
	@Override
	public ArrayList<Loot> loot() {
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.FOOD, Aprico.class, 0.3f, 0));
		out.add(new Loot(Generator.Category.FOOD, Grape.class, 0.3f, 0));
		out.add(new Loot(Generator.Category.FOOD, Peanut.class, 0.3f, 0));
		out.add(new Loot(Generator.Category.FOOD, Dates.class, 0.3f, 0));
		out.add(new Loot(Generator.Category.FOOD, Bread.class, 0.25f, 0));
		out.add(new Loot(Generator.Category.FOOD, Fish.class, 0.25f, 0));
		out.add(new Loot(Generator.Category.FOOD, MonsterMeat.class, 0.3f, 0));
		out.add(new Loot(Generator.Category.FOOD, EagleEgg.class, 0.2f, 0));
		out.add(new Loot(Generator.Category.FOOD, Nut.class, 0.3f, 0));
		out.add(new Loot(Generator.Category.FOOD, ToastedNut.class, 0.2f, 0));
		out.add(new Loot(Generator.Category.FOOD, GoldenNut.class, 0.05f, 0));
		out.add(new Loot(Generator.Category.FOOD, PotionOfConstitution.class, 0.05f, 0));
		out.add(new Loot(Generator.Category.FOOD, Blackberry.class, 0.15f, 0));
		out.add(new Loot(Generator.Category.FOOD, Blueberry.class, 0.15f, 0));
		out.add(new Loot(Generator.Category.FOOD, Cloudberry.class, 0.15f, 0));
		out.add(new Loot(Generator.Category.FOOD, BlueMilk.class, 0.1f, 0));
		out.add(new Loot(Generator.Category.FOOD, DeathCap.class, 0.1f, 0));
		out.add(new Loot(Generator.Category.FOOD, Earthstar.class, 0.1f, 0));
		out.add(new Loot(Generator.Category.FOOD, GoldenJelly.class, 0.1f, 0));
		out.add(new Loot(Generator.Category.FOOD, JackOLantern.class, 0.1f, 0));
		out.add(new Loot(Generator.Category.FOOD, PixieParasol.class, 0.1f, 0));
		out.add(Loot.anywhere(PotionOfMight.class, 0.1f));
		out.add(Loot.anywhere(PotionOfMending.class, 0.2f));
		out.add(Loot.anywhere(PotionOfOverHealing.class, 0.1f));
		out.add(Loot.anywhere(PotionOfBanana.class, 0.15f));
		out.add(Loot.anywhere(PotionOfLantern.class, 0.2f));
		out.add(Loot.anywhere(PotionOfTomatoSoup.class, 0.2f));
		out.add(Loot.anywhere(PotionOfTime.class, 0.15f));
		out.add(Loot.anywhere(PotionOfLightning.class, 0.15f));
		out.add(Loot.anywhere(PotionOfSun.class, 0.15f));
		out.add(Loot.anywhere(PotionOfLove.class, 0.15f));
		out.add(Loot.anywhere(PotionOfHypno.class, 0.1f));
		out.add(Loot.anywhere(PotionOfKiwi.class, 0.2f));
		out.add(Loot.anywhere(PotionOfBrain.class, 0.15f));
		out.add(Loot.anywhere(PotionOfButterbread.class, 0.15f));
		out.add(Loot.anywhere(PotionOfAbsoluteZero.class, 0.15f));
		out.add(Loot.anywhere(PotionOfAsh.class, 0.15f));
		out.add(Loot.anywhere(PotionOfBallLightning.class, 0.15f));
		out.add(Loot.anywhere(PotionOfBleeding.class, 0.15f));
		out.add(Loot.anywhere(PotionOfControl.class, 0.1f));
		out.add(Loot.anywhere(PotionOfDeath.class, 0.1f));
		out.add(Loot.anywhere(PotionOfGloop.class, 0.15f));
		out.add(Loot.anywhere(PotionOfHail.class, 0.15f));
		out.add(Loot.anywhere(PotionOfSupernova.class, 0.1f));
		out.add(Loot.anywhere(PotionOfPressure.class, 0.15f));
		out.add(Loot.anywhere(ElixirOfRestoration.class, 0.15f));
		out.add(Loot.anywhere(ElixirOfVitality.class, 0.15f));
		out.add(Loot.anywhere(CrimsonEpithet.class, 0.15f));
		out.add(Loot.anywhere(DoomCall.class, 0.1f));
		out.add(Loot.anywhere(EnchantmentInfusion.class, 0.1f));
		out.add(Loot.anywhere(Evolution.class, 0.1f));
		out.add(Loot.anywhere(ForcePush.class, 0.15f));
		out.add(Loot.anywhere(Forcefield.class, 0.15f));
		out.add(Loot.anywhere(HolyBlast.class, 0.15f));
		out.add(Loot.anywhere(SpontaneousCombustion.class, 0.1f));
		out.add(Loot.anywhere(SeasonChange.class, 0.1f));
		out.add(Loot.anywhere(PotionOfMuscle.class, 0.2f));
		out.add(Loot.anywhere(FeatherFall.class, 0.15f));
		return out;
	}
}

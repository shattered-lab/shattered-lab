/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities": treasure bags, strange scrolls,
 * wands, bombs, stones and cheese from Experienced Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of
 * Shattered Pixel Dungeon.
 *
 * Not ported (they need the fork's 64-bit numbers, cycles, perks or grinding): the psyche chests, the
 * potion of overload, the fire and respawn boosters and the magical porter. The flashbang is skipped
 * because the game already has one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class ExperiencedLoot extends ContentPack {

	@Override
	public String id() {
		return "experienced_loot";
	}

	@Override
	public Image icon() {
		return new ItemSprite(LootSheet.BIGGER_GAMBLE_BAG);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_boss_bags")
				.rowOf(GooTreasureBag.class, TenguTreasureBag.class, DM300TreasureBag.class, DKTreasureBag.class));
		out.add(new LibraryCatalog.Section("sec_lucky_bags")
				.rowOf(GambleBag.class, BiggerGambleBag.class, BurntBag.class, IdealBag.class,
						QualityBag.class, AlchemyBag.class));
		out.add(new LibraryCatalog.Section("sec_finds")
				.rowOf(Plutonium.class, OsmiridiumPlate.class, BrokenEnderiumBlade.class, EnergyBottle.class));
		out.add(new LibraryCatalog.Section("sec_scrolls")
				.rowOf(ScrollOfMidas.class, ScrollOfDetermination.class));
		out.add(new LibraryCatalog.Section("sec_spells")
				.rowOf(Vampirism.class, IdentificationBomb.class));
		out.add(new LibraryCatalog.Section("sec_bombs")
				.rowOf(ShockBomb.class));
		out.add(new LibraryCatalog.Section("sec_stones")
				.rowOf(StoneOfDisarming.class));
		out.add(new LibraryCatalog.Section("sec_wands")
				.rowOf(WandOfEarthblast.class, WandOfUnstable.class));
		out.add(new LibraryCatalog.Section("sec_missiles")
				.rowOf(Clayball.class));
		out.add(new LibraryCatalog.Section("sec_food")
				.rowOf(Cheese.class, CheeseChunk.class));
		return out;
	}

	//bags, scrolls, spells and bombs have no drop category in this game: they are library only.
	//The clay ball and the cheese are strong, so they are rarer than regular items.
	@Override
	public ArrayList<Loot> loot() {
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.WAND, WandOfEarthblast.class));
		out.add(new Loot(Generator.Category.WAND, WandOfUnstable.class));
		out.add(new Loot(Generator.Category.STONE, StoneOfDisarming.class));
		out.add(new Loot(Generator.Category.FOOD, Cheese.class, 0.25f, 0));
		out.add(new Loot(Generator.Category.FOOD, CheeseChunk.class, 0.5f, 0));
		out.add(new Loot(Generator.Category.MIS_T1, Clayball.class, 0.25f, 0));
		//no category's kind: they lie on floors among the regular items, rarely (boss bags and the
		//ideal bag's finds stay out: the first belong to bosses, the second come from the ideal bag)
		for (Class<? extends Item> c : new Class[]{GambleBag.class, BurntBag.class, QualityBag.class,
				AlchemyBag.class}) out.add(Loot.anywhere(c, 0.1f));
		out.add(Loot.anywhere(BiggerGambleBag.class, 0.05f));
		out.add(Loot.anywhere(IdealBag.class, 0.03f));
		out.add(Loot.anywhere(ScrollOfMidas.class, 0.15f));
		out.add(Loot.anywhere(ScrollOfDetermination.class, 0.15f));
		out.add(Loot.anywhere(Vampirism.class, 0.15f));
		out.add(Loot.anywhere(IdentificationBomb.class, 0.15f));
		out.add(Loot.anywhere(ShockBomb.class, 0.3f));
		return out;
	}
}

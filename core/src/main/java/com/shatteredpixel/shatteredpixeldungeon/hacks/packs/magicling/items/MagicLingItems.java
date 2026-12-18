/*
 * Shattered Lab
 * Content pack "Magic Ling: items": wands, rings, artifacts, potions, scrolls, food and an armor glyph from
 * Magic Ling Pixel Dungeon by LingASDJ (GPLv3).
 *
 * Not ported: the wand of the sun (a free-standing sun actor with its own sprite), the wine, alcohol and
 * molotov potions (they need the fork's drunkenness, alcohol gas, marigold and blaze-zone systems), the holy
 * water (it only acts on the fork's vampire and zombie), the lightning shield and liquid flame X potions
 * (they need the fork's champion hero and halomethane fire), the dragon king breath potion and the elixirs of
 * the dragon king, nuke cole and ghost ling (halomethane fire and its aura buff, which hook into combat), the
 * water soul elixir (a healing potion with food, the game has both), the scroll of flame cursed (frost
 * burning), the scroll of bless go tend (hooks in melee weapon and armor code), the laser python bomb (the
 * fork's laser tower), the pork dumpling (permanent strength and halomethane fire), the communication relay
 * (the mercenary shop), the electrical smoke and soul banner artifacts (the fork's own smoke blob, charging
 * hooks and soul-capture system), and the base classes SelectableWand and SelectableRing.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class MagicLingItems extends ContentPack {

	private static final Class<? extends Item>[] FOODS = new Class[]{
			Cake.class, CrivusFruitsFood.class, LightFood.class, QieCake.class, RedCrab.class, RiceCake.class,
			RiceDumplingsRed.class, RiceDumplingsPink.class, RiceDumplingsOrange.class, RiceDumplingsLink.class,
			SakaMeat.class};

	@Override
	public String id(){
		return "magicling_items";
	}

	@Override
	public Image icon(){
		return new ItemSprite(MLItemSheet.WAND_GODICE);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_wands")
				.rowOf(WandOfAnmy.class, WandOfGodIce.class, WandOfScale.class));
		out.add(new LibraryCatalog.Section("sec_rings")
				.rowOf(RingOfAccEvasion.class, RingOfReTenacity.class));
		out.add(new LibraryCatalog.Section("sec_artifacts")
				.rowOf(MagneticCrown.class, GoldIronHammer.class, WraithAmulet.class));
		out.add(new LibraryCatalog.Section("sec_potions")
				.rowOf(PotionOfNoWater.class, PotionOfLightStormCloud.class));
		//the bosses pack's jungle potion of purity, found at the forest bosses: here among the potions (MagicLingBosses)
		if (LibraryCatalog.packOn("magicling_bosses")) out.add(new LibraryCatalog.Section("sec_forest")
				.rowOf(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.Purity.class));
		out.add(new LibraryCatalog.Section("sec_scrolls")
				.rowOf(ScrollOfGolems.class, ScrollOfRoseShiled.class));
		out.add(new LibraryCatalog.Section("sec_food")
				.rowOf(Cake.class, CrivusFruitsFood.class, LightFood.class, QieCake.class, RedCrab.class,
						RiceCake.class, SakaMeat.class)
				.rowOf(RiceDumplingsRed.class, RiceDumplingsPink.class, RiceDumplingsOrange.class,
						RiceDumplingsLink.class));
		out.add(new LibraryCatalog.Section("sec_glyphs")
				.row(LibraryCatalog.inscribed(Explosion.class, false)));
		return out;
	}

	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.WAND, WandOfAnmy.class, 0.5f, 0));
		out.add(new Loot(Generator.Category.WAND, WandOfGodIce.class));
		out.add(new Loot(Generator.Category.WAND, WandOfScale.class));
		out.add(new Loot(Generator.Category.RING, RingOfAccEvasion.class));
		out.add(new Loot(Generator.Category.RING, RingOfReTenacity.class));
		out.add(new Loot(Generator.Category.ARTIFACT, MagneticCrown.class));
		out.add(new Loot(Generator.Category.ARTIFACT, GoldIronHammer.class));
		out.add(new Loot(Generator.Category.ARTIFACT, WraithAmulet.class));
		//stand-alone potions and scrolls stay out of the POTION and SCROLL categories
		out.add(Loot.anywhere(PotionOfNoWater.class, 0.15f));
		out.add(Loot.anywhere(PotionOfLightStormCloud.class, 0.1f));
		out.add(Loot.anywhere(ScrollOfGolems.class, 0.1f));
		out.add(Loot.anywhere(ScrollOfRoseShiled.class, 0.15f));
		for (Class<? extends Item> c : FOODS){
			float weight = c == Cake.class ? 0.1f : c == RedCrab.class || c == LightFood.class ? 0.2f : 0.3f;
			out.add(new Loot(Generator.Category.FOOD, c, weight, 0));
		}
		return out;
	}

	@Override
	public ArrayList<Magic> magic(){
		ArrayList<Magic> out = new ArrayList<>();
		out.add(new Magic(Explosion.class, Magic.UNCOMMON));
		return out;
	}
}

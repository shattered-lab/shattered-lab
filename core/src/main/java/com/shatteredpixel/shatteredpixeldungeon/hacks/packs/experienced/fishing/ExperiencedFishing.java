/*
 * Shattered Lab, content pack "Experienced: fishing & smithing": fishing rods with their hook, a fishing
 * spear and the blacksmith's crystal weapons from Experienced Pixel Dungeon by TrashboxBobylev (GPLv3), a
 * fork of Shattered Pixel Dungeon.
 *
 * The Hook is an NPC and so it is in no monster list.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.EndlessCycles;

public class ExperiencedFishing extends ContentPack {

	public static void shopStock(ArrayList<Item> stock){
		if (Dungeon.branch != 0 || Dungeon.depth != 6 || !Packs.enabled(Packs.byId("experienced_fishing"))) return;
		switch (EndlessCycles.cycleNow()){
			case 0: stock.add(new BasicFishingRod()); break;
			case 1: stock.add(new GoldenFishingRod()); break;
			case 2: stock.add(new NeutroniumFishingRod()); break;
			case 3: stock.add(new AvaritiaFishingRod()); break;
			case 4: stock.add(new ChaosFishingRod()); break;
			case 5: stock.add(new SpiritualFishingRod()); break;
		}
	}

	@Override
	public String id() {
		return "experienced_fishing";
	}

	@Override
	public Image icon() {
		return new ItemSprite(FishingSheet.GOLDEN_ROD);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_rods")
				.rowOf(BasicFishingRod.class, GoldenFishingRod.class, NeutroniumFishingRod.class,
						AvaritiaFishingRod.class, ChaosFishingRod.class, SpiritualFishingRod.class));
		out.add(new LibraryCatalog.Section("sec_spear")
				.rowOf(FishingSpear.class));
		out.add(new LibraryCatalog.Section("sec_smith")
				.rowOf(StarlightSmasher.class, RegrowingSlasher.class, FiringSnapper.class,
						GleamingStaff.class, FantasmalStabber.class));
		return out;
	}

	//rods are no category's kind: they lie among the regular floor items, the better ones more rarely.
	//The blacksmith weapons are unique rewards and never drop.
	@Override
	public ArrayList<Loot> loot() {
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.MIS_T2, FishingSpear.class));
		out.add(Loot.anywhere(BasicFishingRod.class, 0.1f));
		out.add(Loot.anywhere(GoldenFishingRod.class, 0.08f));
		out.add(Loot.anywhere(NeutroniumFishingRod.class, 0.06f));
		out.add(Loot.anywhere(AvaritiaFishingRod.class, 0.04f));
		out.add(Loot.anywhere(ChaosFishingRod.class, 0.03f));
		out.add(Loot.anywhere(SpiritualFishingRod.class, 0.02f));
		return out;
	}
}

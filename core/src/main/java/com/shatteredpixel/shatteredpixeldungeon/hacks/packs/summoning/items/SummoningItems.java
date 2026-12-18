/*
 * Shattered Lab, content pack "Summoning: items", from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * a fork of Shattered Pixel Dungeon.
 *
 * Not ported: everything that needs the fork's minions, attunement or staffs (the attunement elixir and
 * scroll, the conjurer's book, the wand of conjuration, the stone of targeting, the magic spells, the cloak
 * glyphs, the soul of Yendor and the scroll of soul energy); the class armors and quest items; the flashbang
 * and rat bomb (the game has a flashbang already); the wand of stench (it needs the fork's stench monster);
 * the perfume brew (it needs a change to every creature's speed); the adrenaline surge potion (the game has
 * one); the feather fall spell and the magical porter (they need changes to chasms and the depth system);
 * the slingshot (it needs the fork's ammo); the broadsword (tier 6, ignores strength) and the second dagger
 * (a plain tier 2 dagger); all eight ring artifacts (each one hooks into the hero's or every creature's
 * combat code, or into the wand code).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.curses.Exhausting;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.curses.Fragile;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class SummoningItems extends ContentPack {

	@Override
	public String id() {
		return "summoning_items";
	}

	@Override
	public Image icon() {
		return new ItemSprite(SummonSheet.WAND_STARS);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_bombs")
				.rowOf(Webbomb.class, SupplyBomb.class));
		out.add(new LibraryCatalog.Section("sec_stones")
				.rowOf(StoneOfAffection.class, StoneOfDeepenedSleep.class));
		out.add(new LibraryCatalog.Section("sec_wands")
				.rowOf(WandOfCrystalBullet.class, WandOfBounceBeams.class, WandOfStars.class));
		out.add(new LibraryCatalog.Section("sec_spells")
				.rowOf(AquaBlast.class, ArcaneCatalyst.class, Contain.class, EnchantParchment.class, Enrage.class));
		out.add(new LibraryCatalog.Section("sec_potions")
				.rowOf(AlchemicalCatalyst.class, PotionOfHolyFuror.class, RagingBrew.class));
		out.add(new LibraryCatalog.Section("sec_scrolls")
				.rowOf(ScrollOfAffection.class, ScrollOfConfusion.class, ScrollOfPetrification.class));
		out.add(new LibraryCatalog.Section("sec_weapons")
				.rowOf(Cleaver.class));
		out.add(new LibraryCatalog.Section("sec_curses")
				.row(LibraryCatalog.enchanted(Exhausting.class, true), LibraryCatalog.enchanted(Fragile.class, true)));
		return out;
	}

	@Override
	public ArrayList<Loot> loot() {
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.WAND, WandOfCrystalBullet.class));
		out.add(new Loot(Generator.Category.WAND, WandOfBounceBeams.class));
		out.add(new Loot(Generator.Category.WAND, WandOfStars.class));
		out.add(new Loot(Generator.Category.STONE, StoneOfAffection.class));
		out.add(new Loot(Generator.Category.STONE, StoneOfDeepenedSleep.class, 0.5f, 0));
		out.add(new Loot(Generator.Category.WEP_T2, Cleaver.class));
		//no category's kind (bombs and spells have none here; the potions and scrolls are stand-alone):
		//they lie on floors among the regular items, rarely
		out.add(Loot.anywhere(Webbomb.class, 0.3f));
		out.add(Loot.anywhere(SupplyBomb.class, 0.2f));
		out.add(Loot.anywhere(AquaBlast.class, 0.2f));
		out.add(Loot.anywhere(ArcaneCatalyst.class, 0.2f));
		out.add(Loot.anywhere(Contain.class, 0.1f));
		out.add(Loot.anywhere(EnchantParchment.class, 0.1f));
		out.add(Loot.anywhere(Enrage.class, 0.2f));
		out.add(Loot.anywhere(AlchemicalCatalyst.class, 0.2f));
		out.add(Loot.anywhere(PotionOfHolyFuror.class, 0.15f));
		out.add(Loot.anywhere(RagingBrew.class, 0.2f));
		out.add(Loot.anywhere(ScrollOfAffection.class, 0.15f));
		out.add(Loot.anywhere(ScrollOfConfusion.class, 0.15f));
		out.add(Loot.anywhere(ScrollOfPetrification.class, 0.15f));
		return out;
	}

	@Override
	public ArrayList<Magic> magic() {
		ArrayList<Magic> out = new ArrayList<>();
		out.add(new Magic(Exhausting.class, Magic.CURSE));
		out.add(new Magic(Fragile.class, Magic.CURSE));
		return out;
	}
}

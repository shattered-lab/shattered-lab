/*
 * Shattered Lab, content pack "Re-ARranged: Archer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The pack: the archer class with its five bows and arrows. The bows are found as loot by every class.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class RearrangedArcher extends ContentPack {

	@Override
	public String id() {
		return "rearranged_archer";
	}

	@Override
	public Image icon() {
		return new ItemSprite(ArcherSheet.BOW);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_bows")
				.rowOf(WornShortBow.class, ShortBow.class, Bow.class, LongBow.class, GreatBow.class));
		out.add(new LibraryCatalog.Section("sec_ammo")
				.rowOf(ArrowItem.class, ArrowBelt.class));
		//class items, never dropped at random
		out.add(new LibraryCatalog.Section("sec_items")
				.rowOf(ArrowBag.class, ArcherArmor.class));
		return out;
	}

	//each bow in the weapon category of its tier, as heavy as the other weapons; arrows lie on floors
	@Override
	public ArrayList<Loot> loot() {
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.WEP_T1, WornShortBow.class, 2f, 1));
		out.add(new Loot(Generator.Category.WEP_T2, ShortBow.class, 2f, 2));
		out.add(new Loot(Generator.Category.WEP_T3, Bow.class, 2f, 3));
		out.add(new Loot(Generator.Category.WEP_T4, LongBow.class, 2f, 4));
		out.add(new Loot(Generator.Category.WEP_T5, GreatBow.class, 2f, 5));
		out.add(Loot.anywhere(ArrowBelt.class, 1.5f));
		out.add(Loot.anywhere(ArrowItem.class, 1f));
		return out;
	}

	@Override
	public ArrayList<PackClass> heroClasses() {
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new ArcherClass(this));
		return out;
	}
}

/*
 * Shattered Lab
 * Content pack "Warped: melee weapons": melee weapons from Warped Pixel Dungeon by GabriWar (GPLv3),
 * which gathers them from Sprouted, Overgrown, Unleashed and other mods.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WarpedMelee extends ContentPack {

	@Override
	public String id(){
		return "warped_melee";
	}

	@Override
	public Image icon(){
		return new ItemSprite(MeleeSheet.LARGE_SWORD);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_t1")
				.rowOf(Saber.class, Scalpel.class, Triangolo.class, TrickSand.class)
				.rowOf(MageBook.class));
		out.add(new LibraryCatalog.Section("sec_t2")
				.rowOf(AssassinsKnife.class, DualKnife.class, FightGloves.class, Knife.class)
				.rowOf(MageStaff.class, MasonsHammer.class, WoodcuttersAxe.class, MirrorDoll.class)
				.rowOf(Flute.class));
		out.add(new LibraryCatalog.Section("sec_t3")
				.rowOf(BroadSword.class, Nunchakus.class, Spork.class, WindBottle.class)
				.rowOf(Wardrum.class));
		out.add(new LibraryCatalog.Section("sec_t4")
				.rowOf(Axe.class, HandLight.class, PrayerWheel.class, RoyalSpork.class)
				.rowOf(Trumpet.class));
		out.add(new LibraryCatalog.Section("sec_t5")
				.rowOf(LargeSword.class, StoneCross.class, Harp.class));
		return out;
	}

	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.WEP_T1, Saber.class));
		out.add(new Loot(Generator.Category.WEP_T1, Scalpel.class));
		out.add(new Loot(Generator.Category.WEP_T1, Triangolo.class));
		out.add(new Loot(Generator.Category.WEP_T1, TrickSand.class));
		out.add(new Loot(Generator.Category.WEP_T1, MageBook.class));
		out.add(new Loot(Generator.Category.WEP_T2, AssassinsKnife.class));
		out.add(new Loot(Generator.Category.WEP_T2, DualKnife.class));
		out.add(new Loot(Generator.Category.WEP_T2, FightGloves.class));
		out.add(new Loot(Generator.Category.WEP_T2, Knife.class));
		out.add(new Loot(Generator.Category.WEP_T2, MageStaff.class));
		out.add(new Loot(Generator.Category.WEP_T2, MasonsHammer.class));
		out.add(new Loot(Generator.Category.WEP_T2, WoodcuttersAxe.class));
		out.add(new Loot(Generator.Category.WEP_T2, MirrorDoll.class));
		out.add(new Loot(Generator.Category.WEP_T2, Flute.class));
		out.add(new Loot(Generator.Category.WEP_T3, BroadSword.class));
		out.add(new Loot(Generator.Category.WEP_T3, Nunchakus.class));
		out.add(new Loot(Generator.Category.WEP_T3, Spork.class));
		out.add(new Loot(Generator.Category.WEP_T3, WindBottle.class));
		out.add(new Loot(Generator.Category.WEP_T3, Wardrum.class));
		out.add(new Loot(Generator.Category.WEP_T4, Axe.class));
		out.add(new Loot(Generator.Category.WEP_T4, HandLight.class));
		out.add(new Loot(Generator.Category.WEP_T4, PrayerWheel.class));
		out.add(new Loot(Generator.Category.WEP_T4, RoyalSpork.class));
		out.add(new Loot(Generator.Category.WEP_T4, Trumpet.class));
		out.add(new Loot(Generator.Category.WEP_T5, LargeSword.class));
		out.add(new Loot(Generator.Category.WEP_T5, StoneCross.class));
		out.add(new Loot(Generator.Category.WEP_T5, Harp.class));
		return out;
	}
}

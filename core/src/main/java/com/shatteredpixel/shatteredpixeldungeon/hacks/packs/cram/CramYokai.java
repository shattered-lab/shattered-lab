/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.IronFan;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.KitsuneArmor;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.OfferingCoin;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.Tail;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.TuftOfFur;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.BurstBall;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.CursedBall;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.Kanabo;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.OniArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/** The pack: the Oni with her cursed ball, and the Kitsune with her tail. Their first weapons are loot for everyone. */
public class CramYokai extends ContentPack {

	@Override
	public String id() {
		return "cram_yokai";
	}

	@Override
	public Image icon() {
		return new ItemSprite(CramSheet.CURSED_BALL);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_weapons")
				.rowOf(Kanabo.class, IronFan.class, OfferingCoin.class));
		//class items, never dropped at random
		out.add(new LibraryCatalog.Section("sec_class")
				.rowOf(CursedBall.class, Tail.class, OniArmor.class, KitsuneArmor.class, BurstBall.class, TuftOfFur.class));
		return out;
	}

	//as in the original: beside the other weapons of tier 1, as heavy as them
	@Override
	public ArrayList<Loot> loot() {
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.WEP_T1, Kanabo.class, 2f, 1));
		out.add(new Loot(Generator.Category.WEP_T1, IronFan.class, 2f, 1));
		out.add(new Loot(Generator.Category.MIS_T1, OfferingCoin.class, 3f, 1));
		return out;
	}

	@Override
	public ArrayList<PackClass> heroClasses() {
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new OniClass(this));
		out.add(new KitsuneClass(this));
		return out;
	}
}

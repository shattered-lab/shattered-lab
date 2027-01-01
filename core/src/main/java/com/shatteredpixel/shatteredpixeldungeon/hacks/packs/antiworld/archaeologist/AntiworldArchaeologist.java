/*
 * Shattered Lab
 * Content pack "Antiworld: archaeologist": the Archaeologist of Antiworld Pixel Dungeon V8 by artstrnv-code
 * (GPL-3.0-or-later), based on Shattered Pixel Dungeon, with his hidden well of magic, his quest and the four
 * items the fork rewards him with.
 *
 * The class is a HeroClass constant (ARCHAEOLOGIST) described to the game by ArchaeologistClass. The pack's
 * switch shows or hides it at hero select; a run of his keeps loading and playing with the pack off. The fork
 * gives the rewards for bosses of its Ancient Branch, which is not ported: here they are library items and pack
 * loot with the fork's weights.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class AntiworldArchaeologist extends ContentPack {

	public static final String ID = "antiworld_archaeologist";

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new Image(ArchaeologistSheet.EMBLEM);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_rewards")
				.rowOf(ArchaeologistRewards.HolyPunisherSword.class, ArchaeologistRewards.ThroatSpray.class,
						ArchaeologistRewards.Salt.class, ArchaeologistRewards.WaltzCrown.class));
		return out;
	}

	//the fork's weight is out of 100 for a whole category; a pack loot weight of 1 is one class of it
	private static Loot fork(Generator.Category cat, Class<? extends Item> item, float weight){
		return new Loot(cat, item, weight / 100f * Math.max(1, cat.classes.length), 0);
	}

	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		out.add(fork(Generator.Category.WEP_T5, ArchaeologistRewards.HolyPunisherSword.class, 4));
		out.add(fork(Generator.Category.POTION, ArchaeologistRewards.ThroatSpray.class, 8));
		out.add(fork(Generator.Category.FOOD, ArchaeologistRewards.Salt.class, 8));
		out.add(fork(Generator.Category.POTION, ArchaeologistRewards.WaltzCrown.class, 8));
		return out;
	}

	@Override
	public ArrayList<PackClass> heroClasses(){
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new ArchaeologistClass(this));
		return out;
	}

	@Override
	public ArrayList<Branch> branches(){
		ArrayList<Branch> out = new ArrayList<>();
		out.add(new MemoryBranch());
		return out;
	}
}

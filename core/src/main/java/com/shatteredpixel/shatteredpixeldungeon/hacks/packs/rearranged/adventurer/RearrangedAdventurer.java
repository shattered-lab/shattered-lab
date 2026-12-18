/*
 * Shattered Lab
 * Content pack "Re-ARranged: Adventurer": the Adventurer hero class with his shovel and vine ropes, three
 * subclasses (Engineer, Explorer, Researcher), talents and armor abilities, from Re-ARranged Pixel Dungeon
 * by Hoto-Mocha (GPLv3), which is based on ARranged Pixel Dungeon by the same author.
 *
 * The class is a HeroClass constant (ADVENTURER) and is described to the game by AdventurerClass. The
 * pack's switch shows or hides it at hero select; an adventurer run keeps loading and playing with the
 * pack off. His machete comes from the pack rearranged_extras, the bullets of the Engineer's cannon and
 * mortar from the pack rearranged_guns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.AdventurerArmor;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.HoledPouch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.MinersTool;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.Rope;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.Shovel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.Spade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class RearrangedAdventurer extends ContentPack {

	@Override
	public String id(){
		return "rearranged_adventurer";
	}

	@Override
	public Image icon(){
		return new ItemSprite(AdventurerSheet.SHOVEL);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//class items, never dropped at random
		out.add(new LibraryCatalog.Section("sec_items")
				.rowOf(Shovel.class, Spade.class, MinersTool.class, Rope.class)
				.rowOf(AdventurerArmor.class, HoledPouch.class));
		return out;
	}

	@Override
	public ArrayList<PackClass> heroClasses(){
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new AdventurerClass(this));
		return out;
	}
}

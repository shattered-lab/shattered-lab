/*
 * Shattered Lab
 * Content pack "Re-ARranged: spellbooks & pills": spellbooks and pills from Re-ARranged Pixel Dungeon by
 * Hoto-Mocha (GPLv3), which is based on ARranged Pixel Dungeon by the same author.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class RearrangedBooks extends ContentPack {

	@Override
	public String id(){
		return "rearranged_books";
	}

	@Override
	public Image icon(){
		return new ItemSprite(BooksSheet.BOOK_OF_MAGIC);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_spellbooks")
				.rowOf(BookOfMagic.class, BookOfFire.class, BookOfFrost.class, BookOfThunderBolt.class,
						BookOfDisintegration.class, BookOfLight.class, BookOfCorrosion.class)
				.rowOf(BookOfEarth.class, BookOfBlast.class, BookOfCorruption.class, BookOfWarding.class,
						BookOfRegrowth.class, BookOfTransfusion.class));
		out.add(new LibraryCatalog.Section("sec_pills")
				.rowOf(PillOfHealing.class, PillOfAntibiotics.class, PillOfVitamin.class, PillOfAwakening.class,
						PillOfAcceleration.class, PillOfInvisibility.class, PillOfLevitation.class,
						PillOfMindFocus.class)
				.rowOf(PillOfFlame.class, PillOfFrost.class, PillOfToxin.class, PillOfParalysis.class));
		return out;
	}

	//spellbooks and pills are no potions, scrolls or wands, so they lie on floors among the regular items
	//(the fork makes them in alchemy, which a pack can't add). Books are reusable, so they are rarer.
	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		for (LibraryCatalog.Section s : sections()){
			float weight = s.key.equals("sec_spellbooks") ? 0.15f : 0.4f;
			for (ArrayList<LibraryCatalog.Maker> row : s.rows){
				for (LibraryCatalog.Maker m : row){
					out.add(Loot.anywhere(m.make().getClass(), weight));
				}
			}
		}
		return out;
	}
}

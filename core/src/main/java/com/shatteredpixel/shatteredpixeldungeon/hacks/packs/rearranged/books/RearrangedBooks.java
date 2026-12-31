/*
 * Shattered Lab
 * Content pack "Re-ARranged: spellbooks & pills": spellbooks and pills from Re-ARranged Pixel Dungeon by
 * Hoto-Mocha (GPLv3), which is based on ARranged Pixel Dungeon by the same author.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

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

	@SuppressWarnings("unchecked")
	private static final Class<? extends Item>[] BOOKS = new Class[]{ BookOfMagic.class, BookOfThunderBolt.class,
			BookOfDisintegration.class, BookOfFire.class, BookOfCorrosion.class, BookOfBlast.class, BookOfEarth.class,
			BookOfFrost.class, BookOfLight.class, BookOfWarding.class, BookOfTransfusion.class, BookOfCorruption.class,
			BookOfRegrowth.class };

	//Level.destroy: a bookshelf which burns down or is shot to pieces leaves something behind now and then (5%, more
	//with a ring of wealth): a scroll in 8 of 10 cases, a scroll of transmutation or a spellbook in one each.
	//Not in the Library, its shelves grow back.
	public static void destroyed( Level level, int terrain, int pos ){
		if (terrain != Terrain.BOOKSHELF || level != Dungeon.level || level instanceof LibraryLevel || !Packs.enabled( Packs.byId( "rearranged_books" ) )) return;
		if (Random.Float() >= (1/20f)*RingOfWealth.dropChanceMultiplier( Dungeon.hero() )) return;
		Heap heap = level.drop( shelfPrize( Random.Int(10) ), pos );
		if (heap.sprite != null) heap.sprite.drop();
	}

	public static Item shelfPrize( int roll ){
		switch (roll){
			case 0:  return new ScrollOfTransmutation();
			case 1:  return Reflection.newInstance( Random.element( BOOKS ) );
			default: return Generator.randomUsingDefaults( Generator.Category.SCROLL );
		}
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

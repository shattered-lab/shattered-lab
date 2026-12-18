/*
 * Shattered Lab
 * Content pack "Re-ARranged: Samurai": the Samurai hero class with its sheath, subclasses, talents and
 * armor abilities, from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), which is based on ARranged Pixel
 * Dungeon by the same author.
 *
 * The class is a HeroClass constant (SAMURAI) and is described to the game by SamuraiClass. The pack's
 * switch shows or hides it at hero select; a samurai run keeps loading and playing with the pack off.
 * Its katanas come from the pack rearranged_extras.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class RearrangedSamurai extends ContentPack {

	@Override
	public String id(){
		return "rearranged_samurai";
	}

	@Override
	public Image icon(){
		return new ItemSprite(SamuraiSheet.SHEATH);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//class items, never dropped at random
		out.add(new LibraryCatalog.Section("sec_items")
				.rowOf(Sheath.class, SheathFragment.class, SamuraiArmor.class));
		return out;
	}

	@Override
	public ArrayList<PackClass> heroClasses(){
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new SamuraiClass(this));
		return out;
	}
}

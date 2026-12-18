/*
 * Shattered Lab
 * Content pack "Re-ARranged: Knight": the Knight hero class with his shield, spirit horse, prayers,
 * subclasses, talents and armor abilities, from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), which is
 * based on ARranged Pixel Dungeon by the same author.
 *
 * The class is a HeroClass constant (KNIGHT) and is described to the game by KnightClass. The pack's
 * switch shows or hides it at hero select; a knight run keeps loading and playing with the pack off.
 * His saber is the Saber of the pack warped_melee.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class RearrangedKnight extends ContentPack {

	@Override
	public String id(){
		return "rearranged_knight";
	}

	@Override
	public Image icon(){
		return new ItemSprite(KnightSheet.KNIGHT_SHIELD);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//class items, never dropped at random
		out.add(new LibraryCatalog.Section("sec_items")
				.rowOf(KnightsShield.class, Rosary.class, Saddle.class, KnightArmor.class, BrokenShield.class));
		return out;
	}

	@Override
	public ArrayList<PackClass> heroClasses(){
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new KnightClass(this));
		return out;
	}
}

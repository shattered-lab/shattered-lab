/*
 * Shattered Lab
 * Content pack "Re-ARranged: Gunner": the Gunner hero class with his subclasses, talents and armor
 * abilities, from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), which is based on ARranged Pixel
 * Dungeon by the same author.
 *
 * The class is a HeroClass constant (GUNNER) and is described to the game by GunnerClass. He fights with the
 * guns of the pack rearranged_guns, so he is offered only while both packs are on (GunnerClass.needsPacks);
 * a gunner run keeps loading and playing with either pack off. The talents that act on guns are in that
 * pack (rearranged/guns/GunTalents).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class RearrangedGunner extends ContentPack {

	public static final String ID = "rearranged_gunner";

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new ItemSprite(GunnerSheet.HG_T1);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//class items, never dropped at random
		out.add(new LibraryCatalog.Section("sec_items")
				.rowOf(GunnerArmor.class, SpareMagazine.class));
		return out;
	}

	@Override
	public ArrayList<PackClass> heroClasses(){
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new GunnerClass(this));
		return out;
	}
}

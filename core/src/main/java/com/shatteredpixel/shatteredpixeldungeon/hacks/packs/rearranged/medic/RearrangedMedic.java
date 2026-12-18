/*
 * Shattered Lab
 * Content pack "Re-ARranged: Medic": the Medic hero class with her gamma ray gun, three subclasses (Savior,
 * Therapist, Medical Officer with her support soldiers and commands), 40 talents and three armor
 * abilities, from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), which is based on ARranged Pixel
 * Dungeon by the same author.
 *
 * The class is a HeroClass constant (MEDIC) and is described to the game by MedicClass. The pack's switch
 * shows or hides it at hero select; a medic run keeps loading and playing with the pack off.
 * Her scalpel comes from the pack warped_melee, her first aid kit from rearranged_extras, her pills from
 * rearranged_books and the bullets of her cannon and mortar from rearranged_guns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class RearrangedMedic extends ContentPack {

	@Override
	public String id(){
		return "rearranged_medic";
	}

	@Override
	public Image icon(){
		return new ItemSprite(MedicSheet.GAMMA_RAY_GUN);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//class items, never dropped at random
		out.add(new LibraryCatalog.Section("sec_items")
				.rowOf(GammaRayGun.class, ShatteredPillbox.class, MedicArmor.class));
		return out;
	}

	@Override
	public ArrayList<PackClass> heroClasses(){
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new MedicClass(this));
		return out;
	}
}

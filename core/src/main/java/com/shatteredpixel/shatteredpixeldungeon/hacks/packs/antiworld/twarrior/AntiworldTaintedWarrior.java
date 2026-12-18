/*
 * Shattered Lab
 * Content pack "Antiworld: tainted warrior": the Tainted Warrior hero class with his kettlebell, subclasses
 * (Weightlifter, Sumo), talents and crown abilities, from Antiworld Pixel Dungeon by artstrnv-code
 * (GPL-3.0-or-later), based on Shattered Pixel Dungeon.
 *
 * The class is a HeroClass constant (TAINTED_WARRIOR) described to the game by TaintedWarriorClass. The
 * pack's switch shows or hides it at hero select; a tainted warrior run keeps loading and playing with the
 * pack off. The fork's unlocks (beating "You" as the Warrior, and the items earned by killing bosses as the
 * Tainted Warrior) are not ported: the pack on means the class is available, and the unlock items are
 * library items.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class AntiworldTaintedWarrior extends ContentPack {

	public static final String ID = "antiworld_tainted_warrior";

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new ItemSprite(TWSheet.KETTLEBELL);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//class items, never dropped at random
		out.add(new LibraryCatalog.Section("sec_items")
				.rowOf(Kettlebell.class, GhostKettlebell.class, BrokenKettlebell.class));
		//the fork's unlock items, earned there by killing bosses as the Tainted Warrior. They are food for any
		//hero: with the items pack on they stand in its room among the other food (AntiworldItems)
		if (!LibraryCatalog.packOn("antiworld_items")) out.add(new LibraryCatalog.Section("sec_unlocks")
				.rowOf(SpoiledAle.class, Wine.class, CursedFreedomShard.class));
		return out;
	}

	@Override
	public ArrayList<PackClass> heroClasses(){
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new TaintedWarriorClass(this));
		return out;
	}
}

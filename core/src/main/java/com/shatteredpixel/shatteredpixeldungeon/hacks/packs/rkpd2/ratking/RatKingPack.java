/*
 * Shattered Lab
 * Content pack "RKPD2: Rat King": the Rat King hero class from Rat King Pixel Dungeon (rkpd2) by Zrp200 (GPLv3),
 * itself inspired by Rat King Dungeon. The Rat King has the mechanics of the first four classes, merged talents
 * that stand for theirs, and one subclass, the King, with the mechanics of all eight of their subclasses.
 *
 * The class is a HeroClass constant (RAT_KING) and is described to the game by RatKingClass. The pack's switch
 * shows or hides him at hero select; a Rat King run keeps loading and playing with the pack off.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class RatKingPack extends ContentPack {

	@Override
	public String id(){
		return "rkpd2_rat_king";
	}

	@Override
	public Image icon(){
		return new ItemSprite(RatKingSheet.ARMOR_RAT_KING);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//the class armor, never dropped at random
		out.add(new LibraryCatalog.Section("sec_items").rowOf(RatKingArmor.class));
		return out;
	}

	@Override
	public ArrayList<PackClass> heroClasses(){
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new RatKingClass(this));
		return out;
	}
}

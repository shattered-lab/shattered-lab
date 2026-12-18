/* Shattered Lab. Adapted from Antiworld Pixel Dungeon by artstrnv-code
 * (GPL-3.0-or-later), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import java.util.ArrayList;

public class AntiworldTaintedRogue extends ContentPack {
	public static final String ID="antiworld_tainted_rogue";
	@Override public String id(){return ID;}
	@Override public Image icon(){return new ItemSprite(RogueArt.FLESH);}
	@Override public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out=new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_items").rowOf(PoundOfFlesh.class,CorruptedLiqueur.class,GlassShard.class,ClothArmorPlus.class));
		return out;
	}
	@Override public ArrayList<PackClass> heroClasses(){
		ArrayList<PackClass> out=new ArrayList<>();out.add(new TaintedRogueClass(this));return out;
	}
}

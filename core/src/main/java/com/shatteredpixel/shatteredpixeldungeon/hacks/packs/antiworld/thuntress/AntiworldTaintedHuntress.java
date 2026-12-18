package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import java.util.ArrayList;

public class AntiworldTaintedHuntress extends ContentPack {
	public static final String ID = "antiworld_tainted_huntress";
	@Override public String id() { return ID; }
	@Override public Image icon() { return new ItemSprite(HuntressSheet.SPORE_BAG, null); }
	@Override public ArrayList<PackClass> heroClasses() {
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new HuntressClass(this));
		return out;
	}
	@Override public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_items").rowOf(SporeBag.class, LightGlove.class, LightFungalGrowths.class, SproutedBag.class)
				.rowOf(Kombucha.class, MushroomMoonshine.class, ImmortalityShard.class));
		return out;
	}
}

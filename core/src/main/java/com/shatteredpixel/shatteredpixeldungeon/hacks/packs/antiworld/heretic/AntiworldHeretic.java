/*
 * Shattered Lab
 * Content pack "Antiworld: heretic": the Heretic, the tainted cleric, with his anarchist's cookbook,
 * subclasses (Beggar, Doomed), talents and crown abilities, from Antiworld Pixel Dungeon by artstrnv-code
 * (GPL-3.0-or-later), based on Shattered Pixel Dungeon.
 *
 * The class is a HeroClass constant (TAINTED_CLERIC) described to the game by HereticClass. The pack's switch
 * shows or hides it at hero select; a heretic run keeps loading and playing with the pack off. The fork's
 * unlocks (beating "You" as the Cleric, and the items earned by killing bosses as the Heretic) are not
 * ported: the pack on means the class is available, and the unlock items are library items.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class AntiworldHeretic extends ContentPack {

	public static final String ID = "antiworld_heretic";

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new ItemSprite(HereticSheet.ANARCHIST_BOOK);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//class items, never dropped at random
		out.add(new LibraryCatalog.Section("sec_items")
				.rowOf(AnarchistCookbook.class, BloodyPage.class));
		//the fork's unlock items, earned there by killing bosses as the Heretic
		out.add(new LibraryCatalog.Section("sec_unlocks")
				.rowOf(HereticCross.class, HereticKnife.class, DarknessShard.class));
		return out;
	}

	@Override
	public ArrayList<PackClass> heroClasses(){
		ArrayList<PackClass> out = new ArrayList<>();
		out.add(new HereticClass(this));
		return out;
	}
}

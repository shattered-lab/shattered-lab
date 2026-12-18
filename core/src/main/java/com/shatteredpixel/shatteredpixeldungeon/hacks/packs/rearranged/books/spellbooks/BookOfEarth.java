/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * BookOfEarth: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Natural armor and barkskin.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;

public class BookOfEarth extends SpellBook {

	{
		image = BooksSheet.BOOK_OF_EARTH;
	}

	private int bark( Hero hero ){
		return Math.round(hero.lvl / 2f);
	}

	@Override
	protected void readEffect( Hero hero ){
		Buff.affect(hero, Earthroot.Armor.class).level(hero.HT);
		Buff.affect(hero, Barkskin.class).set(bark(hero), 1);
	}

	@Override
	protected String effectInfo( Hero hero ){
		return Messages.get(this, "time", hero.HT, bark(hero));
	}
}

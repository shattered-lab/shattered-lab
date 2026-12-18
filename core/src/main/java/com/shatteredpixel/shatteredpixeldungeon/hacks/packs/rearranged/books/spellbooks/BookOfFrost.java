/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * BookOfFrost: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Imbues you with frost: your hits chill.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostImbue;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class BookOfFrost extends SpellBook {

	{
		image = BooksSheet.BOOK_OF_FROST;
	}

	private int turns( Hero hero ){
		return 5 + Math.round(hero.lvl / 2f);
	}

	@Override
	protected void readEffect( Hero hero ){
		Buff.affect(hero, FrostImbue.class, turns(hero));
	}

	@Override
	protected String effectInfo( Hero hero ){
		return Messages.get(this, "time", turns(hero));
	}
}

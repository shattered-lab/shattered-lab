/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * BookOfDisintegration: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * The fork gave the reader a longer weapon reach, which needs a hook in the weapon code. Here the book
 * fires disintegration rays at every enemy in sight within a radius that grows with the hero's level.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class BookOfDisintegration extends SpellBook {

	{
		image = BooksSheet.BOOK_OF_DISINTEGRATION;
	}

	private int radius( Hero hero ){
		return 3 + hero.lvl / 6;
	}

	private int min( Hero hero ){
		return 2 + hero.lvl / 2;
	}

	private int max( Hero hero ){
		return 8 + hero.lvl;
	}

	@Override
	protected void readEffect( Hero hero ){
		Sample.INSTANCE.play(Assets.Sounds.RAY);
		for (Mob m : enemiesInSight(hero, radius(hero))) {
			hero.sprite.parent.add(new Beam.DeathRay(hero.sprite.center(), m.sprite.center()));
			m.damage(Random.NormalIntRange(min(hero), max(hero)), this);
		}
	}

	@Override
	protected String effectInfo( Hero hero ){
		return Messages.get(this, "time", min(hero), max(hero), radius(hero));
	}
}

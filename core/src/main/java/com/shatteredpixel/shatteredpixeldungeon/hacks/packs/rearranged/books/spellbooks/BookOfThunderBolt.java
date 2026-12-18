/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * BookOfThunderBolt: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * The fork imbued the reader with lightning that struck on every hit, which needs a hook in the combat
 * code. Here the book strikes at once: lightning hits every enemy in sight within 4 tiles.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class BookOfThunderBolt extends SpellBook {

	{
		image = BooksSheet.BOOK_OF_THUNDERBOLT;
	}

	private static final int RADIUS = 4;

	private int min( Hero hero ){
		return 3 + hero.lvl / 3;
	}

	private int max( Hero hero ){
		return 6 + hero.lvl * 2 / 3;
	}

	@Override
	protected void readEffect( Hero hero ){
		ArrayList<Mob> targets = enemiesInSight(hero, RADIUS);
		ArrayList<Lightning.Arc> arcs = new ArrayList<>();
		for (Mob m : targets) {
			arcs.add(new Lightning.Arc(hero.sprite.center(), m.sprite.center()));
		}
		if (!arcs.isEmpty()) {
			hero.sprite.parent.addToFront(new Lightning(arcs, null));
		}
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		for (Mob m : targets) {
			m.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
			m.sprite.flash();
			if (!m.isImmune(Electricity.class)) {
				m.damage(Random.NormalIntRange(min(hero), max(hero)), new Electricity());
			}
		}
	}

	@Override
	protected String effectInfo( Hero hero ){
		return Messages.get(this, "time", min(hero), max(hero), RADIUS);
	}
}

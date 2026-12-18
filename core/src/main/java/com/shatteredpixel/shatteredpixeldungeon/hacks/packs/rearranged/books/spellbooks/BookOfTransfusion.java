/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * BookOfTransfusion: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * The fork marked enemies so that the reader healed from later hits, which needs a hook in the combat
 * code. Here the book drains the enemies around the reader at once and heals the reader by a part of
 * the damage dealt.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.text.DecimalFormat;

public class BookOfTransfusion extends SpellBook {

	{
		image = BooksSheet.BOOK_OF_TRANSFUSION;
	}

	private int radius( Hero hero ){
		return 3 + hero.lvl / 5;
	}

	private int min( Hero hero ){
		return 2 + hero.lvl / 3;
	}

	private int max( Hero hero ){
		return 6 + hero.lvl / 2;
	}

	private float leech( Hero hero ){
		return 0.2f + 0.005f * hero.lvl;
	}

	@Override
	protected void readEffect( Hero hero ){
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		int total = 0;
		for (Mob m : enemiesInSight(hero, radius(hero))) {
			hero.sprite.parent.add(new Beam.HealthRay(m.sprite.center(), hero.sprite.center()));
			int dmg = Random.NormalIntRange(min(hero), max(hero));
			total += Math.min(dmg, m.HP + m.shielding());
			m.damage(dmg, this);
		}
		int heal = Math.round(total * leech(hero));
		if (heal > 0 && hero.HP < hero.HT) {
			heal = Math.min(heal, hero.HT - hero.HP);
			hero.HP += heal;
			hero.sprite.emitter().start(Speck.factory(Speck.HEALING), 0.4f, 1);
			hero.sprite.showStatus(CharSprite.POSITIVE, Integer.toString(heal));
		}
	}

	@Override
	protected String effectInfo( Hero hero ){
		return Messages.get(this, "time", min(hero), max(hero), radius(hero),
				new DecimalFormat("#.#").format(100 * leech(hero)));
	}
}

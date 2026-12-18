/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * BookOfCorruption: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Corrupts weakened enemies next to the reader.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.text.DecimalFormat;

public class BookOfCorruption extends SpellBook {

	{
		image = BooksSheet.BOOK_OF_CORRUPTION;
	}

	private float chance( Hero hero ){
		return 0.01f * (10 + hero.lvl / 2f);
	}

	@Override
	protected void readEffect( Hero hero ){
		for (int i : PathFinder.NEIGHBOURS8) {
			int cell = hero.pos + i;
			Char ch = Actor.findChar(cell);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY && ch instanceof Mob && !(ch instanceof NPC)) {
				if (Random.Float() + chance(hero) < (1 - ch.HP / (float)ch.HT)) {
					if (!ch.isImmune(Corruption.class)) {
						Corruption.corruptionHeal(ch);
						AllyBuff.affectAndLoot((Mob)ch, hero, Corruption.class);
					} else {
						Buff.affect(ch, Doom.class);
					}
				}
			}
			CellEmitter.get(cell).burst(ShadowParticle.UP, 6);
		}
		Sample.INSTANCE.play(Assets.Sounds.MIMIC);
	}

	@Override
	protected String effectInfo( Hero hero ){
		return Messages.get(this, "time", new DecimalFormat("#.#").format(100 * chance(hero)));
	}
}

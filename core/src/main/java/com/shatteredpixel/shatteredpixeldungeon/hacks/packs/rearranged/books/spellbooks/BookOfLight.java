/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * BookOfLight: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Lights the level for a long time and blinds everyone in sight.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.audio.Sample;

public class BookOfLight extends SpellBook {

	{
		image = BooksSheet.BOOK_OF_LIGHT;
	}

	private int blind( Hero hero ){
		return 2 + hero.lvl / 6;
	}

	@Override
	protected void readEffect( Hero hero ){
		Buff.affect(hero, Light.class, 50f);
		GameScene.flash(0xFFFFFF);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (!(m instanceof NPC) && Dungeon.level.heroFOV[m.pos]) {
				Buff.affect(m, Blindness.class, blind(hero));
			}
		}
	}

	@Override
	protected String effectInfo( Hero hero ){
		return Messages.get(this, "time", 50, blind(hero));
	}
}

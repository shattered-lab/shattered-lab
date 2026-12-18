/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * BookOfCorrosion: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * A big cloud of corrosive gas on the reader's cell.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.spellbooks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class BookOfCorrosion extends SpellBook {

	{
		image = BooksSheet.BOOK_OF_CORROSION;
	}

	private int strength(){
		return 2 * (2 + Dungeon.scalingDepth() / 5);
	}

	@Override
	protected void readEffect( Hero hero ){
		GameScene.add(Blob.seed(hero.pos, 150, CorrosiveGas.class).setStrength(strength()));
		Sample.INSTANCE.play(Assets.Sounds.GAS);
		if (hero.buff(BlobImmunity.class) == null && hero.buff(PotionOfCleansing.Cleanse.class) == null) {
			GLog.w(Messages.get(this, "warning"));
		}
	}

	@Override
	protected String effectInfo( Hero hero ){
		return Messages.get(this, "time", strength());
	}
}

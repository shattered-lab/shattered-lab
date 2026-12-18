/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * PillOfFrost: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class PillOfFrost extends Pill {

	{
		image = BooksSheet.PILL_FROST;
		dangerous = true;
	}

	@Override
	public void useEffect( Char appliedCh ) {
		super.useEffect(appliedCh);
		GameScene.add(Blob.seed(appliedCh.pos, 5, Freezing.class));
	}
}

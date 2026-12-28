/* Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class SporeCloud extends Blob {
	@Override protected void evolve() {
		super.evolve();
		if (!Party.anyHero(Colony::huntress)) return;
		for (int y = area.top; y < area.bottom; y++) for (int x = area.left; x < area.right; x++) {
			int p = x + y * Dungeon.level.width();
			if (cur[p] > 0) Colony.infect(Actor.findChar(p));
		}
	}

	@Override public void use(BlobEmitter emitter) {
		super.use(emitter);
		emitter.pour(Speck.factory(Speck.BLUE_LIGHT), .2f);
	}

	@Override public String tileDesc() {
		return Messages.get(this, "desc");
	}
}

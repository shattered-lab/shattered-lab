/*
 * Shattered Lab, content pack "Summoning: items".
 * AdrenalineGas: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * The cloud of the brew of rage: whoever breathes it gets adrenaline.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class AdrenalineGas extends Blob {

	@Override
	protected void evolve() {
		//spreads and fades twice as fast as a plain gas
		super.evolve();
		super.evolve();

		for (int i = area.left; i < area.right; i++) {
			for (int j = area.top; j < area.bottom; j++) {
				int cell = i + j * Dungeon.level.width();
				Char ch;
				if (cur[cell] > 0 && (ch = Actor.findChar(cell)) != null) {
					if (!ch.isImmune(this.getClass())) {
						Buff.prolong(ch, Adrenaline.class, 2);
					}
				}
			}
		}
	}

	@Override
	public void use(BlobEmitter emitter) {
		super.use(emitter);
		emitter.pour(Speck.factory(Speck.JET, true), 0.2f);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}

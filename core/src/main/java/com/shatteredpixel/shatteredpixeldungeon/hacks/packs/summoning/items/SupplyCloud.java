/*
 * Shattered Lab, content pack "Summoning: items".
 * SupplyCloud: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * The cloud of the supply station: every turn it heals the hero in it by 1 and feeds a little. Each cell counts down its own time.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class SupplyCloud extends Blob {

	public static final int LIFETIME = 40;

	@Override
	protected void evolve() {
		int w = Dungeon.level.width();
		for (int i = area.left; i < area.right; i++) {
			for (int j = area.top; j < area.bottom; j++) {
				int cell = i + j * w;
				if (cur[cell] > 0) {
					Hero hero = Party.heroAt(cell);
					if (hero != null && hero.isAlive()) {
						if (hero.HP < hero.HT) {
							hero.HP++;
							CellEmitter.get(cell).burst(Speck.factory(Speck.HEALING), 1);
						}
						Hunger hunger = hero.buff(Hunger.class);
						if (hunger != null) hunger.satisfy(4f);
					}
					off[cell] = cur[cell] - 1;
					volume += off[cell];
				} else {
					off[cell] = 0;
				}
			}
		}
	}

	@Override
	public void use(BlobEmitter emitter) {
		super.use(emitter);
		emitter.pour(Speck.factory(Speck.HEALING), 0.6f);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}

/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * HolyWaterPool: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Blessed water left by a shattered vial of holy water; it scalds what stands in it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

public class HolyWaterPool extends Blob {

	@Override
	protected void evolve() {
		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				int cell = i + j*Dungeon.level.width();
				off[cell] = cur[cell] > 0 ? cur[cell] - 1 : 0;

				volume += off[cell];

				if (off[cell] > 0){
					Char ch = Actor.findChar(cell);
					if (ch != null && !ch.isImmune(getClass())){
						int dmg = Random.NormalIntRange(1, 4);
						if (ch.properties().contains(Char.Property.UNDEAD)
								|| ch.properties().contains(Char.Property.DEMONIC)){
							dmg *= 2;
						}
						ch.damage(dmg, this);
					}
				}
			}
		}
	}

	@Override
	public void use(BlobEmitter emitter) {
		super.use(emitter);
		emitter.pour(Speck.factory(Speck.BUBBLE), 0.3f);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}

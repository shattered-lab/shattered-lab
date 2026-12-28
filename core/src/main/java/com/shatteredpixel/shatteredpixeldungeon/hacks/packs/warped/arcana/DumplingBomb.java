/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * DumplingBomb: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class DumplingBomb extends Bomb {

	{
		image = ArcanaSheet.DUMPLING_BOMB;
	}

	@Override
	public boolean explodesDestructively() {
		return false;
	}

	@Override
	public void explode(int cell) {
		if (fuse != null) {
			fuse.snuff();
			this.fuse = null;
		}

		SpatialSound.play(Assets.Sounds.BLAST, cell);

		for (int n : PathFinder.NEIGHBOURS9) {
			int c = cell + n;
			if (c >= 0 && c < Dungeon.level.length()) {
				if (Dungeon.level.heroFOV[c]) {
					CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
				}

				Char ch = Actor.findChar(c);
				if (ch != null && !Party.isHero(ch) && !(ch instanceof NPC)
						&& ch instanceof Mob && !ch.properties().contains(Char.Property.BOSS)
						&& !ch.properties().contains(Char.Property.UNDEAD)) {

					Buff.affect(ch, Drowsy.class);
					ch.sprite.centerEmitter().start(Speck.factory(Speck.NOTE), 0.3f, 5);

					//only a mob at full health is carried off; a wounded one just gets drowsy
					if (ch.HP == ch.HT) {
						int count = 10;
						int pos;
						do {
							pos = Dungeon.level.randomRespawnCell(null);
							if (count-- <= 0) break;
						} while (pos == -1);

						if (pos != -1) {
							ch.pos = pos;
							ch.sprite.place(ch.pos);
							ch.sprite.visible = Dungeon.level.heroFOV[pos];
						} else {
							GLog.w(Messages.get(this, "no_teleport"));
						}
					}
				}
			}
		}
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}

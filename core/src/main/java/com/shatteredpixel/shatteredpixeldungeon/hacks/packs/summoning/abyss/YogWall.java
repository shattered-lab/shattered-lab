/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * YogWall: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/blobs/YogWall.java).
 * Note: the fork's Undertale-linked debuff is omitted; strips positive buffs,
 * inflicts cold fire (FrostBurn) and blocks movement while active.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.FrostBurn;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

import static com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ALLY;

public class YogWall extends Blob {

	{
		//acts before the hero, to ensure terrain is adjusted correctly
		actPriority = HERO_PRIO + 1;
	}

	@Override
	protected void evolve() {
		int cell;

		Level l = Dungeon.level;
		for (int i = area.left; i < area.right; i++) {
			for (int j = area.top; j < area.bottom; j++) {
				cell = i + j * l.width();
				off[cell] = cur[cell] > 0 ? cur[cell] - 1 : 0;

				volume += off[cell];

				l.solid[cell] = off[cell] > 0 || (Terrain.flags[l.map[cell]] & Terrain.SOLID) != 0;

				Char ch = Actor.findChar(cell);
				if (cur[cell] > 0 && ch != null && ch.alignment == ALLY) {
					affectChar(ch);
				}
			}
		}
	}

	@Override
	public void seed(Level level, int cell, int amount) {
		super.seed(level, cell, amount);
		level.solid[cell] = cur[cell] > 0 || (Terrain.flags[level.map[cell]] & Terrain.SOLID) != 0;
	}

	public static void affectChar(Char ch) {
		for (Buff b : ch.buffs()) {
			if (b.type == Buff.buffType.POSITIVE) {
				b.detach();
			}
		}
		Buff.affect(ch, FrostBurn.class).reignite(20f);
	}

	@Override
	public void use(BlobEmitter emitter) {
		super.use(emitter);
		emitter.pour(YogParticle.FACTORY, 0.1f);
	}

	@Override
	public void clear(int cell) {
		super.clear(cell);
		if (cur == null) return;
		Level l = Dungeon.level;
		l.solid[cell] = cur[cell] > 0 || (Terrain.flags[l.map[cell]] & Terrain.SOLID) != 0;
		l.flamable[cell] = cur[cell] > 0 || (Terrain.flags[l.map[cell]] & Terrain.FLAMABLE) != 0;
	}

	@Override
	public void fullyClear() {
		super.fullyClear();
		Dungeon.level.buildFlagMaps();
	}

	@Override
	public void onBuildFlagMaps(Level l) {
		if (volume > 0 && cur != null) {
			for (int i = 0; i < l.length(); i++) {
				onUpdateCellFlags(l, i);
			}
		}
	}

	@Override
	public void onUpdateCellFlags(Level l, int cell) {
		if (volume > 0 && cur != null && cur[cell] > 0) {
			l.solid[cell] = true;
		}
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

	public static class YogParticle extends PixelParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				((YogParticle) emitter.recycle(YogParticle.class)).reset(x, y);
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public YogParticle() {
			super();
			color(0x88CCFF);
			lifespan = 3f;
			speed.set(Random.Float(-0.03f, +0.03f), Random.Float(-4, +4));
		}

		public void reset(float x, float y) {
			revive();
			this.x = x;
			this.y = y;
			left = lifespan;
		}

		@Override
		public void update() {
			super.update();
			size(8);
			am = left * 0.75f / lifespan;
		}
	}
}

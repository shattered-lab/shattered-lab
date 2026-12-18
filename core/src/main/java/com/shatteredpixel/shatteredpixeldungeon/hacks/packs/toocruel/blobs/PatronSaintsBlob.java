// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's saint area (tcpd/actors/blobs/PatronSaintsBlob.kt). A cell keeps two counts: stacks (low 4 bits, at most
// 8) and the souls that died there (high 4 bits, at most 8). An enemy's death adds a stack to its cell and the 8 around
// and a soul to its cell (Patron Saints); Holy Water gives every water cell at least one stack. The area never
// spreads or fades. Enemies standing in it get the Saint Aura buff.
// The fork drew the area cell by cell with an edit of the game's BlobEmitter; here the blob's particle factory finds
// its cell from the position the emitter gives it.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.PatronSaints;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class PatronSaintsBlob extends Blob {

	public static final int STACKS_MASK = 0b00001111;
	public static final int SOULS_MASK = 0b11110000;
	public static final int MAX_STACKS = 8;

	//the two ways to seed the area
	public static final int SEED_SOUL = 0x9870;
	public static final int SEED_BLESS = 0x9871;

	{
		//right after the monsters, so those who stepped in get the aura
		actPriority = MOB_PRIO - 1;
	}

	public static int stacks(int raw){
		return raw & STACKS_MASK;
	}

	public static int souls(int raw){
		return (raw & SOULS_MASK) >> 4;
	}

	private static int encode(int souls, int stacks){
		return (souls << 4) | stacks;
	}

	public int stacksAt(int pos){
		if (cur == null || pos < 0 || pos >= cur.length) return 0;
		return stacks(cur[pos]);
	}

	public int soulsAt(int pos){
		if (cur == null || pos < 0 || pos >= cur.length) return 0;
		return souls(cur[pos]);
	}

	//the fork's evolveUnchanged: the area stays as it is
	@Override
	protected void evolve(){
		int w = Dungeon.level.width();
		for (int i = area.top - 1; i <= area.bottom; i++){
			for (int j = area.left - 1; j <= area.right; j++){
				int cell = j + i * w;
				if (Dungeon.level.insideMap(cell)){
					off[cell] = cur[cell];
					volume += off[cell];
				}
			}
		}

		for (Char ch : Actor.chars()){
			if (ch.pos >= 0 && ch.pos < cur.length && cur[ch.pos] > 0 && ch.alignment != Char.Alignment.ALLY){
				Buff.affect(ch, PatronSaints.class);
			}
		}
	}

	@Override
	public void seed(Level level, int cell, int amount){
		if (!level.insideMap(cell)) return;
		int center = cur == null ? 0 : cur[cell];

		if (amount == SEED_SOUL){
			int stacks = Math.min(MAX_STACKS, stacks(center) + 1);
			int souls = Math.min(MAX_STACKS, souls(center) + 1);
			int diff = encode(souls, stacks) - center;
			if (diff > 0) super.seed(level, cell, diff);

			for (int o : PathFinder.NEIGHBOURS8){
				int pos = cell + o;
				if (!level.insideMap(pos)) continue;
				int n = cur == null ? 0 : cur[pos];
				int nd = Math.min(MAX_STACKS, stacks(n) + 1) - stacks(n);
				if (nd > 0) super.seed(level, pos, nd);
			}
		} else if (amount == SEED_BLESS){
			int diff = Math.max(1, stacks(center)) - stacks(center);
			if (diff > 0) super.seed(level, cell, diff);
		}
	}

	@Override
	public void use(BlobEmitter emitter){
		super.use(emitter);
		emitter.pour(CELLS, 0.1f);
	}

	@Override
	public String tileDesc(){
		return Messages.get(this, "desc");
	}

	//the emitter calls this with a random point of each visible cell of the area: draw that cell
	private static final Emitter.Factory CELLS = new Emitter.Factory(){
		@Override
		public void emit(Emitter emitter, int index, float x, float y){
			if (!(emitter instanceof BlobEmitter) || Dungeon.level == null) return;
			Blob b = Dungeon.level.blobs.get(PatronSaintsBlob.class);
			if (!(b instanceof PatronSaintsBlob) || b.cur == null) return;
			float size = DungeonTilemap.SIZE;
			int w = Dungeon.level.width();
			int cellX = (int) (x / size);
			int cellY = (int) (y / size);
			//a point at the far edge of a cell may round into the next one
			if (!in(b, cellX + cellY * w) && in(b, cellX - 1 + cellY * w)) cellX--;
			if (!in(b, cellX + cellY * w) && in(b, cellX + (cellY - 1) * w)) cellY--;
			int cell = cellX + cellY * w;
			if (!in(b, cell)) return;
			((PatronSaintsBlob) b).emitCell((BlobEmitter) emitter, index, cellX, cellY, cell, size);
		}

		@Override
		public boolean lightMode(){
			return true;
		}

		private boolean in(Blob b, int cell){
			return cell >= 0 && cell < b.cur.length && b.cur[cell] > 0;
		}
	};

	//the fork's emit(): souls circle in the middle of the cell, sparks rise along the edges of the area
	private void emitCell(BlobEmitter emitter, int index, int cellX, int cellY, int cell, float tileSize){
		boolean top = false, bottom = false, left = false, right = false;
		int w = Dungeon.level.width();
		//-width, -1, +1, +width
		int[] n4 = {-w, -1, +1, +w};
		for (int idx = 0; idx < n4.length; idx++){
			int pos = cell + n4[idx];
			int nCur = pos >= 0 && pos < cur.length ? cur[pos] : 0;
			if (nCur == 0){
				switch (idx){
					case 0: top = true; break;
					case 1: left = true; break;
					case 2: right = true; break;
					case 3: bottom = true; break;
				}
			}
		}

		int souls = souls(cur[cell]);
		if (souls > 0){
			float t = Game.timeTotal % (2 * (float) Math.PI);
			int max = (souls == 4 || souls == 8) ? souls + 3 : souls;
			for (int s = 0; s < souls; s++){
				t += 2 * (float) Math.PI / max;
				DamageReductionAreaFx fx = DamageReductionAreaFx.emitOne(emitter, index,
						(cellX + 0.5f + (float) (Math.cos(t) * Math.sin(4 * t)) / 2) * tileSize,
						(cellY + 0.5f + (float) (Math.sin(t) * Math.sin(4 * t)) / 2) * tileSize);
				fx.color(PatronSaints.COLOR);
				fx.acc.set(0f, 0f);
				fx.setSize(3f);
			}
		}

		for (int r = 0; r < 2; r++){
			int k = Random.Int(4);
			float progress = Random.Float(1f);
			float ox = 0f, oy = 0f;
			boolean emit = false;
			if (k == 0 && top){
				ox = progress;
				oy = 0f;
				emit = true;
			} else if (k == 1 && right){
				ox = 1f;
				oy = progress;
				emit = true;
			} else if (k == 2 && bottom){
				ox = 1 - progress;
				oy = 1f;
				emit = true;
			} else if (k == 3 && left){
				ox = 0f;
				oy = 1 - progress;
				emit = true;
			}
			if (emit){
				float shrunkTile = tileSize * 0.9f;
				DamageReductionAreaFx.emitOne(emitter, index, cellX * tileSize + ox * shrunkTile, cellY * tileSize + oy * shrunkTile);
			}
		}
	}

	//the area's sparks
	public static class DamageReductionAreaFx extends FlameParticle {

		public static DamageReductionAreaFx emitOne(Emitter emitter, int index, float x, float y){
			DamageReductionAreaFx fx = (DamageReductionAreaFx) emitter.recycle(DamageReductionAreaFx.class);
			fx.reset(x, y);
			fx.color(0x61780d);
			fx.acc.set(0f, -80f);
			fx.size = 3f;
			return fx;
		}

		public void setSize(float size){
			this.size = size;
		}
	}
}

// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's ExterminationItemLock (tcpd/actors/blobs/ExterminationItemLock.kt), Postpaid Loot: the items of a floor
// (and its mimics and statues, which hold items) are locked away where they lay, shown by a lock drawn in particles.
// The last death of Extermination's marked monsters brings them all back. With Fort Knox the mimics and statues on
// the floor then become a second round of targets. Keys are never locked.
// The fork drew the lock cell by cell with an edit of the game's BlobEmitter; here the blob's particle factory finds
// its cell from the position the emitter gives it (as the saints' area does).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blobs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.Exterminating;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.HoldingHeap;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.mobs.StoredHeapData;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcLevels;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Map;

public class ExterminationItemLock extends Blob {

	private static final String ORIGINAL_HEAPS_IDX = "original_heaps_idx";
	private static final String ORIGINAL_HEAPS_TY = "original_heaps_types";

	//what was locked away, by the cell it lay on (in the order it was locked)
	private final LinkedHashMap<Integer, StoredHeapData> originalHeaps = new LinkedHashMap<>();

	//the fork's evolveUnchanged: the lock stays as it is. Never on boss floors, floor 26 or branches.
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
		if (TooCruel.isSpecial()) unlockAll(Dungeon.level);
	}

	@Override
	public String tileDesc(){
		return Messages.get(this, "desc");
	}

	@Override
	public void use(BlobEmitter emitter){
		super.use(emitter);
		emitter.pour(CELLS, 0.1f);
	}

	public Map<Integer, StoredHeapData> lockedItems(){
		return originalHeaps;
	}

	//everything comes back; false when Fort Knox starts the second round
	public boolean unlockAll(Level level){
		if (volume <= 0) return true;

		ArrayList<Map.Entry<Integer, StoredHeapData>> all = new ArrayList<>(originalHeaps.entrySet());
		originalHeaps.clear();
		for (Map.Entry<Integer, StoredHeapData> e : all) e.getValue().restoreAtPos(level, e.getKey(), true);
		fullyClear(level);

		if (TooCruel.on(Tc.MIMICS_ALL)){
			int added = 0;
			for (Mob mob : level.mobs.toArray(new Mob[0])){
				//not the hero's own (a golem statue)
				if ((mob instanceof Mimic || mob instanceof Statue) && mob.alignment != Char.Alignment.ALLY){
					Buff.affect(mob, Exterminating.class);
					if (level == Dungeon.level) Exterminating.reveal(mob);
					added++;
				}
			}
			if (added > 0){
				//only told and shown on the level the hero is on
				if (level == Dungeon.level){
					GLog.w(Messages.get(Tc.class, "extermination_second_round", added));
					Sample.INSTANCE.play(Assets.Sounds.DEGRADE, 0.5f, 1.5f);
					if (Dungeon.hero() != null){
						Dungeon.observe();
						GameScene.updateFog();
						Party.forEach(h -> h.checkVisibleMobs());
					}
				}
				return false;
			}
		}
		return true;
	}

	//the game's fullyClear sizes the arrays by the hero's level, which may be another one
	public void fullyClear(Level level){
		volume = 0;
		area.setEmpty();
		cur = new int[level.length()];
		off = new int[level.length()];
	}

	public void transformItems(TcLevels.ItemFn fn){
		for (StoredHeapData h : originalHeaps.values()) h.transformItems(fn);
	}

	private void mark(Level level, int pos){
		if (cur == null || cur[pos] <= 0) seed(level, pos, 1);
	}

	public void lockItem(Level level, Heap heap){
		ArrayList<Item> prot = new ArrayList<>();
		ArrayList<Item> unprot = new ArrayList<>();
		for (Item i : heap.items) (TcLevels.protectedItem(i) ? prot : unprot).add(i);

		if (unprot.isEmpty()) return;
		if (!prot.isEmpty()) heap.items = new LinkedList<>(unprot);

		mark(level, heap.pos);
		int pos = heap.pos;
		originalHeaps.put(pos, StoredHeapData.fromHeap(heap));

		if (!prot.isEmpty()){
			heap.items.clear();
			heap.items.addAll(prot);
			if (heap.sprite != null) heap.sprite.view(heap);
		} else if (level == Dungeon.level){
			heap.destroy();
		} else {
			level.heaps.remove(pos);
		}
	}

	public void lockMimic(Level level, Mimic mimic){
		StoredHeapData stored = StoredHeapData.fromMimic(mimic);
		StoredHeapData prot = stored.separateItems(TcLevels::protectedItem);

		if (!prot.isEmpty()){
			//the mimic stays with the keys
			if (mimic.items != null) mimic.items.clear();
			prot.holderClass = null;
			prot.flatten();
			Buff.affect(mimic, HoldingHeap.class).set(prot);
		}

		//only keys: nothing to lock. The fork returned here after taking the held heaps out of the mimic, and a mimic
		//holding only keys lost them.
		if (stored.isEmpty()) return;

		mark(level, mimic.pos);
		originalHeaps.put(mimic.pos, stored);
		if (prot.isEmpty()) removeMob(level, mimic);
	}

	public void lockStatue(Level level, Statue statue){
		mark(level, statue.pos);
		originalHeaps.put(statue.pos, StoredHeapData.fromStatue(statue));
		removeMob(level, statue);
	}

	private static void removeMob(Level level, Mob mob){
		level.mobs.remove(mob);
		if (level == Dungeon.level){
			Actor.remove(mob);
			if (mob.sprite != null) mob.sprite.killAndErase();
		}
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		int[] pos = new int[originalHeaps.size()];
		ArrayList<StoredHeapData> heaps = new ArrayList<>();
		int i = 0;
		for (Map.Entry<Integer, StoredHeapData> e : originalHeaps.entrySet()){
			pos[i++] = e.getKey();
			heaps.add(e.getValue());
		}
		bundle.put(ORIGINAL_HEAPS_IDX, pos);
		bundle.put(ORIGINAL_HEAPS_TY, heaps);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		originalHeaps.clear();
		if (!bundle.contains(ORIGINAL_HEAPS_IDX)) return;
		int[] pos = bundle.getIntArray(ORIGINAL_HEAPS_IDX);
		Collection<Bundlable> heaps = bundle.getCollection(ORIGINAL_HEAPS_TY);
		int i = 0;
		for (Bundlable b : heaps){
			if (i >= pos.length) break;
			if (b instanceof StoredHeapData) originalHeaps.put(pos[i], (StoredHeapData) b);
			i++;
		}
	}

	// ------------------------------------------------------------------ the lock drawn in particles

	//the fork's BitPaint lock (a shackle over a body with a keyhole), centred on the cell
	private static final int[] DOTS;
	static {
		LinkedHashSet<Integer> c = new LinkedHashSet<>();
		int w = 9;
		for (int x = 2; x <= 6; x++) c.add(x);
		for (int x = 0; x <= 8; x++) c.add(x + 4 * w);
		for (int x = 0; x <= 8; x++) c.add(x + 9 * w);
		for (int y = 2; y <= 4; y++) c.add(1 + y * w);
		for (int y = 2; y <= 4; y++) c.add(7 + y * w);
		for (int y = 5; y <= 8; y++) c.add(y * w);
		for (int y = 5; y <= 8; y++) c.add(8 + y * w);
		for (int y = 6; y <= 7; y++) c.add(4 + y * w);
		DOTS = new int[c.size() * 2];
		int i = 0;
		for (int p : c){
			DOTS[i++] = p % w - 4;
			DOTS[i++] = p / w - 7;
		}
	}

	private static final Emitter.Factory CELLS = new Emitter.Factory(){
		@Override
		public void emit(Emitter emitter, int index, float x, float y){
			if (Dungeon.level == null) return;
			Blob b = Dungeon.level.blobs.get(ExterminationItemLock.class);
			if (b == null || b.cur == null) return;
			float size = DungeonTilemap.SIZE;
			int w = Dungeon.level.width();
			int cellX = (int) (x / size);
			int cellY = (int) (y / size);
			//a point at the far edge of a cell may round into the next one
			if (!in(b, cellX + cellY * w) && in(b, cellX - 1 + cellY * w)) cellX--;
			if (!in(b, cellX + cellY * w) && in(b, cellX + (cellY - 1) * w)) cellY--;
			if (!in(b, cellX + cellY * w)) return;

			int n = DOTS.length / 2;
			int[] idx = new int[n];
			for (int i = 0; i < n; i++) idx[i] = i;
			Random.shuffle(idx);
			for (int i = 0; i < n / 2; i++){
				float dx = DOTS[idx[i] * 2] * 0.1f;
				float dy = DOTS[idx[i] * 2 + 1] * 0.1f;
				((LockParticle) emitter.recycle(LockParticle.class)).reset((cellX + 0.5f + dx) * size, (cellY + 0.5f + dy) * size);
			}
		}

		@Override
		public boolean lightMode(){
			return false;
		}

		private boolean in(Blob b, int cell){
			return cell >= 0 && cell < b.cur.length && b.cur[cell] > 0;
		}
	};

	public static class LockParticle extends PixelParticle.Shrinking {

		public LockParticle(){
			super();
			color(0x15C7EB);
			lifespan = 0.6f;
		}

		public void reset(float x, float y){
			revive();
			this.x = x;
			this.y = y;
			left = lifespan;
			size = 2f;
			angularSpeed = Random.Float() * 360 - 180;
			speed.set(0f);
		}

		@Override
		public void update(){
			super.update();
			float p = left / lifespan;
			am = p > 0.8f ? (1 - p) * 5 : 1f;
		}
	}
}

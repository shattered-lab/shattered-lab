// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's HoldingHeap (tcpd/actors/buffs/HoldingHeap.kt): what a holder (a mimic, a statue, a boxed monster) keeps
// inside it. When the holder dies it all comes out where it stood: monsters come out hunting, with what the holder
// passes on to them (its size, Extermination's mark).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.mobs.StoredHeapData;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcLevels;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Collections;

public class HoldingHeap extends Buff implements TcBuffs.OnDeathEffect {

	private static final String HEAP = "heap";

	private StoredHeapData heap = new StoredHeapData();

	public HoldingHeap set(StoredHeapData heap){
		if (this.heap.isNothing()){
			this.heap = heap;
		} else {
			heap.mergeInto(this.heap);
		}
		return this;
	}

	public StoredHeapData heap(){
		return heap;
	}

	public void transformItems(TcLevels.ItemFn fn){
		heap.transformItems(fn);
	}

	@Override
	public int icon(){
		if (heap.items.isEmpty() && heap.childHeaps.isEmpty()) return BuffIndicator.NONE;
		return BuffIndicator.NOINV;
	}

	@Override
	public String desc(){
		int items = heap.items.size();
		int heaps = heap.childHeaps.size();
		if (items > 0 && heaps > 0) return Messages.get(this, "desc_both", items, heaps);
		if (items > 0) return Messages.get(this, "desc_items", items);
		if (heaps > 0) return Messages.get(this, "desc_heaps", heaps);
		return Messages.get(this, "desc_empty");
	}

	@Override
	public void onDeathProc(){
		if (Dungeon.level == null) return;
		ArrayList<TcBuffs.PersistHeapNesting> effects = new ArrayList<>();
		for (Buff b : target.buffs()){
			if (b instanceof TcBuffs.PersistHeapNesting) effects.add((TcBuffs.PersistHeapNesting) b);
		}
		StoredHeapData h = heap;
		heap = new StoredHeapData();
		h.restoreAtPos(Dungeon.level, target.pos, Collections.singletonList(target), effects, false);
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(HEAP, heap);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		Object h = bundle.get(HEAP);
		if (h instanceof StoredHeapData) heap = (StoredHeapData) h;
	}
}

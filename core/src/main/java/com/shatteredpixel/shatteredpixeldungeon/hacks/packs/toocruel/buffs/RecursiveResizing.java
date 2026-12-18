// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's RecursiveResizing (tcpd/actors/buffs/RecursiveResizing.kt), Recursive Hierarchy: each monster that comes
// out of a nested mimic is a step larger than the mimic it came from, and passes the step on.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.utils.Bundle;

public class RecursiveResizing extends Buff implements TcBuffs.PersistHeapNesting {

	private static final String STEP = "step";

	private float step = 1f;

	public RecursiveResizing set(float step){
		this.step = step;
		return this;
	}

	public float step(){
		return step;
	}

	@Override
	public void applyNestingEffect(Char target){
		Buff.affect(target, Resizing.class).multiply(step);
		Buff.affect(target, RecursiveResizing.class).set(step);
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(STEP, step);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		step = bundle.getFloat(STEP);
	}
}

// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's TargetedResistance (tcpd/actors/buffs/TargetedResistance.kt): the char takes this share of the damage
// of chosen effects (Domain of Hell: burning).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.utils.Bundle;

import java.util.LinkedHashMap;
import java.util.Map;

public class TargetedResistance extends Buff implements TcBuffs.Resistance {

	private static final String CLASSES = "resist_classes";
	private static final String FACTORS = "resist_factors";

	private LinkedHashMap<Class<?>, Float> resists = new LinkedHashMap<>();

	public TargetedResistance set(Class<?> effect, float factor){
		resists.put(effect, factor);
		return this;
	}

	@Override
	public float resist(Class<?> effect){
		for (Map.Entry<Class<?>, Float> e : resists.entrySet()){
			if (e.getKey().isAssignableFrom(effect)) return e.getValue();
		}
		return 1f;
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		Class<?>[] cs = new Class<?>[resists.size()];
		float[] fs = new float[resists.size()];
		int i = 0;
		for (Map.Entry<Class<?>, Float> e : resists.entrySet()){
			cs[i] = e.getKey();
			fs[i] = e.getValue();
			i++;
		}
		bundle.put(CLASSES, cs);
		bundle.put(FACTORS, fs);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		resists.clear();
		if (!bundle.contains(CLASSES)) return;
		Class<?>[] cs = bundle.getClassArray(CLASSES);
		float[] fs = bundle.getFloatArray(FACTORS);
		for (int i = 0; i < cs.length && i < fs.length; i++){
			if (cs[i] != null) resists.put(cs[i], fs[i]);
		}
	}
}

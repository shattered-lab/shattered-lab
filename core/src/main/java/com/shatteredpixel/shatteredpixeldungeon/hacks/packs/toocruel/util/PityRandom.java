// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's PityRandom (tcpd/utils/PityRandom.kt): a chance that grows after each miss and falls back to its base
// after a hit.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util;

import com.watabou.utils.Random;

public class PityRandom {

	public final float baseChance;
	public final float increase;
	public float chance;

	public PityRandom(float baseChance, float increase){
		this.baseChance = baseChance;
		this.increase = increase;
		this.chance = baseChance;
	}

	public boolean roll(){
		if (Random.Float() < chance){
			chance = baseChance;
			return true;
		} else {
			chance += increase;
			return false;
		}
	}
}

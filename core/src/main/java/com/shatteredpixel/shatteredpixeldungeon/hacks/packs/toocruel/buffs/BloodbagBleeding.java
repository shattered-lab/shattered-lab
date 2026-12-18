// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's BloodbagBleeding (tcpd/actors/buffs/BloodbagBleeding.kt): the bleeding Bloodbag gives the hero instead
// of the damage. It is the game's Bleeding, with its texts.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;

public class BloodbagBleeding extends Bleeding {

	public void add(float amount){
		level += amount;
	}

	@Override
	public boolean act(){
		//the Library pauses the run's modifiers
		if (TooCruel.paused()){
			spend(TICK);
			return true;
		}
		return super.act();
	}
}

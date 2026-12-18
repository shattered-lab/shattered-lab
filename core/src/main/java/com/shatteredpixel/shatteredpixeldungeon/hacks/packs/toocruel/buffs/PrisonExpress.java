// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's PrisonExpress buff (tcpd/actors/buffs/PrisonExpress.kt): from floor 2 the hero is taken down to
// floor 6, and the buff ends there.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;

public class PrisonExpress extends TcRush {

	@Override
	public boolean act(){
		if (waits()){
			spend(TICK);
			return true;
		}
		if (Dungeon.depth >= 6){
			detach();
			land();
			return true;
		} else if (Dungeon.depth >= 2 || announcements < MAX_ANNOUNCEMENTS){
			if (!countdown()) return false;
		}
		spend(TICK);
		return true;
	}
}

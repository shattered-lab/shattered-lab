// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's BossRush buff (tcpd/actors/buffs/BossRush.kt): from floor 2 (with Prison Express, from floor 6) and
// after each boss the hero is taken down to the next boss floor; the buff ends on floor 26.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;

public class BossRush extends TcRush {

	@Override
	public boolean act(){
		if (waits()){
			spend(TICK);
			return true;
		}
		if (Dungeon.depth == 26){
			detach();
			return true;
		} else if (Dungeon.depth % 5 == 0 && announcements < MAX_ANNOUNCEMENTS){
			land();
			announcements = MAX_ANNOUNCEMENTS;
		} else if ((Dungeon.depth == 2 && !TooCruel.on(Tc.PRISON_EXPRESS))
				|| (Dungeon.depth % 5 == 1 && Dungeon.depth > 1)
				|| announcements < MAX_ANNOUNCEMENTS){
			if (!countdown()) return false;
		}
		spend(TICK);
		return true;
	}
}

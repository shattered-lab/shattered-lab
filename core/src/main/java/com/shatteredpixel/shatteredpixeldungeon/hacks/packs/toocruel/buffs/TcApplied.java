// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's ModifiersAppliedTracker (tcpd/actors/buffs/ModifiersAppliedTracker.kt): a monster got the modifiers
// of the run once and won't get them again.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;

public class TcApplied extends Buff {

	{
		revivePersists = true;
	}

	@Override
	public boolean attachTo(Char target){
		if (!super.attachTo(target)) return false;
		//Prepared Enemies takes the evasion of snakes; a game doesn't save it, so a loaded one takes it again (the fork
		//lost it on loading)
		if (TooCruel.on(Tc.PREPARED_ENEMIES) && target instanceof Snake) ((Snake) target).defenseSkill = 0;
		return true;
	}
}

// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's InvulnerableUntilSeen (tcpd/actors/buffs/InvulnerableUntilSeen.kt): a boxed monster of Boxed can't be
// harmed by anything until the hero sees it or stands next to it.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;

public class InvulnerableUntilSeen extends Buff implements TcBuffs.Invulnerability {

	@Override
	public boolean act(){
		if (Party.of(this) != null && Dungeon.level != null && target.pos >= 0 && target.pos < Dungeon.level.length()
				&& (Dungeon.level.heroFOV[target.pos] || Dungeon.level.adjacent(target.pos, Party.of(this).pos))){
			detach();
		}
		spend(TICK);
		return true;
	}

	@Override
	public boolean isInvulnerable(Class<?> effect){
		return true;
	}
}

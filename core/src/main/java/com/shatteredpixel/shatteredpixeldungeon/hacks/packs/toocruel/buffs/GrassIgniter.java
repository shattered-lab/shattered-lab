// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's GrassIgniter (tcpd/actors/buffs/GrassIgniter.kt), for Domain of Hell: on the hero, it sets every grass
// cell of the floor on fire, each turn. The Library and the Blackjack shop are left alone.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.BlackjackShopLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level.DomainOfHell;

public class GrassIgniter extends Buff {

	{
		//kept when the hero comes back to life (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	@Override
	public boolean act(){
		if (Dungeon.level != null && !TooCruel.paused() && !(Dungeon.level instanceof BlackjackShopLevel)){
			DomainOfHell.igniteAllGrass(Dungeon.level);
		}
		spend(TICK);
		return true;
	}
}

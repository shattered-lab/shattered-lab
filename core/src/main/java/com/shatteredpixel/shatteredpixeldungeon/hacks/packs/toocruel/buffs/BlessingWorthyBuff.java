// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's BlessingWorthyBuff (tcpd/actors/buffs/BlessingWorthyBuff.kt): when a boss dies the hero heals in
// full, loses every debuff and is blessed for 100 turns; Safety Buffer gets its charges back and hits as hard as
// the next region asks.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;

public class BlessingWorthyBuff extends Buff implements TcBuffs.OnBossSlain {

	{
		//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	public static final float BLESS = 100f;

	@Override
	public void onBossSlain(){
		if (!(target instanceof Hero)) return;
		Hero hero = (Hero) target;
		PotionOfHealing.heal(hero);
		PotionOfCleansing.cleanse(hero);

		Buff.prolong(hero, Bless.class, BLESS);

		if (TooCruel.on(Tc.SAFETY_BUFFER)){
			//the fork's scalingChapter(): scaling depth / 5
			Buff.affect(hero, SafetyBuffer.class).refresh().set(SafetyBuffer.SMITE_DAMAGE * (Dungeon.scalingDepth() / 5 + 1));
		}
	}
}

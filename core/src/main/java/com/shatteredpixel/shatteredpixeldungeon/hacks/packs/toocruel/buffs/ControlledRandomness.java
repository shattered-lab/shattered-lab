// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's ControlledRandomness (tcpd/actors/buffs/ControlledRandomness.kt), Unstable Accessories: each hit the
// hero takes has a chance (5%, +5% after each hit that didn't do it) to transmute the equipped ring, misc item and
// artifact.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcItems;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class ControlledRandomness extends Buff implements TcBuffs.DefenseProc {

	{
		//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	public static final float CHANCE_BASE = 0.05f;
	public static final float CHANCE_INCREMENT = 0.05f;

	private float rerollChance = CHANCE_BASE;

	@Override
	public boolean attachTo(Char target){
		if (!(target instanceof Hero)) return false;
		return super.attachTo(target);
	}

	@Override
	public void defenseProc(Char enemy, int damage){
		if (Random.Float() < rerollChance){
			rerollChance = CHANCE_BASE;
			Hero hero = (Hero) target;
			if (hero.belongings.ring() != null) TcItems.transmuteInventoryItem(hero.belongings.ring(), hero);
			if (hero.belongings.misc() != null) TcItems.transmuteInventoryItem(hero.belongings.misc(), hero);
			if (hero.belongings.artifact() != null) TcItems.transmuteInventoryItem(hero.belongings.artifact(), hero);
		} else {
			rerollChance += CHANCE_INCREMENT;
		}
	}

	public float chance(){
		return rerollChance;
	}

	private static final String REROLL_CHANCE = "reroll_chance";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(REROLL_CHANCE, rerollChance);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		rerollChance = bundle.getFloat(REROLL_CHANCE);
	}
}

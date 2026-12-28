/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * TombDrops: the run-wide drop counters Magic Ling Pixel Dungeon (LingASDJ, GPLv3) keeps in
 * Dungeon.LimitedDrops for its tomb monsters (WORM_HP, NSR), plus one for the undead horseman's haste
 * potion. The fork's own counter for that potion was reset with every horseman, which made the drop
 * certain; its comments say the first drop is certain and each one after is 3 times rarer, so here that
 * holds over the whole run. A hidden buff on the hero keeps the counters with the run.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class TombDrops extends Buff {

	{
		revivePersists = true;
	}

	//healing potions from tomb worms and bone fiends (the fork's WORM_HP, at most 7)
	public int wormHealing;
	//gear from undead scouts (the fork's NSR, at most 3)
	public int scoutGear;
	//haste potions from undead horsemen
	public int cavalryHaste;

	public static TombDrops get(){
		if (Party.keeper() == null) return new TombDrops();
		return Buff.affect( Party.keeper(), TombDrops.class );
	}

	@Override
	public int icon() {
		return BuffIndicator.NONE;
	}

	private static final String WORM_HP = "worm_hp";
	private static final String SCOUT = "scout_gear";
	private static final String HASTE = "cavalry_haste";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( WORM_HP, wormHealing );
		bundle.put( SCOUT, scoutGear );
		bundle.put( HASTE, cavalryHaste );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		wormHealing = bundle.getInt( WORM_HP );
		scoutGear = bundle.getInt( SCOUT );
		cavalryHaste = bundle.getInt( HASTE );
	}
}

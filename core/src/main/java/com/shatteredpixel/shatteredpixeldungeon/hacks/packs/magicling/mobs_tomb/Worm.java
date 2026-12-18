/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * Worm: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * A slow tomb worm whose layered hide thickens with every blow it takes: each hit adds 0-6 to its armor
 * (and to its bite), up to 48. Its healing potion gets rarer with each one tomb worms and bone fiends
 * have dropped in the run, and stops after 7 (the fork's WORM_HP counter, kept in TombDrops).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Worm extends TombMob {

	{
		spriteClass = TombSprites.WormSprite.class;

		HP = HT = 55;
		defenseSkill = 10;
		EXP = 8;
		maxLvl = 16;
		baseSpeed = 0.5f;

		loot = PotionOfHealing.class;
		lootChance = 0.2f;
	}

	public static final int BASE_MAX_DEF = 12;
	public static final int MAX_TOTAL_DEF = 48;

	private int stackedDR = 0;

	public int stackedDR(){
		return stackedDR;
	}

	public int maxDefense(){
		return Math.min( BASE_MAX_DEF + stackedDR, MAX_TOTAL_DEF );
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		stackedDR = Math.min( stackedDR + Random.NormalIntRange( 0, 6 ), MAX_TOTAL_DEF - BASE_MAX_DEF );
		return super.defenseProc( enemy, damage );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, maxDefense() );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, maxDefense() );
	}

	@Override
	public int attackSkill( Char target ) {
		return 22;
	}

	@Override
	public float lootChance() {
		return super.lootChance() * ((7f - TombDrops.get().wormHealing) / 7f);
	}

	@Override
	public Item createLoot() {
		TombDrops.get().wormHealing++;
		return super.createLoot();
	}

	@Override
	public String description() {
		return Messages.get( this, "desc", stackedDR );
	}

	private static final String STACKDR = "stackdr";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STACKDR, stackedDR );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		stackedDR = bundle.getInt( STACKDR );
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * SmallSkeletonDemon: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * A bone shard knocked off a bone fiend. It falls apart by itself: every turn, every hit it lands and every
 * hit it takes cost it 2% of its maximum health, and at 1 it bleeds out. No experience, no loot.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.utils.Random;

public class SmallSkeletonDemon extends TombMob {

	{
		spriteClass = TombSprites.SmallSkeletonDemonSprite.class;

		HP = HT = 50;
		defenseSkill = 15;
		EXP = 0;
		maxLvl = -1;

		properties.add( Property.UNDEAD );
	}

	@Override
	protected boolean act() {
		if (HT == 1) Buff.affect( this, Bleeding.class ).set( 2f );
		crumble();
		return super.act();
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		crumble();
		return super.attackProc( enemy, damage );
	}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage( dmg, src );
		crumble();
	}

	private void crumble(){
		HT = Math.max( 1, HT - Math.max( 1, (int)(HT * 0.02f) ) );
		if (HP > HT) HP = HT;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 4, 18 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 15;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 2 );
	}
}

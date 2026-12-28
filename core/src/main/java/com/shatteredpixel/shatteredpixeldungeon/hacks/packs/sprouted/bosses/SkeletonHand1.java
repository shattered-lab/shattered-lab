/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/SkeletonHand1.java): the Skeleton King's burning hand. Half of its hits on the hero set the
 * hero on fire and send the hand away until the fire is out. Fire does not hurt it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.watabou.utils.Random;

public class SkeletonHand1 extends Mob {

	{
		spriteClass = BossSprites.SkeletonHand.class;

		HP = HT = 200;
		defenseSkill = 30;

		EXP = 10;
		maxLvl = 20;

		flying = true;

		loot = PotionOfLiquidFlame.class;
		lootChance = 0.1f;

		immunities.add( Burning.class );
		immunities.add( Fire.class );
		immunities.add( WandOfFireblast.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 30 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 15 );
	}

	//the hero's state that sends the hand away until it ends
	protected boolean marked( Char enemy ) {
		return enemy.buff( Burning.class ) != null;
	}

	protected void mark( Char enemy ) {
		Buff.affect( enemy, Burning.class ).reignite( enemy );
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		if (state == FLEEING && buff( Terror.class ) == null && enemy != null
				&& enemySeen && !marked( enemy )) {
			state = HUNTING;
		}
		return result;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 2 ) == 0) {
			if (Party.isHero(enemy)) {
				mark( enemy );
				state = FLEEING;
			}
		}
		return damage;
	}
}

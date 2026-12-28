/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/SkeletonKing.java): a flying giant skull. Half of its hits on the hero weaken the hero for
 * 40 turns and send the skull away until the weakness is gone. Fire does not hurt it. Drops boss gold and
 * the adamantite weapon, and now and then a potion of liquid flame.
 * Port note: Weakness is 4.0.2's (the hero deals a third less damage); its 40 turns are the fork's.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.watabou.utils.Random;

public class SkeletonKing extends LairKing {

	//Weakness.duration() of the fork
	public static final float WEAKNESS = 40f;

	{
		spriteClass = BossSprites.SkeletonKing.class;

		HP = HT = 550;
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
		return Random.NormalIntRange( 20, 40 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 25 );
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		if (state == FLEEING && buff( Terror.class ) == null && enemy != null
				&& enemySeen && enemy.buff( Weakness.class ) == null) {
			state = HUNTING;
		}
		return result;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 2 ) == 0) {
			if (Party.isHero(enemy)) {
				Buff.prolong( enemy, Weakness.class, WEAKNESS );
				state = FLEEING;
			}
		}
		return damage;
	}

	@Override
	protected void dropRewards() {
		dropGold();
		drop( new AdamantWeapon() );
	}
}

/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/ThiefKing.java, and ThiefKingSprite for the darts): the king of all dungeon thieves. He
 * floats, and throws darts when his enemy is not next to him: each throw has a 10% chance to slow for 5 turns
 * and a 10% chance to poison. He resists lightning. Drops the adamantite ring and boss gold, and a third of
 * the time a scroll.
 * Port note: the fork rolled the slow and the poison in the sprite, so only for throws the hero saw; here
 * every throw rolls them.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

public class ThiefKing extends LairKing {

	{
		spriteClass = BossSprites.ThiefKing.class;

		HP = HT = 500;
		defenseSkill = 28;

		EXP = 16;
		maxLvl = 14;

		flying = true;

		loot = Generator.Category.SCROLL;
		lootChance = 0.33f;

		properties.add( Property.ELECTRIC );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 70 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 14 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (!Dungeon.level.adjacent( pos, enemy.pos )) {
			if (Random.Int( 10 ) == 0) {
				Buff.affect( enemy, Slow.class, Slow.DURATION / 2 );
			}
			if (Random.Int( 10 ) == 0) {
				Buff.affect( enemy, Poison.class ).set( Random.Int( 7, 9 ) );
			}
		}
		return super.doAttack( enemy );
	}

	@Override
	protected void dropRewards() {
		drop( new AdamantRing() );
		dropGold();
	}
}

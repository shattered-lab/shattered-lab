/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * GnollThrower: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

//A gnoll that throws stones from a distance
public class GnollThrower extends Gnoll {

	{
		spriteClass = GoldSprites.GnollThrowerSprite.class;
		viewDistance = 4;

		HP = HT = 30;
		defenseSkill = 10;

		EXP = 5;
		maxLvl = 12;

		loot = Random.oneOf( Generator.Category.FOOD, Generator.Category.STONE );
		lootChance = 0.4f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 14 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy )
				|| new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 1, 5 );
	}
}

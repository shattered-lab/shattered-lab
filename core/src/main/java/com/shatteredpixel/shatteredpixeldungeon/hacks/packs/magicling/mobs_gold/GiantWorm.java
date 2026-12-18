/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * GiantWorm: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;

//Its bites tear wounds open and heal it; what it cannot hold becomes a shield
public class GiantWorm extends Mob {

	{
		spriteClass = GoldSprites.GiantWormSprite.class;

		HP = HT = 12;
		defenseSkill = 1;

		EXP = 1;
		maxLvl = 5;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 5 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 8;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		int steal = Random.Int( 1, 3 );
		int healed = GoldUtil.heal( this, steal );
		if (healed < steal && damage > 0) {
			Buff.affect( this, Barrier.class ).setShield( damage );
		}
		return damage;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 0, 2 );
	}
}

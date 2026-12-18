/*
 * Shattered Lab, content pack "Warped: monsters II".
 * SlimeRed: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (it came there from Unleashed Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;

public class SlimeRed extends Mob {

	{
		spriteClass = BSprites.SlimeRed.class;

		HP = HT = 15;
		defenseSkill = 5;

		EXP = 5;
		maxLvl = 11;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 3, 6 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 11;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 4 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 3 ) == 0) {
			Buff.affect( enemy, Poison.class ).set( Random.NormalIntRange( 1, 3 ) );
		}
		return damage;
	}
}

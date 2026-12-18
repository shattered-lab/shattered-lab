/*
 * Shattered Lab, content pack "Warped: monsters II".
 * SlimeBrown: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (it came there from Unleashed Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;

public class SlimeBrown extends Mob {

	{
		spriteClass = BSprites.SlimeBrown.class;

		HP = HT = 14;
		defenseSkill = 4;

		EXP = 3;
		maxLvl = 10;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 3, 6 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 10;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 3 );
	}
}

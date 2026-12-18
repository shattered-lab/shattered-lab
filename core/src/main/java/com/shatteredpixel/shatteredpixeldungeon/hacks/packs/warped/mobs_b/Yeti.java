/*
 * Shattered Lab, content pack "Warped: monsters II".
 * Yeti: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (it came there from Unleashed Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;

//built for the cold: nothing freezes or stuns it
public class Yeti extends Mob {

	{
		spriteClass = BSprites.Yeti.class;

		HP = HT = 120;
		defenseSkill = 30;

		EXP = 10;
		maxLvl = 32;

		immunities.add( Paralysis.class );
		immunities.add( Frost.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 45 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 34;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 20 );
	}
}

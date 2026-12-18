/*
 * Shattered Lab, content pack "Warped: monsters II".
 * Zombie: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (it came there from Unleashed Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;

public class Zombie extends Mob {

	{
		spriteClass = BSprites.Zombie.class;

		HP = HT = 22;
		defenseSkill = 9;

		EXP = 5;
		maxLvl = 12;

		properties.add( Property.UNDEAD );
		properties.add( Property.DEMONIC );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 3, 8 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 14;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 4 );
	}
}

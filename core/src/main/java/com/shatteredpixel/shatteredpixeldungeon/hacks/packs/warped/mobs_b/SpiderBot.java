/*
 * Shattered Lab, content pack "Warped: monsters II".
 * SpiderBot: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (it came there from Unleashed Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;

public class SpiderBot extends Mob {

	{
		spriteClass = BSprites.SpiderBot.class;

		HP = HT = 60;
		defenseSkill = 12;
		viewDistance = Light.DISTANCE;

		EXP = 10;
		maxLvl = 20;

		properties.add( Property.INORGANIC );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 12, 16 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}
}

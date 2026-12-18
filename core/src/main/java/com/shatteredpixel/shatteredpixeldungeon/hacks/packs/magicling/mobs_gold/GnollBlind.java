/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * GnollBlind: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.watabou.utils.Random;

//An old gnoll that can hardly see: easy to sneak up on
public class GnollBlind extends Gnoll {

	{
		spriteClass = GoldSprites.GnollBlindSprite.class;
		viewDistance = 2;

		HP = HT = 14;
		defenseSkill = 5;

		EXP = 1;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 5 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		if (Dungeon.depth == 1) {
			return 0;
		}
		return super.drRoll() + Random.NormalIntRange( 0, 2 );
	}
}

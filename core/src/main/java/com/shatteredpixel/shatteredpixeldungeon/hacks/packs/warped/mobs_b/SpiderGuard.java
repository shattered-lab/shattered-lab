/*
 * Shattered Lab, content pack "Warped: monsters II".
 * SpiderGuard: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (the spider family came to it from Remixed Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.watabou.utils.Random;

public class SpiderGuard extends Mob {

	{
		spriteClass = BSprites.SpiderServant.class;

		HP = HT = 35;
		defenseSkill = 15;

		baseSpeed = 1.2f;

		EXP = 4;
		maxLvl = 10;

		loot = MysteryMeat.class;
		lootChance = 0.067f / 4f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 14 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 17;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 7 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 10 ) == 0) {
			Buff.prolong( enemy, Paralysis.class, 3f );
		}
		return damage;
	}
}

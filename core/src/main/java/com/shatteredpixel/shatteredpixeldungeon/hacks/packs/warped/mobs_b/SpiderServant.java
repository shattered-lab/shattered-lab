/*
 * Shattered Lab, content pack "Warped: monsters II".
 * SpiderServant: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (the spider family came to it from Remixed Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.watabou.utils.Random;

public class SpiderServant extends Mob {

	//how many of the brood eggs and nests may keep alive at once
	public static final int POPULATION_CAP = 6;

	{
		spriteClass = BSprites.SpiderServant.class;

		HP = HT = 25;
		defenseSkill = 5;

		baseSpeed = 1.1f;

		EXP = 2;
		maxLvl = 9;

		loot = MysteryMeat.class;
		lootChance = 0.03f / 4f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 4, 6 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 11;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 5 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 4 ) == 0) {
			Buff.affect( enemy, Poison.class ).set( Random.NormalIntRange( 2, 3 ) );
		}
		return damage;
	}

	//hostile brood on the floor, used by SpiderEgg and SpiderNest to respect the cap
	public static int population() {
		int n = 0;
		for (Mob m : Dungeon.level.mobs) {
			if (m.alignment != Alignment.ALLY
					&& (m instanceof SpiderServant || m instanceof SpiderGuard || m instanceof SpiderExploding)) {
				n++;
			}
		}
		return n;
	}
}

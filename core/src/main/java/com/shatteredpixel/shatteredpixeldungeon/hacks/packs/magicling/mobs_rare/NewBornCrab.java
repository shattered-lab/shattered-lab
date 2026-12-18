/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * NewBornCrab: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.watabou.utils.Random;

//rare variant of the sewer crab: a young one with a soft shell, faster than the grown crabs
public class NewBornCrab extends Mob {

	{
		spriteClass = RareSprites.NewBornCrabSprite.class;

		HP = HT = 12;
		defenseSkill = 6;
		baseSpeed = 2.5f;

		EXP = 4;
		maxLvl = 9;

		loot = MysteryMeat.class;
		lootChance = 1f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 7 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 3 );
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * FlowerSlime: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.watabou.utils.Random;

//A sticky jungle slime covered in plants, sometimes carrying seeds
public class FlowerSlime extends Mob {

	{
		spriteClass = NormalSprites.FlowerSlimeSprite.class;

		HP = HT = Random.NormalIntRange( 5, 8 );
		defenseSkill = 2;

		maxLvl = 5;

		loot = Generator.Category.SEED;
		lootChance = 0.09f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 5 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 7;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 0, 1 );
	}
}

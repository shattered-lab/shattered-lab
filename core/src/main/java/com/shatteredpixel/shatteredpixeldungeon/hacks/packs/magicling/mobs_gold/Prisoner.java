/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * Prisoner: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.Random;

//A big prisoner out of his cell: a plain brawler that may carry seeds
public class Prisoner extends Mob {

	{
		spriteClass = GoldSprites.PrisonerSprite.class;

		HP = HT = 80;
		defenseSkill = 0;

		EXP = 5;
		maxLvl = 12;

		loot = Random.oneOf( Generator.Category.SEED, Generator.Category.STONE );
		lootChance = 0.4f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 12 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 15;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 1, 4 );
	}

	@Override
	public Item createLoot() {
		Item drop = super.createLoot();
		if (drop instanceof Plant.Seed) {
			//one or two seeds
			drop.quantity( (int) (1f / Random.Float( 0.4f, 1f )) );
		}
		return drop;
	}
}

/*
 * Shattered Lab, content pack "Summoning: monsters".
 * Dog: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.watabou.utils.Random;

//A small, very fast dog that bites
public class Dog extends Mob {

	{
		spriteClass = SummoningMobSprites.DogSprite.class;

		HP = HT = 10;
		defenseSkill = 8;
		baseSpeed = 2f;

		EXP = 2;
		maxLvl = 6;

		loot = Generator.Category.SEED;
		lootChance = 0.1f;

		immunities.add( ChampionEnemy.Blazing.class );
		immunities.add( ChampionEnemy.Blessed.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 5 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 2 );
	}
}

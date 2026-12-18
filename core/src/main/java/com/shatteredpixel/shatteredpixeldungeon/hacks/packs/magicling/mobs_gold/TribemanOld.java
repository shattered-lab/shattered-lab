/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * TribemanOld: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.watabou.utils.Random;

//"Jackal Bandit": a slow, hard-hitting bruiser with a glaive. Its hits make you bleed.
public class TribemanOld extends Mob {

	{
		spriteClass = GoldSprites.TribemanOldSprite.class;

		HP = HT = 90;
		defenseSkill = 18;

		EXP = 11;
		maxLvl = 21;

		loot = Generator.Category.POTION;
		lootChance = 0.5f;
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		Dungeon.level.drop( new Gold( Random.Int( 250, 401 ) ), pos ).sprite.drop();
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (damage > 0 && Random.Int( 2 ) == 0) {
			Buff.affect( enemy, Bleeding.class ).set( damage );
		}
		return damage;
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * 2f;
	}

	@Override
	public int damageRoll() {
		//a tier 5 weapon at level 1: 5-48
		return Random.NormalIntRange( 5, 48 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 8, 12 );
	}
}

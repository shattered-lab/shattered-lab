/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * GiantFlowerSlime: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//rare variant of the flower slime (magicling_mobs_normal): bigger, its hits work like the plants it carries,
//and it always drops two seeds
public class GiantFlowerSlime extends Mob {

	{
		spriteClass = RareSprites.GiantFlowerSlimeSprite.class;

		HP = HT = 14;
		defenseSkill = 2;

		EXP = 2;
		maxLvl = 5;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (damage > 0) {
			if (Random.Int( 3 ) == 0) {
				Buff.affect( enemy, Burning.class ).reignite( enemy, 2f );
			} else if (Random.Int( 3 ) == 0) {
				Buff.affect( enemy, Chill.class, 3f );
			} else if (Random.Int( 3 ) == 0) {
				Buff.affect( enemy, Roots.class, 5f );
			} else if (Random.Int( 5 ) == 0) {
				Buff.affect( this, Sungrass.Health.class ).boost( 5 );
			} else {
				//the fork gave itself a swiftthistle time bubble, which only works for the hero
				Buff.affect( this, Haste.class, 5f );
			}
		}
		return damage;
	}

	@Override
	public void rollToDropLoot() {
		super.rollToDropLoot();

		int ofs;
		int attempts = 0;
		do {
			ofs = PathFinder.NEIGHBOURS8[Random.Int( 8 )];
			attempts++;
		} while (Dungeon.level.solid[pos + ofs] && !Dungeon.level.passable[pos + ofs] && attempts < 8);

		int dropPos = (Dungeon.level.solid[pos + ofs] || !Dungeon.level.passable[pos + ofs]) ? pos : pos + ofs;

		Dungeon.level.drop( Generator.randomUsingDefaults( Generator.Category.SEED ), dropPos ).sprite.drop( pos );
		Dungeon.level.drop( Generator.randomUsingDefaults( Generator.Category.SEED ), dropPos ).sprite.drop( pos );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 5 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 8;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 0, 1 );
	}
}

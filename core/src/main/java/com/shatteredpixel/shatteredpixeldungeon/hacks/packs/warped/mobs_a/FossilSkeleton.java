/*
 * Shattered Lab, content pack "Warped: monsters I".
 * FossilSkeleton: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.watabou.utils.Random;

//4.0.2's Skeleton already has the bone explosion; this one hits harder and swings slower
public class FossilSkeleton extends Skeleton {

	{
		spriteClass = MobsASprites.FossilSkeletonSprite.class;

		HP = HT = 25;
		defenseSkill = 9;

		EXP = 5;
		maxLvl = 10;

		properties.add( Property.INORGANIC );
		immunities.add( Grim.class );
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * 1.2f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 12, 25 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 0, 10 );
	}
}

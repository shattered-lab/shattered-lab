/*
 * Shattered Lab, content pack "Warped: monsters II".
 * Oni: ported from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;

//a hulking demon of Warped's fortress (a miniboss: not in the spawn rotation)
public class Oni extends Mob {

	{
		spriteClass = BSprites.Oni.class;
		state = SLEEPING;

		HP = HT = 200 + (Dungeon.depth * 10);
		defenseSkill = 18 + Math.round( Dungeon.depth / 2 );

		EXP = 22;
		maxLvl = 40;

		immunities.add( Amok.class );
		immunities.add( Terror.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 50, 90 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 35;
	}

	@Override
	public float attackDelay() {
		return 1.5f;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 32 );
	}

	@Override
	public float spawningWeight() {
		return 0;
	}
}

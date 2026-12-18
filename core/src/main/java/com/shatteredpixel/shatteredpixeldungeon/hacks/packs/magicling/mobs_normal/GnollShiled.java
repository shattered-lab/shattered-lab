/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * GnollShiled: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//"Gnoll Alchemist Elder": an elite gnoll that stays at range and flings brews with random debuffs.
//The fork's alchemy quest hooks are left out.
public class GnollShiled extends Gnoll {

	{
		spriteClass = NormalSprites.GnollShiledSprite.class;

		HP = HT = Random.Int( 80, 120 );
		defenseSkill = 5;

		EXP = 8;

		state = WANDERING;

		lootChance = 0.3f;
		loot = com.shatteredpixel.shatteredpixeldungeon.items.Gold.class;

		properties.add( Property.MINIBOSS );
	}

	private int combo = 0;

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return !Dungeon.level.adjacent( pos, enemy.pos )
				&& new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		combo++;
		int effect = Random.Int( 4 ) + combo;
		if (effect > 2) {
			switch (Random.Int( 3 )) {
				case 0:
					Buff.affect( enemy, Blindness.class, (float) (effect - 2) );
					break;
				case 1:
					Buff.affect( enemy, Poison.class ).set( Math.max( 1, enemy.HT / 10 ) );
					break;
				default:
					Buff.affect( enemy, Bleeding.class ).set( (float) (effect - 2) );
					break;
			}
		}
		return damage;
	}

	@Override
	protected boolean getCloser( int target ) {
		combo = 0;
		if (state != HUNTING) {
			return super.getCloser( target );
		}
		return enemySeen && getFurther( target );
	}

	private static final String COMBO = "combo";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( COMBO, combo );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		combo = bundle.getInt( COMBO );
	}
}

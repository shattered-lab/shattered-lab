/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * GnollTwilight: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

//A pale gnoll that darts at you with a random effect, then runs away
public class GnollTwilight extends Gnoll {

	{
		spriteClass = GoldSprites.GnollTwilightSprite.class;

		HP = HT = 40;
		defenseSkill = 5;
		viewDistance = 8;

		EXP = 5;
		maxLvl = 15;

		state = WANDERING;

		//at half quantity, see createLoot()
		loot = Generator.Category.MISSILE;
		lootChance = 1f;

		properties.add( Property.MINIBOSS );
	}

	@Override
	public int attackSkill( Char target ) {
		return 16;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy )
				|| new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		switch (Random.Int( 4 )) {
			case 0:
				Buff.affect( enemy, Weakness.class, 5f );
				break;
			case 1:
				Buff.affect( enemy, Roots.class, 5f );
				break;
			case 2:
				Buff.affect( enemy, Blindness.class, 5f );
				break;
			default:
				Buff.affect( enemy, Levitation.class, 5f );
				break;
		}
		Buff.affect( this, Terror.class, 30f );
		Buff.affect( this, Haste.class, 30f );
		return damage;
	}

	@Override
	protected boolean getCloser( int target ) {
		if (state == HUNTING) {
			return enemySeen && getFurther( target );
		} else {
			return super.getCloser( target );
		}
	}

	@Override
	public Item createLoot() {
		Item drop = super.createLoot();
		if (drop instanceof MissileWeapon) {
			//half quantity, rounded up
			drop.quantity( (drop.quantity() + 1) / 2 );
		}
		return drop;
	}
}

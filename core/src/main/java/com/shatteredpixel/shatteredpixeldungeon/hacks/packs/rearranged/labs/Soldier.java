// From Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged and Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

public class Soldier extends Mob {

	{
		spriteClass = SoldierSprite.class;

		HP = HT = 150;
		defenseSkill = 20;
		viewDistance = Light.DISTANCE;

		EXP = 15;
		maxLvl = 30;

		loot = Generator.Category.WEAPON;
		lootChance = 0.1667f; //by default, see rollToDropLoot()
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 40, 50 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 45;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange(5, 20);
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		Ballistica attack = new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE);
		return !Dungeon.level.adjacent( pos, enemy.pos ) && attack.collisionPos == enemy.pos;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );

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
	public float speed() {
		return super.speed()*(5/6f); //5/6 movespeed
	}

	@Override
	public void aggro(Char ch) {
		//cannot be aggroed to something it can't see
		if (ch == null || fieldOfView == null || fieldOfView[ch.pos]) {
			super.aggro(ch);
		}
	}

	@Override
	public void rollToDropLoot() {
		//each drop makes future drops 1/2 as likely
		// so loot chance looks like: 1/6, 1/12, 1/24, 1/48, etc.
		lootChance *= Math.pow(1/2f, RearrangedLabs.drops().weapons);
		super.rollToDropLoot();
	}

	@Override
	public Item createLoot() {
		if (Dungeon.level instanceof LabsBossLevel) {
			return null;
		} else {
			RearrangedLabs.drops().weapons++;
			return super.createLoot();
		}
	}

}

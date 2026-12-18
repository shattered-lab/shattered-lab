/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * RoyalGuard: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//"King's Guard": an elite undead guard that fights with a random tier 4 or 5 melee weapon, and may drop it
public class RoyalGuard extends Mob {

	{
		spriteClass = GoldSprites.RoyalGuardSprite.class;

		HP = HT = 80;
		defenseSkill = 30;

		EXP = 10;
		maxLvl = 21;

		properties.add( Property.UNDEAD );

		loot = Generator.Category.WEP_T4;
		lootChance = 0.2f;
	}

	private MeleeWeapon equipment;

	private static final String EQUIPMENT = "equipment";

	public RoyalGuard() {
		super();
		equipment = randomWeapon();
	}

	private static MeleeWeapon randomWeapon() {
		return (MeleeWeapon) Generator.randomUsingDefaults( Random.oneOf( Generator.Category.WEP_T4, Generator.Category.WEP_T5 ) );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( EQUIPMENT, equipment );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		equipment = (MeleeWeapon) bundle.get( EQUIPMENT );
		if (equipment == null) equipment = randomWeapon();
	}

	@Override
	public String description() {
		return super.description() + "\n\n" + Messages.get( this, "equipment", equipment.name() );
	}

	@Override
	public Item createLoot() {
		int upgrades = Random.Int( 100 ) < 50 ? 0 : (Random.Int( 50 ) < 40 ? 1 : 2);
		return equipment.upgrade( upgrades );
	}

	@Override
	public int damageRoll() {
		return equipment.damageRoll( this );
	}

	@Override
	public int attackSkill( Char target ) {
		return Math.round( 30 * equipment.accuracyFactor( this, target ) );
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * equipment.delayFactor( this );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy ) || equipment.canReach( this, enemy.pos );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 1, 8 ) + equipment.defenseFactor( this );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		return equipment.proc( this, enemy, damage );
	}
}

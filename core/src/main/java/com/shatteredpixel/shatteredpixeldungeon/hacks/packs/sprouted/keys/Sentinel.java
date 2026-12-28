/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/Sentinel.java): the animated statues of the Chasm's bridges. One stands still until it is hurt,
 * then fights with its weapon: a melee weapon of level 0 or more, enchanted, +3. It drops the weapon. Numbers
 * of the fork's depth 33: HP 279, defence 70, accuracy 42 times the weapon's, armour 0 to 33.
 * Port notes:
 * - the weapon comes from the defaults (Generator.randomUsingDefaults), so the statues do not take from the
 *   run's item decks, and it is never cursed (as 4.0.2's statues);
 * - the fork's sentinel on its depth 24 also dropped the halls key of its old Yog fight, which is not here;
 * - it is made on the level with its weapon; one summoned elsewhere arms itself when first needed.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Corrupting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Sentinel extends Mob {

	public static final int DEPTH = FlyingProtector.DEPTH;

	{
		spriteClass = KeySprites.Sentinel.class;

		HP = HT = 15 + DEPTH * 8;
		defenseSkill = 4 + DEPTH * 2;
		EXP = 18;

		state = PASSIVE;

		properties.add( Property.INORGANIC );

		resistances.add( ToxicGas.class );
		resistances.add( Poison.class );
		resistances.add( Grim.class );
		immunities.add( Vampiric.class );
	}

	private Weapon weapon;

	//the fork's constructor: a melee weapon of level 0 or more, identified, enchanted, upgraded three times
	public void createWeapon() {
		Weapon w;
		int tries = 0;
		do {
			w = (Weapon) Generator.randomUsingDefaults( Generator.Category.WEAPON );
		} while ((!(w instanceof MeleeWeapon) || w.level() < 0) && tries++ < 100);
		w.identify( false );
		w.cursed = false;
		w.enchant( Weapon.Enchantment.random() );
		w.upgrade();
		w.upgrade();
		w.upgrade();
		weapon = w;
	}

	public Weapon weapon() {
		if (weapon == null) createWeapon();
		return weapon;
	}

	@Override
	public int damageRoll() {
		return weapon().damageRoll( this );
	}

	@Override
	public int attackSkill( Char target ) {
		return (int) ((9 + DEPTH) * weapon().accuracyFactor( this, target ));
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * weapon().delayFactor( this );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy ) || weapon().canReach( this, enemy.pos );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, DEPTH );
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (state == PASSIVE) {
			state = HUNTING;
		}
		super.damage( dmg, src );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		damage = weapon().proc( this, enemy, damage );
		if (!enemy.isAlive() && Party.isHero(enemy)) {
			Dungeon.fail( this );
			GLog.n( Messages.capitalize( Messages.get( Char.class, "kill", name() ) ) );
		}
		return damage;
	}

	//it does not come to noises
	@Override
	public void beckon( int cell ) {
	}

	@Override
	public void die( Object cause ) {
		//a corrupted copy keeps no weapon of its own to drop
		if (buff( Corrupting.CorruptingTracker.class ) == null) {
			Weapon w = weapon();
			w.identify( false );
			Dungeon.level.drop( w, pos ).sprite.drop();
		}
		super.die( cause );
	}

	@Override
	public boolean reset() {
		state = PASSIVE;
		return true;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public String description() {
		return Messages.get( this, "desc", weapon().name() );
	}

	private static final String WEAPON = "weapon";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (weapon != null) bundle.put( WEAPON, weapon );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		weapon = bundle.contains( WEAPON ) ? (Weapon) bundle.get( WEAPON ) : null;
	}
}

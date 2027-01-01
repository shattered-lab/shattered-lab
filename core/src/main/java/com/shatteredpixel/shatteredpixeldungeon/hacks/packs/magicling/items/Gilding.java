/*
 * Shattered Lab, content pack "Magic Ling: items".
 * Gilding: what the gold-iron hammer of Magic Ling Pixel Dungeon by LingASDJ (GPLv3) forges into a weapon, up to
 * 3 times: damage, accuracy, less strength needed or one more enchantment. A cursed hammer puts its crystal
 * curse on the worn weapon instead. The weapon keeps it in its field "gilding", null for every other weapon.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.curses.Fragile;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Gilding implements Bundlable {

	public static final int MAX = 3;

	public int count, damage, strength;
	public float accuracy;
	public final ArrayList<Weapon.Enchantment> enchantments = new ArrayList<>();
	public Fragile curse;

	public static Gilding of( Weapon weapon ){
		if (weapon.gilding == null) weapon.gilding = new Gilding();
		return weapon.gilding;
	}

	/** KindOfWeapon.min and max */
	public static int damage( KindOfWeapon weapon ){
		Gilding g = weapon instanceof Weapon ? ((Weapon) weapon).gilding : null;
		return g == null ? 0 : g.damage;
	}

	/** One forging with a random effect; a master's hammer knows four more. Gives the line for the log. */
	public static String forge( Weapon weapon, boolean master ){
		Gilding g = of( weapon );
		g.count++;
		int tier = weapon instanceof MeleeWeapon ? ((MeleeWeapon) weapon).tier : weapon instanceof MissileWeapon ? ((MissileWeapon) weapon).tier : 1;
		tier = Math.max( 1, tier );
		switch (Random.Int( master ? 9 : 5 )){
			case 0: return g.damaged( tier );
			case 1: return g.damaged( Math.round( tier * 1.5f ) );
			case 2: return g.sharpened( 0.1f );
			case 3: return g.sharpened( 0.2f );
			case 4: return g.lightened( 1 );
			case 5: return g.damaged( tier * 2 );
			case 6: return g.sharpened( 0.3f );
			case 7: return g.lightened( 2 );
			default:
				Weapon.Enchantment e = Weapon.Enchantment.random();
				g.enchantments.add( e );
				return Messages.get( Gilding.class, "gain_enchant", e.name() );
		}
	}

	private String damaged( int most ){
		int n = Random.IntRange( 1, most );
		damage += n;
		return Messages.get( Gilding.class, "gain_damage", n );
	}

	private String sharpened( float n ){
		accuracy += n;
		return Messages.get( Gilding.class, "gain_accuracy", Math.round( n * 100 ) );
	}

	private String lightened( int n ){
		strength += n;
		return Messages.get( Gilding.class, "gain_strength", n );
	}

	/** Weapon.proc, after the weapon's own enchantment */
	public int proc( Weapon weapon, Char attacker, Char defender, int dmg ){
		if (attacker.buff( MagicImmune.class ) != null) return dmg;
		for (Weapon.Enchantment e : enchantments) if (defender.isAlive()) dmg = e.proc( weapon, attacker, defender, dmg );
		return curse == null ? dmg : curse.proc( weapon, attacker, defender, dmg );
	}

	public boolean has( Class<? extends Weapon.Enchantment> type ){
		for (Weapon.Enchantment e : enchantments) if (e.getClass() == type) return true;
		return false;
	}

	/** Weapon.upgrade: the added enchantments go, and their forgings can be done again. */
	public void upgraded(){
		count = Math.max( 0, count - enchantments.size() );
		enchantments.clear();
	}

	/** PackClasses.weaponInfo */
	public String info(){
		if (count == 0 && curse == null) return "";
		StringBuilder s = new StringBuilder( "\n\n" );
		s.append( Messages.get( Gilding.class, "header", count, MAX ) );
		if (damage > 0) s.append( "\n" ).append( Messages.get( Gilding.class, "damage", damage ) );
		if (accuracy > 0) s.append( "\n" ).append( Messages.get( Gilding.class, "accuracy", Math.round( accuracy * 100 ) ) );
		if (strength > 0) s.append( "\n" ).append( Messages.get( Gilding.class, "strength", strength ) );
		for (Weapon.Enchantment e : enchantments) s.append( "\n" ).append( Messages.get( Gilding.class, "enchant", e.name() ) );
		if (curse != null) s.append( "\n" ).append( Messages.get( Gilding.class, "curse" ) );
		return s.toString();
	}

	private static final String COUNT = "count", DAMAGE = "damage", STRENGTH = "strength", ACCURACY = "accuracy", ENCHANTS = "enchants", CURSE = "curse";

	@Override
	public void storeInBundle( Bundle b ){
		b.put( COUNT, count );
		b.put( DAMAGE, damage );
		b.put( STRENGTH, strength );
		b.put( ACCURACY, accuracy );
		b.put( ENCHANTS, enchantments );
		if (curse != null) b.put( CURSE, curse );
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		count = b.getInt( COUNT );
		damage = b.getInt( DAMAGE );
		strength = b.getInt( STRENGTH );
		accuracy = b.getFloat( ACCURACY );
		enchantments.clear();
		for (Bundlable e : b.getCollection( ENCHANTS )) if (e instanceof Weapon.Enchantment) enchantments.add( (Weapon.Enchantment) e );
		if (b.contains( CURSE )) curse = (Fragile) b.get( CURSE );
	}
}

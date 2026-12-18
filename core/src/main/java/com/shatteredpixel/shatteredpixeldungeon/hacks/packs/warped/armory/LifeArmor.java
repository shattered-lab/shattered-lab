/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * LifeArmor: from Warped Pixel Dungeon (GabriWar, GPLv3). Stores the damage it takes as charge and
 * heals the wearer for it after 20 turns without being hit.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.watabou.utils.Bundle;

public class LifeArmor extends Armor {

	{
		image = ArmorySheet.LIFE_ARMOR;
	}

	public LifeArmor(){
		super(1);
	}

	public int charge = 0;
	public int time = 0;

	private static final String CHARGE = "charge";
	private static final String TIME = "time";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( CHARGE, charge );
		bundle.put( TIME, time );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		charge = bundle.getInt( CHARGE );
		time = bundle.getInt( TIME );
	}

	@Override
	public void activate( Char ch ){
		super.activate( ch );
		Buff.affect( ch, LifeCharge.class );
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ){
		if (super.doUnequip( hero, collect, single )){
			LifeCharge buff = hero.buff( LifeCharge.class );
			if (buff != null) buff.detach();
			charge = 0;
			time = 0;
			return true;
		}
		return false;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ){
		damage = super.proc( attacker, defender, damage );
		charge += damage;
		time = 20;
		return damage;
	}

	public static class LifeCharge extends Buff {

		@Override
		public boolean act(){
			Armor armor = target instanceof Hero ? ((Hero) target).belongings.armor() : null;
			if (!(armor instanceof LifeArmor)){
				detach();
				return true;
			}
			LifeArmor life = (LifeArmor) armor;
			if (life.time > 1){
				life.time--;
			} else if (life.charge > 0){
				int heal = Math.min( target.HT - target.HP, life.charge );
				if (heal > 0){
					target.HP += heal;
					target.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
				}
				life.charge = 0;
			}
			spend( TICK );
			return true;
		}
	}
}

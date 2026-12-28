/*
 * Shattered Lab, content pack "Antiworld: tarot".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The phantom holy tome, from the Hierophant: casts the cleric's spells five times, from the backpack, for
 * any hero. It can't be equipped, upgraded or recharged.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ClericSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndClericSpells;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class PhantomTome extends HolyTome {

	private final PhantomUses uses = new PhantomUses();

	{
		image = TarotSheet.PHANTOM_TOME;
		unique = false;
		charge = 100;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean doEquip( Hero h ){
		return false;
	}

	@Override
	public void activate( Char ch ){
	}

	@Override
	public void charge( Hero target, float amount ){
	}

	@Override
	public void directCharge( float amount ){
	}

	@Override
	public ArrayList<String> actions( Hero h ){
		ArrayList<String> a = super.actions( h );
		a.remove( AC_EQUIP );
		a.remove( AC_UNEQUIP );
		if (!a.contains( AC_CAST )) a.add( AC_CAST );
		return a;
	}

	@Override
	public void execute( Hero h, String action ){
		if (AC_CAST.equals( action )){
			curUser = h;
			curItem = this;
			if (h.belongings.contains( this ) && uses.available() && h.buff( MagicImmune.class ) == null){
				GameScene.show( new WndClericSpells( this, h, false ) );
			}
		} else if (!AC_EQUIP.equals( action ) && !AC_UNEQUIP.equals( action )){
			super.execute( h, action );
		}
	}

	@Override
	public boolean canCast( Hero h, ClericSpell s ){
		return uses.available() && h.belongings.contains( this ) && h.buff( MagicImmune.class ) == null && s.canCast( h );
	}

	@Override
	public void spendCharge( float cost ){
		uses.spend( this, Dungeon.hero() );
	}

	@Override
	public String status(){
		return uses.status();
	}

	@Override
	public void storeInBundle( Bundle b ){
		super.storeInBundle( b );
		uses.store( b );
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		super.restoreFromBundle( b );
		uses.restore( b );
	}
}

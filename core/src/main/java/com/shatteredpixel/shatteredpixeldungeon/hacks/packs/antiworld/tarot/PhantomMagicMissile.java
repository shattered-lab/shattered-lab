/*
 * Shattered Lab, content pack "Antiworld: tarot".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The phantom wand of magic missile, from the reversed Magician: five zaps, no charges, no recharge.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;

public class PhantomMagicMissile extends WandOfMagicMissile {

	private final PhantomUses uses = new PhantomUses();

	{
		image = TarotSheet.PHANTOM_WAND;
		defaultAction = AC_ZAP;
		bones = false;
		levelKnown = true;
		cursedKnown = true;
		curChargeKnown = true;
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
	public void charge( Char owner ){
	}

	@Override
	public void charge( Char owner, float scale ){
	}

	@Override
	public ArrayList<String> actions( Hero h ){
		ArrayList<String> a = super.actions( h );
		if (uses.available() && !a.contains( AC_ZAP )) a.add( AC_ZAP );
		return a;
	}

	@Override
	public void execute( final Hero h, String action ){
		if (!AC_ZAP.equals( action )){
			super.execute( h, action );
			return;
		}
		if (!uses.available()) return;
		GameScene.selectCell( new CellSelector.Listener(){
			@Override
			public void onSelect( Integer c ){
				if (c == null || c == h.pos || !held( h )) return;
				final Ballistica bolt = new Ballistica( h.pos, c, collisionProperties( c ) );
				if (bolt.collisionPos == h.pos) return;
				curUser = h;
				curItem = PhantomMagicMissile.this;
				h.busy();
				h.sprite.zap( bolt.collisionPos );
				fx( bolt, new Callback(){
					@Override
					public void call(){
						curUser = h;
						onZap( bolt );
						uses.spend( PhantomMagicMissile.this, h );
						h.spendAndNext( 1 );
					}
				} );
			}

			@Override
			public String prompt(){
				return Messages.get( Wand.class, "prompt" );
			}
		} );
	}

	//in the backpack, or imbued in the equipped mage's staff, which zaps through its wand (the fork's staff
	//then did nothing at all)
	private boolean held( Hero h ){
		return h.belongings.contains( this ) || (h.belongings.weapon() instanceof MagesStaff
				&& ((MagesStaff) h.belongings.weapon()).wandClass() == PhantomMagicMissile.class);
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

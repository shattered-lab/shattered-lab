/*
 * Shattered Lab, content pack "Magic Ling: items".
 * Expose: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3). Halves armor and evasion, and each layer adds 8% to
 * every damage taken. One layer is lost every 5 turns and with each damage.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Expose extends Buff {

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	private int layers, turns;

	public int layers(){ return layers; }

	public void add( int amount ){ layers += Math.max( 0, amount ); }

	/** CramHooks: factor for the armor and the evasion of a creature. */
	public static float defense( Char ch ){
		return ch.buff( Expose.class ) == null ? 1f : 0.5f;
	}

	/** PackClasses.damageDealt: factor for a damage, which takes a layer with it. */
	public static float damaged( Char ch ){
		Expose e = ch.buff( Expose.class );
		if (e == null) return 1f;
		float factor = 1f + 0.08f * e.layers;
		if (--e.layers <= 0) e.detach();
		return factor;
	}

	@Override
	public boolean act(){
		if (!target.isAlive() || layers <= 0){
			detach();
			return true;
		}
		if (++turns >= 5){
			turns = 0;
			if (--layers <= 0){
				detach();
				return true;
			}
		}
		spend( TICK );
		return true;
	}

	@Override
	public int icon(){ return BuffIndicator.VULNERABLE; }

	@Override
	public void tintIcon( Image icon ){ icon.hardlight( 1f, 0.8f, 0.3f ); }

	@Override
	public String iconTextDisplay(){ return Integer.toString( layers ); }

	@Override
	public String desc(){ return Messages.get( this, "desc", layers, layers * 8 ); }

	private static final String LAYERS = "layers", TURNS = "turns";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( LAYERS, layers );
		bundle.put( TURNS, turns );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		layers = bundle.getInt( LAYERS );
		turns = bundle.getInt( TURNS );
	}
}

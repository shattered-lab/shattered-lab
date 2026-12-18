/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Rat merchant: the shopkeeper of the Rat City shop. It trades as the game's shopkeeper does and fades away
 * instead of vanishing in a puff when it flees.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class RatMerchant extends Shopkeeper {

	{
		spriteClass = RatCitySprites.Merchant.class;
	}

	//the game's flee, with the merchant's fade (the fork's fleeSprite)
	@Override
	public void flee(){
		destroy();

		Notes.remove( landmark() );
		GLog.newLine();
		GLog.n( Messages.get( this, "flee" ) );

		if (sprite != null){
			if (sprite instanceof RatCitySprites.Merchant) ((RatCitySprites.Merchant) sprite).vanish();
			else sprite.killAndErase();
			CellEmitter.get( pos ).burst( ElmoParticle.FACTORY, 6 );
		}
	}

	@Override
	public String chatText(){
		return Messages.get( this, "dialogue" );
	}

	@Override
	public String description(){
		return Messages.get( this, "desc" ) + "\n\n" + chatText();
	}
}

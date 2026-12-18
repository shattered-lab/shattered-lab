/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The cloud of the extract of pain: each turn, everyone inside takes 5 + depth/2 physical damage (armor
 * blocks it) and bleeds.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class PainCloud extends Blob implements Hero.Doom {

	@Override
	protected void evolve(){
		super.evolve();
		for (Char ch : new ArrayList<>( Actor.chars() )){
			if (!ch.isAlive() || ch.pos < 0 || ch.pos >= cur.length || cur[ch.pos] <= 0 || ch.isImmune( getClass() )) continue;
			int damage = Math.max( 0, 5 + Dungeon.scalingDepth() / 2 - ch.drRoll() );
			if (damage > 0) ch.damage( damage, this );
			if (ch.isAlive() && !ch.isImmune( Bleeding.class )) Buff.affect( ch, Bleeding.class ).set( 4 + Dungeon.scalingDepth() / 5 );
		}
	}

	@Override
	public void use( BlobEmitter emitter ){
		super.use( emitter );
		emitter.pour( Speck.factory( Speck.TOXIC ), .4f );
	}

	@Override
	public void onDeath(){
		Dungeon.fail( this );
		GLog.n( Messages.get( this, "ondeath" ) );
	}

	@Override
	public String tileDesc(){
		return Messages.get( this, "desc" );
	}
}

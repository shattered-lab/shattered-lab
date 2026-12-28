/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * IndorGas: the Smith of Indor's short weak clouds (the fork's IndorGas): 1 damage a turn to every creature in them
 * but him; the hot kind only looks like flames.
 * Fork bug fixed: a hero killed by the cloud was not recorded as dead from it (no ranking cause).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class IndorGas extends Blob {

	@Override
	protected void evolve(){
		super.evolve();
		for (int p = 0; p < cur.length; p++){
			if (cur[p] <= 0) continue;
			Char c = Actor.findChar( p );
			if (c != null && !(c instanceof IndorBoss) && c.isAlive() && !c.isImmune( getClass() )){
				c.damage( 1, this );
				if (Party.isHero(c) && !c.isAlive()) Dungeon.fail( this );
			}
		}
	}

	@Override
	public void use( BlobEmitter emitter ){
		super.use( emitter );
		emitter.pour( Speck.factory( Speck.TOXIC ), 0.4f );
	}

	@Override
	public String tileDesc(){
		return Messages.get( this, "desc" );
	}

	public static class Hot extends IndorGas {

		@Override
		public void use( BlobEmitter emitter ){
			super.use( emitter );
			emitter.pour( FlameParticle.FACTORY, 0.4f );
		}
	}
}

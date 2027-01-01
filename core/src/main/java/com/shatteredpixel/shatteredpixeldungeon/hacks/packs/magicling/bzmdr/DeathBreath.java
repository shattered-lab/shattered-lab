/*
 * Shattered Lab, content pack "Magic Ling: BZMDR".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * DeathBreath: the breath of death. One cell of it appears for every 200 health that BZMDR lost. It lasts 200 turns
 * and never spreads; a hero who stands in it gains 5% death damage each turn. Nobody else feels it.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DeathBreath extends Blob {

	//cur holds the turns that a cell has left
	public static final int LIFETIME = 200, GAIN = 5;

	{
		alwaysVisible = true;
	}

	/** One more cell somewhere on the floor; false if there is no room. */
	public static boolean spawnRandom(){
		Level level = Dungeon.level;
		ArrayList<Integer> free = new ArrayList<>();
		for (int c = 0; c < level.length(); c++){
			if (!level.insideMap( c ) || !level.passable[c] || level.pit[c] || level.getTransition( c ) != null || at( c ) || Actor.findChar( c ) != null) continue;
			free.add( c );
		}
		if (free.isEmpty()) return false;
		GameScene.add( Blob.seed( Random.element( free ), LIFETIME, DeathBreath.class ) );
		return true;
	}

	public static boolean at( int cell ){
		return Blob.volumeAt( cell, DeathBreath.class ) > 0;
	}

	public static int count(){
		int n = 0;
		for (int c = 0; c < Dungeon.level.length(); c++) if (at( c )) n++;
		return n;
	}

	public static void clearAll(){
		Blob b = Dungeon.level.blobs.get( DeathBreath.class );
		if (b != null) b.fullyClear();
	}

	@Override
	protected void evolve(){
		int w = Dungeon.level.width();
		area.setEmpty();
		for (int c = 0; c < cur.length; c++){
			off[c] = 0;
			if (cur[c] <= 0) continue;
			Char ch = Actor.findChar( c );
			if (ch instanceof Hero && ch.isAlive()) DeathDamage.add( (Hero) ch, GAIN );
			off[c] = cur[c] - 1;
			if (off[c] > 0){
				volume += off[c];
				area.union( c % w, c / w );
			}
		}
	}

	@Override
	public void use( BlobEmitter emitter ){
		super.use( emitter );
		emitter.pour( ShadowParticle.UP, .3f );
	}

	@Override
	public String tileDesc(){
		return Messages.get( this, "desc" );
	}
}

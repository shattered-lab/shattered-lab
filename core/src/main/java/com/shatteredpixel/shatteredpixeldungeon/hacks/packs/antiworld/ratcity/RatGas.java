/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Rat gas: the cloud of the rat potion. It does not spread and fades by one each turn; an enemy standing in it
 * turns into a rat, as the Ratmogrify armor ability does (the rat turns back after 6 turns, and the gas may
 * catch it again). Rats, bosses, minibosses, allies and the criminal shadow are never changed.
 * The fork adds the gas to the blob immunity list; here a creature under blob immunity is skipped directly,
 * which has the same effect without a line in the game's BlobImmunity.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items.CriminalShadow;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

import java.util.HashSet;

public class RatGas extends Blob {

	@Override
	protected void evolve(){
		for (int p = 0; p < cur.length; p++){
			off[p] = 0;
			if (cur[p] <= 0 || Dungeon.level.solid[p]) continue;
			Char ch = Actor.findChar( p );
			if (ch instanceof Mob && !ch.isImmune( RatGas.class ) && ch.buff( BlobImmunity.class ) == null) transform( (Mob) ch );
			off[p] = cur[p] - 1;
			volume += off[p];
		}
	}

	//the fork's Ratmogrify.transformEnemy: the armor ability's change, for any enemy it may change
	public static boolean transform( Mob ch ){
		if (ch == null || !ch.isAlive() || ch.alignment != Char.Alignment.ENEMY || ch instanceof Rat
				|| ch instanceof Ratmogrify.TransmogRat || ch instanceof CriminalShadow
				|| Char.hasProp( ch, Char.Property.BOSS ) || Char.hasProp( ch, Char.Property.MINIBOSS )) return false;
		Ratmogrify.TransmogRat rat = new Ratmogrify.TransmogRat();
		rat.setup( ch );
		rat.pos = ch.pos;

		//keep the buffs that survive a revival
		HashSet<Buff> persistentBuffs = new HashSet<>();
		for (Buff b : ch.buffs()){
			if (b.revivePersists) persistentBuffs.add( b );
		}

		Actor.remove( ch );
		if (ch.sprite != null) ch.sprite.killAndErase();
		Dungeon.level.mobs.remove( ch );

		for (Buff b : persistentBuffs) ch.add( b );

		GameScene.add( rat );

		if (TargetHealthIndicator.instance != null) TargetHealthIndicator.instance.target( null );
		CellEmitter.get( rat.pos ).burst( Speck.factory( Speck.WOOL ), 4 );
		Sample.INSTANCE.play( Assets.Sounds.PUFF );

		//a buff may have kept the original alive (e.g. a gnoll brute's rage)
		if (!rat.isAlive()){
			rat.die( Ratmogrify.class );
		} else {
			Dungeon.level.occupyCell( rat );
		}
		return true;
	}

	@Override
	public void use( BlobEmitter emitter ){
		super.use( emitter );
		emitter.pour( new Emitter.Factory(){
			@Override
			public void emit( Emitter e, int index, float x, float y ){
				Speck s = (Speck) e.recycle( Speck.class );
				s.reset( index, x, y, Speck.TOXIC );
				s.hardlight( 0x9a7441 );
			}
		}, 0.4f );
	}

	@Override
	public String tileDesc(){
		return Messages.get( this, "desc" );
	}
}

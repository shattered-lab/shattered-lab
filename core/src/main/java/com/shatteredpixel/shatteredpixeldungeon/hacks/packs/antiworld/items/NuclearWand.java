/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Nuclear warhead: a wand that spends all its charges (at least three) to hit every enemy on the floor
 * for 100 + level damage, fills the floor with toxic, paralytic and confusion gas, and leaves the hero at
 * 1 HP. In a staff, melee hits release a random one of the three gases.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

public class NuclearWand extends Wand {

	public static final int MIN_CHARGES = 3;

	{
		image = AntiSheet.NUCLEAR_WAND;
		bones = false;
	}

	public static int damage( int level ){
		return 100 + level;
	}

	@Override
	public int initialCharges(){
		return MIN_CHARGES;
	}

	@Override
	protected int chargesPerCast(){
		return Math.max( MIN_CHARGES, curCharges );
	}

	@Override
	public boolean tryToZap( Hero owner, int target ){
		return super.tryToZap( owner, target ) && curCharges >= MIN_CHARGES;
	}

	@Override
	public void onZap( Ballistica bolt ){
		Hero hero = Dungeon.hero();
		int damage = damage( buffedLvl() );
		//a copy: boss deaths can add or remove actors
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (mob.alignment == Char.Alignment.ENEMY && mob.isAlive()) mob.damage( damage, this );
		}
		ToxicGas toxic = null;
		ParalyticGas paralytic = null;
		ConfusionGas confusion = null;
		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			if (Dungeon.level.solid[cell] || !Dungeon.level.insideMap( cell )) continue;
			toxic = Blob.seed( cell, 6, ToxicGas.class );
			paralytic = Blob.seed( cell, 6, ParalyticGas.class );
			confusion = Blob.seed( cell, 6, ConfusionGas.class );
		}
		if (toxic != null) GameScene.add( toxic );
		if (paralytic != null) GameScene.add( paralytic );
		if (confusion != null) GameScene.add( confusion );
		if (hero.isAlive()) hero.HP = 1;
	}

	@Override
	public void wandUsed(){
		//the cursed zap path takes one charge: a cursed warhead still empties
		if (cursed) curCharges = 1;
		partialCharge = 0;
		super.wandUsed();
	}

	@Override
	public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ){
		switch (Random.Int( 3 )){
			case 0: GameScene.add( Blob.seed( defender.pos, 12, ToxicGas.class ) ); break;
			case 1: GameScene.add( Blob.seed( defender.pos, 12, ParalyticGas.class ) ); break;
			default: GameScene.add( Blob.seed( defender.pos, 12, ConfusionGas.class ) );
		}
	}

	@Override
	public String statsDesc(){
		return Messages.get( this, "stats_desc", damage( levelKnown ? buffedLvl() : 0 ) );
	}

	@Override
	public String upgradeStat1( int level ){
		return Integer.toString( damage( level ) );
	}
}

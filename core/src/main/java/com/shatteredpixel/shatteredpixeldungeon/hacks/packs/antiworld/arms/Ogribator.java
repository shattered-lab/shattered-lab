/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The ogribator: a heavy fungal tier 5 greatsword; while it is the hero's weapon its spores deal the hero 1
 * damage every ten turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Ogribator extends Greatsword {

	{
		image = ArmsSheet.OGRIBATOR;
		tier = 5;
		DLY = 1.5f;
	}

	@Override
	public int max( int lvl ){
		return Math.max( 1, 55 + 10 * lvl );
	}

	@Override
	public int min( int lvl ){
		return Math.max( 1, 12 + 2 * lvl );
	}

	@Override
	public void activate( Char c ){
		super.activate( c );
		if (c instanceof Hero && c.buff( SporeCost.class ) == null){
			Buff.affect( c, SporeCost.class ).delayFirst();
		}
	}

	public static class SporeCost extends Buff implements Hero.Doom {

		public void delayFirst(){
			spend( 10 );
		}

		@Override
		public boolean act(){
			if (!(target instanceof Hero) || !(((Hero) target).belongings.weapon() instanceof Ogribator) || !AntiworldArms.on()){
				detach();
				return true;
			}
			target.damage( 1, this );
			spend( 10 );
			return true;
		}

		//the spores killed the hero
		@Override
		public void onDeath(){
			Dungeon.fail( this );
			GLog.n( Messages.get( this, "ondeath" ) );
		}
	}
}

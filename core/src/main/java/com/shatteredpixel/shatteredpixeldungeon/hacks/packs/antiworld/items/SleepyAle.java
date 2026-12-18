/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Sleepy ale: a drink, not a meal (no satiety, no food talents). Drunk, it makes the hero drowsy;
 * thrown at a monster, it puts it into a magical sleep.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class SleepyAle extends Food {

	public static final String AC_DRINK = "DRINK";

	{
		image = AntiSheet.SLEEPY_ALE;
		energy = 0;
		defaultAction = AC_DRINK;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> result = super.actions( hero );
		result.remove( AC_EAT );
		result.add( AC_DRINK );
		return result;
	}

	@Override
	public void execute( Hero hero, String action ){
		if (AC_DRINK.equals( action )){
			if (!hero.belongings.contains( this )) return;
			if (detach( hero.belongings.backpack ) == null) return;
			Catalog.countUse( getClass() );
			Buff.affect( hero, Drowsy.class, Drowsy.DURATION );
			GLog.i( Messages.get( this, "drink_msg" ) );
			hero.sprite.centerEmitter().start( Speck.factory( Speck.NOTE ), .3f, 5 );
			hero.spend( 1f );
			hero.busy();
			Sample.INSTANCE.play( Assets.Sounds.DRINK );
			hero.sprite.operate( hero.pos );
		} else if (!AC_EAT.equals( action )){
			super.execute( hero, action );
		}
	}

	@Override
	protected void onThrow( int cell ){
		Char target = Actor.findChar( cell );
		if (target instanceof Mob){
			Buff.affect( target, MagicalSleep.class );
			if (target.sprite != null) target.sprite.centerEmitter().start( Speck.factory( Speck.NOTE ), .3f, 5 );
		}
		Catalog.countUse( getClass() );
	}

	@Override
	public int value(){
		return 20 * quantity;
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * HuntingFlyBlade: the magic fly blade with a tomahawk in it: goes through armor and makes wounds bleed.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Tomahawk;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;

public class HuntingFlyBlade extends MagicFlyBlade {

	{
		tier = 3;
		image = SpellSheet.HUNTING_BLADE;
	}

	@Override
	public int STRReq( int lvl ){ return 13; }

	@Override
	public int min( int lvl ){ return 4 + lvl; }

	@Override
	public int max( int lvl ){ return 15 + 4 * lvl; }

	@Override
	protected int color(){ return 0xE03A4E; }

	@Override
	public Emitter emitter(){ return trail( 0xFFE8EC, 0xE03A4E, 0x9C1026 ); }

	/** PackClass.attackerDr: 1 to its level of armor doesn't count. */
	int pierce( int dr ){
		int lvl = buffedLvl();
		return lvl <= 0 || dr <= 0 ? dr : Math.max( 0, dr - Random.IntRange( 1, lvl ) );
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ){
		damage = super.proc( attacker, defender, damage );
		int lvl = buffedLvl();
		Splash.at( defender.pos, color(), 3 );
		if (lvl > 0 && Random.Int( 100 ) < 4 * lvl){
			Buff.affect( defender, Bleeding.class ).set( 2f * lvl );
			Splash.at( defender.pos, 0xA3001B, 6 );
		}
		return damage;
	}

	@Override
	public String desc(){
		int lvl = Math.max( 0, buffedLvl() );
		return super.desc() + "\n\n" + (lvl == 0 ? Messages.get( this, "no_effect" ) : Messages.get( this, "effect", lvl, 4 * lvl, 2 * lvl ));
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {
		{
			inputs = new Class[]{ MagicFlyBlade.class, Tomahawk.class };
			inQuantity = new int[]{ 1, 1 };
			cost = 6;
			output = HuntingFlyBlade.class;
			outQuantity = 1;
		}
	}
}

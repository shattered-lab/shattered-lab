/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * AutoFlyBlade: the magic fly blade with a boomerang in it: flies on to up to 4 more enemies by itself.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.HeavyBoomerang;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.noosa.particles.Emitter;
import java.util.ArrayList;

public class AutoFlyBlade extends MagicFlyBlade {

	{
		tier = 3;
		image = SpellSheet.AUTO_BLADE;
	}

	@Override
	public int STRReq( int lvl ){ return 13; }

	@Override
	public int min( int lvl ){ return 4 + lvl; }

	@Override
	public int max( int lvl ){ return 15 + 4 * lvl; }

	@Override
	protected int color(){ return 0x66FFE0; }

	@Override
	public Emitter emitter(){ return trail( 0xEAFFFC, 0x5FFFE0, 0x1FA6A0 ); }

	@Override
	public int proc( Char attacker, Char defender, int damage ){
		damage = super.proc( attacker, defender, damage );
		Splash.at( defender.pos, bounces > 0 ? 0xEAFFFC : color(), 3 );
		return bounces > 0 ? Math.round( damage * (float) Math.pow( 0.8f, bounces ) ) : damage;
	}

	@Override
	protected Char next( Hero user, int from, ArrayList<Integer> been ){
		if (bounces >= 4) return null;
		Char best = null;
		for (Char ch : Actor.chars()){
			if (!ch.isAlive() || ch.alignment != Char.Alignment.ENEMY || been.contains( ch.id() ) || Dungeon.level.distance( from, ch.pos ) > 3) continue;
			if (!throughWalls( user ) && new Ballistica( from, ch.pos, Ballistica.PROJECTILE ).collisionPos != ch.pos) continue;
			if (best == null || Dungeon.level.distance( from, ch.pos ) < Dungeon.level.distance( from, best.pos )) best = ch;
		}
		return best;
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {
		{
			inputs = new Class[]{ MagicFlyBlade.class, HeavyBoomerang.class };
			inQuantity = new int[]{ 1, 1 };
			cost = 6;
			output = AutoFlyBlade.class;
			outQuantity = 1;
		}
	}
}

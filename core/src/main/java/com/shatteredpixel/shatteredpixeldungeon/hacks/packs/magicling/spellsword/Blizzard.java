/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * Blizzard: the storm of Ten Thousand Frosts, kept by the hero who called it.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class Blizzard extends Buff {

	{ type = buffType.POSITIVE; }

	private int center, w, h, left, depth, branch;

	void setup( int center, int w, int h, int turns ){
		this.center = center;
		this.w = w;
		this.h = h;
		left = turns;
		depth = Dungeon.depth;
		branch = Dungeon.branch;
		fx( true );
	}

	public int left(){ return left; }

	boolean covers( int cell ){
		if (left <= 0 || Dungeon.level == null || depth != Dungeon.depth || branch != Dungeon.branch) return false;
		int lw = Dungeon.level.width();
		return Math.abs( cell % lw - center % lw ) <= w / 2 && Math.abs( cell / lw - center / lw ) <= h / 2;
	}

	@Override
	public boolean act(){
		if (depth != Dungeon.depth || branch != Dungeon.branch || left <= 0){
			detach();
			return true;
		}
		for (Char ch : Actor.chars().toArray( new Char[0] )){
			//friends too, only she isn't harmed
			if (ch == target || !ch.isAlive() || !covers( ch.pos )) continue;
			Buff.affect( ch, Chill.class, 4f );
			Chill chill = ch.buff( Chill.class );
			if (chill != null && chill.cooldown() >= 9 && !ch.isImmune( Frost.class )
					&& ch.buff( EternalFrost.class ) == null && ch.buff( EternalFrost.Immunity.class ) == null){
				Buff.affect( ch, EternalFrost.class );
				left -= 2;
				Splash.at( ch.pos, 0x9CC6EA, 5 );
			}
		}
		left--;
		spend( TICK );
		if (left <= 0) detach();
		return true;
	}

	/** Char.damage, any damage above 0: bone chill makes it more inside a storm. */
	public static float damaged( Char target ){
		EternalFrost.hurt( target );
		float factor = 1f;
		for (Hero hero : Party.heroes){
			Blizzard storm = hero.buff( Blizzard.class );
			int points = storm == null || hero == target ? 0 : hero.pointsInTalent( Talent.BONE_CHILL );
			if (points > 0 && storm.covers( target.pos )) factor = Math.max( factor, 1.05f + 0.05f * points );
		}
		return factor;
	}

	@Override
	public void fx( boolean on ){
		if (on && depth == Dungeon.depth) SpellFx.storm( target, this );
	}

	@Override
	public int icon(){ return BuffIndicator.FROST; }

	@Override
	public String iconTextDisplay(){ return Integer.toString( left ); }

	@Override
	public String desc(){ return Messages.get( this, "desc", left ); }

	int x0(){ return Math.max( 0, center % Dungeon.level.width() - w / 2 ); }
	int y0(){ return Math.max( 0, center / Dungeon.level.width() - h / 2 ); }
	int x1(){ return Math.min( Dungeon.level.width() - 1, center % Dungeon.level.width() + w / 2 ); }
	int y1(){ return Math.min( Dungeon.level.height() - 1, center / Dungeon.level.width() + h / 2 ); }

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( "area", new int[]{ center, w, h, left, depth, branch } );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		int[] a = bundle.getIntArray( "area" );
		if (a == null || a.length < 6) return;
		center = a[0];
		w = a[1];
		h = a[2];
		left = a[3];
		depth = a[4];
		branch = a[5];
	}
}

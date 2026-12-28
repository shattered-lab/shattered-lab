/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * SteelEagle (PrisonRewardMobs.SteelEagle): a fast mechanical bird. Its blows blind for 3 turns, and
 * while hunting it leaps at the hero from up to 5 cells away, landing right in front of him.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

public class SteelEagle extends Mob {

	public static final int LEAP = 5;

	{
		spriteClass = AntiMobSprites.SteelEagle.class;
		HP = HT = 45;
		EXP = 7;
		maxLvl = 27;
		defenseSkill = 12;
		flying = true;
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 5, 12 );
	}

	@Override
	public int attackSkill( Char target ){
		return 18;
	}

	@Override
	public float speed(){
		return 1.5f * super.speed();
	}

	@Override
	public int attackProc( Char target, int damage ){
		Buff.prolong( target, Blindness.class, 3f );
		return super.attackProc( target, damage );
	}

	@Override
	protected boolean act(){
		Level l = Dungeon.level;
		Char h = Dungeon.hero();
		if (state == HUNTING && h != null && h.isAlive() && buff( Paralysis.class ) == null && buff( Roots.class ) == null
				&& l.distance( pos, h.pos ) > 1 && l.distance( pos, h.pos ) <= LEAP){
			Ballistica ray = new Ballistica( pos, h.pos, Ballistica.PROJECTILE );
			if (ray.collisionPos == h.pos && ray.path.size() > 2){
				//the path may go on past the hero: land on the cell right before him
				int landing = ray.path.get( ray.path.size() - 2 );
				int index = ray.path.indexOf( h.pos );
				if (index > 0) landing = ray.path.get( index - 1 );
				if (HardMob.free( l, landing, true )){
					move( landing, false );
					if (sprite != null) sprite.place( pos );
					if (l.adjacent( pos, h.pos )){
						attack( h );
						spend( attackDelay() );
					} else {
						spend( TICK );
					}
					return true;
				}
			}
		}
		return super.act();
	}
}

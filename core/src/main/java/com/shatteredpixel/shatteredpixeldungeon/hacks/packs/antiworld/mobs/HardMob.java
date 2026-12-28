/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * HardMob: the shared base of the fork's "hard" monsters (HardMobs.Base): fixed stats, a random
 * step for the ones that wander instead of hunting, and a line-of-fire check for ranged ones.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class HardMob extends Mob {

	protected int minDamage, maxDamage, accuracy, armor;
	//acts counted by the monsters with a timed ability
	protected int turns;

	protected void stats( int hp, int lo, int hi, int acc, int def, int dr, int xp, int max ){
		HP = HT = hp;
		minDamage = lo;
		maxDamage = hi;
		accuracy = acc;
		defenseSkill = def;
		armor = dr;
		EXP = xp;
		maxLvl = max;
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( minDamage, maxDamage );
	}

	@Override
	public int attackSkill( Char target ){
		return accuracy;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange( 0, armor );
	}

	@Override
	public boolean reset(){
		return true;
	}

	protected void refreshVision(){
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );
	}

	protected boolean seesHero(){
		refreshVision();
		return Dungeon.hero() != null && Dungeon.hero().isAlive() && Dungeon.hero().invisible <= 0 && ray( Dungeon.hero(), viewDistance );
	}

	//c is within range and nothing stands in the way
	protected boolean ray( Char c, int range ){
		return Dungeon.level.distance( pos, c.pos ) <= range
				&& new Ballistica( pos, c.pos, Ballistica.PROJECTILE ).collisionPos == c.pos;
	}

	//one random step to a free neighbouring cell
	protected boolean wander(){
		if (paralysed > 0 || rooted){
			spend( TICK );
			return true;
		}
		ArrayList<Integer> choices = new ArrayList<>();
		for (int o : PathFinder.NEIGHBOURS8){
			int c = pos + o;
			if (free( Dungeon.level, c, true )) choices.add( c );
		}
		int old = pos;
		if (!choices.isEmpty()) move( Random.element( choices ) );
		spend( 1f / speed() );
		if (old != pos) return moveSprite( old, pos );
		return true;
	}

	protected void drop( Item i ){
		if (i == null) return;
		Heap h = Dungeon.level.drop( i, pos );
		if (h.sprite != null) h.sprite.drop();
	}

	//a cell a monster can be put on (live: also no character there now)
	public static boolean free( Level l, int cell, boolean live ){
		return l.insideMap( cell ) && l.passable[cell] && !l.solid[cell] && !l.pit[cell] && l.findMob( cell ) == null
				&& l.traps.get( cell ) == null && !transition( l, cell ) && (!live || Actor.findChar( cell ) == null);
	}

	//Level.getTransition(cell) reads Dungeon.level, which is not set yet while a floor is being made
	public static boolean transition( Level l, int cell ){
		int x = cell % l.width(), y = cell / l.width();
		for (LevelTransition t : l.transitions){
			if (x >= t.left && x <= t.right && y >= t.top && y <= t.bottom) return true;
		}
		return false;
	}

	private static final String TURNS = "hard_turns";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( TURNS, turns );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		turns = bundle.getInt( TURNS );
	}
}

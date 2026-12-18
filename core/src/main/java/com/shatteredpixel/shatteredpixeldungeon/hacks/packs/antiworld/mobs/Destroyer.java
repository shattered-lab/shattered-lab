/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Destroyer: a rare piranha with three times the bite. It cannot be caught off guard, sees an invisible
 * hero and leaves five pieces of mystery meat. Like every piranha it dies out of the water (after one turn
 * of gasping).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.watabou.utils.Bundle;

public class Destroyer extends Piranha {

	{
		spriteClass = AntiMobSprites.Destroyer.class;
		lootChance = 0;
	}

	@Override
	public int damageRoll(){
		return 3 * super.damageRoll();
	}

	@Override
	public void rollToDropLoot(){
		Heap h = Dungeon.level.drop( new MysteryMeat().quantity( 5 ), pos );
		if (h.sprite != null) h.sprite.drop();
	}

	@Override
	public boolean surprisedBy( Char enemy, boolean attacking ){
		return false;
	}

	//The fork lets the destroyer see through invisibility with two checks in Mob's AI. Here the hero is
	//visible to it for the length of its own turn.
	//On land the game's piranha dies on its first turn. The destroyer gasps for one turn first, so that one
	//summoned on land in the Lab is seen before it dies.
	private boolean gasped;

	@Override
	protected boolean act(){
		if (!Dungeon.level.water[pos] || flying){
			if (!gasped){
				gasped = true;
				spend( TICK );
				return true;
			}
		} else {
			gasped = false;
		}
		Hero h = Dungeon.hero;
		int invisible = h == null ? 0 : h.invisible;
		if (invisible <= 0) return super.act();
		h.invisible = 0;
		try {
			return super.act();
		} finally {
			h.invisible += invisible;
		}
	}

	//the game also kills a piranha the moment it is placed on land (Level.occupyCell); the destroyer's own
	//turn decides instead
	@Override
	public void dieOnLand(){
		if (gasped) super.dieOnLand();
	}

	private static final String GASPED = "gasped";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( GASPED, gasped );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		gasped = bundle.getBoolean( GASPED );
	}
}

/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * CrabGnoll (PrisonRewardMobs.CrabGnoll): a gnoll in a crab costume, half again as fast, that drops three
 * pieces of mystery meat instead of gold.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;

public class CrabGnoll extends Gnoll {

	{
		spriteClass = AntiMobSprites.CrabGnoll.class;
		lootChance = 0;
	}

	@Override
	public float speed(){
		return 1.5f * super.speed();
	}

	@Override
	public void rollToDropLoot(){
		dropReward( this, new MysteryMeat().quantity( 3 ) );
		super.rollToDropLoot();
	}

	//the reward monsters drop their reward only as enemies
	static void dropReward( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m, Item i ){
		if (Dungeon.level != null && m.alignment == Alignment.ENEMY){
			Heap h = Dungeon.level.drop( i, m.pos );
			if (h.sprite != null) h.sprite.drop();
		}
	}
}

/*
 * Shattered Lab, content pack "Warped: monsters II".
 * SpiderExploding: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (the spider family came to it from Remixed Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Fadeleaf;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

//a fast spider that bursts into a plant effect when it bites
public class SpiderExploding extends Mob {

	private static final Class<?>[] PLANTS = {
			Firebloom.class, Icecap.class, Sorrowmoss.class, Stormvine.class,
			Sungrass.class, Earthroot.class, Fadeleaf.class, Blindweed.class
	};

	private int kind;

	{
		spriteClass = BSprites.SpiderExploding.class;

		HP = HT = 5;
		defenseSkill = 1;

		baseSpeed = 2f;

		EXP = 3;
		maxLvl = 9;

		//the plant is fixed when the spider spawns
		kind = Random.Int( PLANTS.length );
	}

	private static final String KIND = "kind";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		kind = bundle.getInt( KIND );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 3, 6 );
	}

	@Override
	public int attackSkill( Char target ) {
		//it almost never misses; the point is the rupture, not the bite
		return 125;
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		if (super.attack( enemy, dmgMulti, dmgBonus, accMulti )) {
			Plant plant = (Plant) Reflection.newInstance( PLANTS[kind] );
			plant.pos = enemy.pos;
			plant.activate( enemy );
			die( this );
			return true;
		}
		return false;
	}
}

/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * PrisonZombie (PrisonRewardMobs.PrisonZombie, on the fork's Zombie): an undead that takes the place of
 * the ghouls. Each blow it survives has a 1 in 4 chance to break off a hostile dead hand.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class PrisonZombie extends Mob {

	{
		spriteClass = AntiMobSprites.PrisonZombie.class;
		HP = HT = 45;
		EXP = 7;
		maxLvl = 26;
		defenseSkill = 10;
		properties.add( Property.UNDEAD );
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 6, 12 );
	}

	@Override
	public int attackSkill( Char target ){
		return 19;
	}

	@Override
	public int defenseProc( Char enemy, int damage ){
		if (damage > 0 && HP > damage && Random.Int( 4 ) == 0) spawnNear( Dungeon.level, new HostileHand(), pos );
		return super.defenseProc( enemy, damage );
	}

	//puts a monster on a free cell as close to center as possible (up to 3 cells away)
	static boolean spawnNear( Level l, Mob mob, int center ){
		for (int radius = 0; radius <= 3; radius++){
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int c = 0; c < l.length(); c++){
				if (l.distance( center, c ) <= radius && HardMob.free( l, c, true )) candidates.add( c );
			}
			if (!candidates.isEmpty()){
				mob.pos = Random.element( candidates );
				GameScene.add( mob );
				return true;
			}
		}
		return false;
	}
}

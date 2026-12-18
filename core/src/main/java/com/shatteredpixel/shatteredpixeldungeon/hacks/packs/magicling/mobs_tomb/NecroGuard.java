/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * NecroGuard: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * An undead shield soldier. Each comrade in its aura (NecroAura) adds 1-4 to its armor, a guard comrade
 * 1-4 more. When it first acts it calls a comrade (a crossbowman or a guard).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;

public class NecroGuard extends TombMob implements TombMob.Necro {

	{
		spriteClass = TombSprites.NecroGuardSprite.class;

		HP = HT = 60;
		defenseSkill = 20;
		EXP = 8;
		maxLvl = 15;
	}

	@Override
	protected boolean act() {
		if (!legionDone){
			legionDone = true;
			callLegion( Random.Int( 2 ) == 0 ? NecroArcher.class : NecroGuard.class );
		}
		return super.act();
	}

	//armor from the crossbowmen and guards in the aura, whatever side they are on (as in the fork)
	public int guardBonus(){
		int bonus = 0;
		if (Dungeon.level == null) return 0;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m == this || !m.isAlive() || !NecroAura.legion( m )) continue;
			if (NecroAura.within( pos, m.pos )){
				bonus += Random.NormalIntRange( 1, 4 );
				if (m instanceof NecroGuard) bonus += Random.NormalIntRange( 1, 4 );
			}
		}
		return bonus;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 16, 25 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 6 ) + guardBonus();
	}
}

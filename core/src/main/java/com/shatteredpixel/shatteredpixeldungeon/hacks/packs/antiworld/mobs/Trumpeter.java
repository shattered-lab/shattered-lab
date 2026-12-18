/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Trumpeter (HardMobs.Trumpeter): every fourth turn, while he sees the hero, each ally within 3 cells
 * gets bless, haste, adrenaline (4 turns) or a 5 point barrier.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Trumpeter extends HardMob {

	public static final int PERIOD = 4;
	public static final int RANGE = 3;

	{
		spriteClass = AntiMobSprites.Trumpeter.class;
		stats( 44, 8, 15, 21, 13, 4, 7, 19 );
	}

	@Override
	protected boolean act(){
		if (paralysed == 0 && ++turns % PERIOD == 0 && seesHero()){
			for (Mob m : new ArrayList<>( Dungeon.level.mobs )){
				if (m != this && m.isAlive() && m.alignment == alignment && Dungeon.level.distance( pos, m.pos ) <= RANGE){
					switch (Random.Int( 4 )){
						case 0: Buff.affect( m, Bless.class, 4f ); break;
						case 1: Buff.affect( m, Haste.class, 4f ); break;
						case 2: Buff.affect( m, Adrenaline.class, 4f ); break;
						default: Buff.affect( m, Barrier.class ).incShield( 5 );
					}
				}
			}
		}
		return super.act();
	}
}

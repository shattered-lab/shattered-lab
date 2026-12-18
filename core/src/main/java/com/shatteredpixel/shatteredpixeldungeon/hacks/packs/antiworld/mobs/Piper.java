/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Piper (HardMobs.Piper): shoots darts from up to 6 cells away; each hit has the effect of a random dart,
 * plain or tipped. Drops a crossbow.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.AdrenalineDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.BlindingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ChillingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.CleansingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.DisplacingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.HealingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.HolyDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.IncendiaryDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ParalyticDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.PoisonDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.RotDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ShockingDart;
import com.watabou.utils.Random;

public class Piper extends HardMob {

	public static final int RANGE = 6;

	{
		spriteClass = AntiMobSprites.Piper.class;
		stats( 52, 7, 13, 22, 15, 4, 8, 19 );
	}

	@Override
	protected boolean canAttack( Char enemy ){
		return super.canAttack( enemy ) || ray( enemy, RANGE );
	}

	@Override
	public int attackProc( Char enemy, int damage ){
		//the tipped darts' own effects, with no item thrown or recovered
		Dart dart = Random.oneOf( new Dart(), new PoisonDart(), new ChillingDart(), new BlindingDart(), new ParalyticDart(),
				new IncendiaryDart(), new AdrenalineDart(), new CleansingDart(), new DisplacingDart(), new HealingDart(),
				new HolyDart(), new RotDart(), new ShockingDart() );
		return super.attackProc( enemy, EnemyDart.proc( dart, this, enemy, damage ) );
	}

	@Override
	public void rollToDropLoot(){
		drop( new Crossbow() );
	}

	//a monster's shot must never use the crossbow the hero holds (Dart keeps it in a static field)
	public static class EnemyDart extends Dart {

		public static int proc( Dart dart, Char attacker, Char defender, int damage ){
			com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow saved = bow;
			try {
				bow = null;
				return dart.proc( attacker, defender, damage );
			} finally {
				bow = saved;
			}
		}
	}
}

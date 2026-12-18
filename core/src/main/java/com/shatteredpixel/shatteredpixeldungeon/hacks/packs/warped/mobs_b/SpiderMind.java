/*
 * Shattered Lab, content pack "Warped: monsters II".
 * SpiderMind: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (the spider family came to it from Remixed Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Fury;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Speed;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

//stays back and spurs the brood on with random boons instead of fighting
public class SpiderMind extends Mob {

	{
		spriteClass = BSprites.SpiderMind.class;

		HP = HT = 40;
		defenseSkill = 14;

		EXP = 6;
		maxLvl = 9;

		loot = MysteryMeat.class;
		lootChance = 0.067f / 4f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 6, 10 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 18;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 6 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return !Dungeon.level.adjacent( pos, enemy.pos )
				&& new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean getCloser( int target ) {
		//it would rather stay back and let the brood do the work
		if (state == HUNTING) {
			return enemySeen && getFurther( target );
		}
		return super.getCloser( target );
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.attack( enemy.pos );
			return false;
		}
		frenzy();
		//off screen the turn still has to pass
		spend( attackDelay() );
		return true;
	}

	@Override
	public void onAttackComplete() {
		frenzy();
		spend( attackDelay() );
		next();
	}

	//goads one nearby brood member into a frenzy rather than striking directly
	private void frenzy() {
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob != this && mob.alignment == alignment && Dungeon.level.heroFOV[mob.pos]) {
				switch (Random.Int( 5 )) {
					case 1:
						Buff.affect( mob, Barkskin.class ).set( 2, 3 );
						break;
					case 2:
						Buff.prolong( mob, Bless.class, 3f );
						break;
					case 3:
						Buff.affect( mob, Barrier.class ).setShield( 5 );
						break;
					case 4:
						Buff.affect( mob, Fury.class );
						break;
					default:
						Buff.prolong( mob, Speed.class, 3f );
						break;
				}
				CellEmitter.get( mob.pos ).start( Speck.factory( Speck.LIGHT ), 0.2f, 3 );
				break;
			}
		}
	}
}

/*
 * Shattered Lab, content pack "Summoning: monsters".
 * ExplodingTNT: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//"Exploding mouse": never bites. Throws a RatBomb from range, then runs away for 10 turns.
public class ExplodingTNT extends Mob {

	{
		spriteClass = SummoningMobSprites.ExplodingTNTSprite.class;

		HP = HT = 48;
		defenseSkill = 13;

		maxLvl = 18;
		EXP = 10;

		immunities.add( Bomb.class );
		immunities.add( ExplosiveTrap.class );
	}

	//ready to throw (the mouse does not attack in melee)
	private boolean ready = true;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 13 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 21;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 1 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return ready && new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( enemy.pos );
			return false;
		}
		throwBomb( enemy.pos );
		return true;
	}

	private void throwBomb( int cell ) {
		spend( attackDelay() );
		new RatBomb().lightAt( cell );
		ready = false;
		Buff.affect( this, Timer.class, 10f );
	}

	//called by the sprite when the thrown bomb has landed
	public void onThrowComplete() {
		if (enemy != null) throwBomb( enemy.pos );
		next();
	}

	@Override
	protected boolean getCloser( int target ) {
		if (buff( Timer.class ) != null) {
			return enemySeen && getFurther( target );
		}
		return super.getCloser( target );
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		if (buff( Timer.class ) == null) {
			ready = true;
		}
		return result;
	}

	private static final String READY = "ready";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( READY, ready );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		ready = !bundle.contains( READY ) || bundle.getBoolean( READY );
	}
}

/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/CrabKing.java): the crab king in his armor. He moves twice as fast and attacks from range
 * with a thrown wave. When he would walk towards a cell he can see, he jumps instead to a random cell in his
 * view that is not next to his enemy, and every 5th attack next to his enemy he jumps away the same way.
 * While hurt he draws a tenth of the lightning shell's charge as health every turn. Drops boss gold and the
 * adamantite armor.
 * Port notes: the fork's jump could search for a cell forever; here it gives up after 200 tries and walks.
 * The health drawn from the shell stops at full health (the fork let it go past).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class CrabKing extends LairKing {

	public static final int JUMP_DELAY = 5;

	{
		spriteClass = BossSprites.CrabKing.class;

		baseSpeed = 2f;

		HP = HT = 300;
		EXP = 20;
		defenseSkill = 30;

		resistances.add( ToxicGas.class );
		resistances.add( Poison.class );
		resistances.add( Grim.class );
		resistances.add( ScrollOfPsionicBlast.class );
	}

	public int timeToJump = JUMP_DELAY;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 50 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 35;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		Shell shell = Shell.find();
		int charge = shell == null ? 0 : shell.charge;
		int regen = charge / 10;
		if (isAlive() && HP < HT && charge > 10) {
			if (sprite != null) sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
			HP = Math.min( HT, HP + regen );
			shell.charge -= regen;
			GLog.n( Messages.get( CrabKing.class, "regen" ) );
		}
		return result;
	}

	@Override
	protected boolean getCloser( int target ) {
		if (fieldOfView != null && target >= 0 && target < fieldOfView.length && fieldOfView[target] && jump( target )) {
			return true;
		}
		return super.getCloser( target );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		timeToJump--;
		if (timeToJump <= 0 && Dungeon.level.adjacent( pos, enemy.pos ) && jump( enemy.pos )) {
			return true;
		}
		return super.doAttack( enemy );
	}

	//to a random free cell in view, not next to the enemy (or the target when there is none)
	public boolean jump( int target ) {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) return false;
		int away = enemy != null ? enemy.pos : target;
		int newPos = -1;
		for (int tries = 0; tries < 200; tries++) {
			int cell = Random.Int( Dungeon.level.length() );
			if (fieldOfView[cell] && Dungeon.level.passable[cell] && !Dungeon.level.adjacent( cell, away )
					&& cell != away && Actor.findChar( cell ) == null) {
				newPos = cell;
				break;
			}
		}
		if (newPos == -1) return false;

		timeToJump = JUMP_DELAY;
		move( newPos, false );
		if (sprite != null) sprite.place( newPos );
		if (Dungeon.level.heroFOV[newPos]) {
			CellEmitter.get( newPos ).burst( Speck.factory( Speck.WOOL ), 6 );
			Sample.INSTANCE.play( Assets.Sounds.PUFF );
		}
		spend( 1 / speed() );
		return true;
	}

	@Override
	protected void dropRewards() {
		dropGold();
		drop( new AdamantArmor() );
	}

	private static final String TIME_TO_JUMP = "time_to_jump";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TIME_TO_JUMP, timeToJump );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( TIME_TO_JUMP )) timeToJump = bundle.getInt( TIME_TO_JUMP );
	}
}

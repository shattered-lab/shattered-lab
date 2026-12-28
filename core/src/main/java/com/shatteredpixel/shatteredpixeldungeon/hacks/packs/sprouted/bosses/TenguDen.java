/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/TenguDen.java): Tengu in his hideout, the boss of the Tengu den (TenguDenLevel). He moves
 * twice as fast and throws shuriken from range (the vanilla Tengu sprite). When he would walk towards a cell he
 * can see, and on every 5th attack, he jumps to a random free cell of the den that is not next to the hero, and
 * while fewer than 7 monsters are in the den an assassin joins the fight where he lands. Drops the adamantite
 * ring and boss gold.
 * Port notes:
 * - the fork put the assassin on Tengu's own new cell (the cell index of the old engine was only updated on the
 *   next turn, so two monsters stood on one cell); here it comes on a free cell next to him;
 * - the fork counted every monster on the level, pets too; here the hero's allies and a mimic that is still
 *   hiding (a chest in the fork) do not count, the rat king does, as in the fork;
 * - the fork's jump could search for a cell forever; here it gives up after 1000 tries and walks;
 * - the jump countdown is saved (the fork reset it on load).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.Assassin;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TenguSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class TenguDen extends LairKing {

	public static final int JUMP_DELAY = 5;
	//the fork's SPAWN_DELAY of the assassins
	public static final float SPAWN_DELAY = 2f;
	//no assassin joins once this many monsters are in the den
	public static final int MAX_MOBS = 7;

	{
		spriteClass = TenguSprite.class;
		baseSpeed = 2f;
		HP = HT = 400;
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
		return Random.NormalIntRange( 15, 25 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 28;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 20 );
	}

	@Override
	protected boolean getCloser( int target ) {
		if (fieldOfView != null && target >= 0 && target < fieldOfView.length && fieldOfView[target] && jump()) {
			return true;
		}
		return super.getCloser( target );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		timeToJump--;
		if (timeToJump <= 0 && jump()) {
			return true;
		}
		return super.doAttack( enemy );
	}

	//to a random free cell of the level that is not next to the hero; an assassin comes while the den has room
	public boolean jump() {
		int hero = Dungeon.hero() == null ? -1 : Dungeon.hero().pos;
		int newPos = -1;
		for (int tries = 0; tries < 1000; tries++) {
			int cell = Random.Int( Dungeon.level.length() );
			if (Dungeon.level.passable[cell] && (hero == -1 || !Dungeon.level.adjacent( cell, hero ))
					&& Actor.findChar( cell ) == null) {
				newPos = cell;
				break;
			}
		}
		if (newPos == -1) return false;

		timeToJump = JUMP_DELAY;
		if (sprite != null) sprite.move( pos, newPos );
		move( newPos );

		if (Dungeon.level.heroFOV[newPos]) {
			CellEmitter.get( newPos ).burst( Speck.factory( Speck.WOOL ), 6 );
			Sample.INSTANCE.play( Assets.Sounds.PUFF );
		}
		spend( 1 / speed() );

		if (denMobs() < MAX_MOBS) {
			spawnAssassin( newPos );
		}
		return true;
	}

	//the monsters of the den: not the hero's allies, not a mimic still hiding
	public static int denMobs() {
		int n = 0;
		for (Mob m : Dungeon.level.mobs) {
			if (m.alignment == Alignment.ALLY) continue;
			if (m instanceof Mimic && m.alignment == Alignment.NEUTRAL) continue;
			n++;
		}
		return n;
	}

	//an assassin on a free cell next to the landing cell (Assassin.spawnAt of the fork)
	public static Assassin spawnAssassin( int at ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = at + n;
			if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && !Dungeon.level.pit[c]
					&& Actor.findChar( c ) == null) {
				cells.add( c );
			}
		}
		if (cells.isEmpty()) return null;
		Assassin a = new Assassin();
		a.pos = Random.element( cells );
		a.state = a.HUNTING;
		GameScene.add( a, SPAWN_DELAY );
		return a;
	}

	//the fork's "How did you find me!?" (LairKing), and the den's boss music
	@Override
	public void notice() {
		super.notice();
		TenguDenLevel.tenguNoticed();
	}

	@Override
	public void die( Object cause ) {
		TenguDenLevel.tenguSlain();
		super.die( cause );
	}

	//the fork's order: the adamantite ring, then the gold
	@Override
	protected void dropRewards() {
		drop( new AdamantRing() );
		dropGold();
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

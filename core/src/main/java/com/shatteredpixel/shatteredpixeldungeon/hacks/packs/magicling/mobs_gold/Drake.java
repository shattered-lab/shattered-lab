/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * Drake: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//A drake buried in the floor. Come near and it bursts out, throwing rocks and everyone around it.
public class Drake extends Mob {

	{
		spriteClass = GoldSprites.DrakeSprite.class;

		HP = HT = 80;
		defenseSkill = 10;
		baseSpeed = 0.8f;

		EXP = 9;
		maxLvl = 19;

		alignment = Alignment.NEUTRAL;
		state = PASSIVE;

		loot = new MysteryMeat();
		lootChance = 0.25f;
	}

	private boolean gotClose = false;
	private int ultimatum = 2;
	private boolean hidden = true;

	private static final String HIDDEN = "hidden";

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 15 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 2, 4 );
	}

	@Override
	public boolean interact( Char c ) {
		if (alignment != Alignment.NEUTRAL || !Party.isHero(c)) {
			return super.interact( c );
		}
		stopHiding();

		Dungeon.hero().busy();
		Dungeon.hero().sprite.operate( pos );
		if (Dungeon.hero().invisible <= 0
				&& Dungeon.hero().buff( Swiftthistle.TimeBubble.class ) == null
				&& Dungeon.hero().buff( TimekeepersHourglass.timeFreeze.class ) == null) {
			return doAttack( Dungeon.hero() );
		} else {
			sprite.idle();
			alignment = Alignment.ENEMY;
			Dungeon.hero().spendAndNext( 1f );
			return true;
		}
	}

	@Override
	protected boolean act() {
		if (alignment == Alignment.NEUTRAL && state != PASSIVE) {
			alignment = Alignment.ENEMY;
		}
		if (hidden && Dungeon.hero() != null) {
			if (alignment == Alignment.NEUTRAL && Dungeon.level.adjacent( pos, Dungeon.hero().pos ) && !gotClose) {
				GLog.n( Messages.get( this, "revealing" ) );
				gotClose = true;
			}
			if (gotClose) {
				ultimatum--;
			}
			if (ultimatum < 0) {
				stopHiding();
			}
		}
		return super.act();
	}

	@Override
	public CharSprite sprite() {
		CharSprite sprite = super.sprite();
		if (alignment == Alignment.NEUTRAL && sprite instanceof GoldSprites.DrakeSprite) {
			((GoldSprites.DrakeSprite) sprite).hideDrake();
		}
		return sprite;
	}

	@Override
	public void onAttackComplete() {
		super.onAttackComplete();
		if (alignment == Alignment.NEUTRAL) {
			alignment = Alignment.ENEMY;
		}
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (hidden && state == PASSIVE) {
			stopHiding();
		}
		super.damage( dmg, src );
	}

	@Override
	public boolean add( Buff buff ) {
		boolean added = super.add( buff );
		if (added && buff.type == Buff.buffType.NEGATIVE && alignment == Alignment.NEUTRAL) {
			stopHiding();
		}
		return added;
	}

	private static int[] burstArea() {
		int[] out = new int[PathFinder.NEIGHBOURS8.length + 4];
		System.arraycopy( PathFinder.NEIGHBOURS8, 0, out, 0, PathFinder.NEIGHBOURS8.length );
		int w = Dungeon.level.width();
		out[PathFinder.NEIGHBOURS8.length] = -2 * w;
		out[PathFinder.NEIGHBOURS8.length + 1] = -2;
		out[PathFinder.NEIGHBOURS8.length + 2] = 2;
		out[PathFinder.NEIGHBOURS8.length + 3] = 2 * w;
		return out;
	}

	//bursts out of the ground: rocks fly, and everything next to it is hurt and thrown back
	public void stopHiding() {
		if (!hidden) return;
		hidden = false;
		state = HUNTING;
		alignment = Alignment.ENEMY;
		if (sprite != null) sprite.idle();

		if (!Actor.chars().contains( this )) return;

		boolean seen = Dungeon.level.heroFOV[pos];
		if (seen) {
			GLog.w( Messages.get( this, "reveal" ) );
			if (sprite != null) sprite.jump( pos, pos, new Callback() {
				@Override
				public void call() {
				}
			} );
			WandOfBlastWave.BlastWave.blast( pos );
			Sample.INSTANCE.play( Assets.Sounds.BLAST );
		}

		for (int i : burstArea()) {
			int cell = pos + i;
			if (cell < 0 || cell >= Dungeon.level.length()) continue;
			if (seen) CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 10 );
			Char ch = Actor.findChar( cell );
			if (ch != null && ch != this) {
				if (ch.alignment != Alignment.ALLY) ch.damage( damageRoll(), this );
				if (ch.isAlive() && ch.pos == cell && Dungeon.level.adjacent( pos, cell )) {
					Ballistica trajectory = new Ballistica( ch.pos, ch.pos + i, Ballistica.MAGIC_BOLT );
					WandOfBlastWave.throwChar( ch, trajectory, 2, false, true, getClass() );
					ch.damage( Random.Int( 10, 25 ), this );
					GLog.w( Messages.get( this, "shock", ch.name() ) );
				}
			}
		}
		spend( 2f * TICK );
		Dungeon.observe();
	}

	@Override
	public boolean reset() {
		if (state != PASSIVE) state = WANDERING;
		return true;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HIDDEN, hidden );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		hidden = !bundle.contains( HIDDEN ) || bundle.getBoolean( HIDDEN );
		if (!hidden) {
			state = WANDERING;
			alignment = Alignment.ENEMY;
		}
	}
}

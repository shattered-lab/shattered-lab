/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * Aggregatus: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * A mass of the grudges of dead adventurers. Up close it poisons and weakens. From up to 8 cells away it may
 * shriek: 12-21 damage that ignores armor and 5 turns of paralysis, or 5 turns of slow if dodged. It does not
 * shriek at a target that is already paralysed or slowed. The fork's "real" damage is a plain damage call
 * here, which armor never reduces.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class Aggregatus extends TombMob implements TombMob.Necro {

	{
		spriteClass = TombSprites.AggregatusSprite.class;

		HP = HT = 25;
		defenseSkill = 35;
		EXP = 12;
		maxLvl = 21;

		properties.add( Property.UNDEAD );
	}

	public static final int SHRIEK_RANGE = 8;
	private static final int PARALYSIS = 5;
	private static final int SLOW = 5;

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 9, 18 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (enemy != null && enemy.isAlive()){
			Buff.affect( enemy, Poison.class ).set( 14 );
			Buff.affect( enemy, Weakness.class, 17 );
		}
		return super.attackProc( enemy, damage );
	}

	//whether it could shriek at the target now (half the time it closes in instead)
	public boolean canShriek( Char enemy ){
		if (enemy == null || !enemy.isAlive() || !enemySeen) return false;
		if (Dungeon.level.adjacent( pos, enemy.pos ) || Dungeon.level.distance( pos, enemy.pos ) > SHRIEK_RANGE) return false;
		if (enemy.buff( Paralysis.class ) != null || enemy.buff( Slow.class ) != null) return false;
		return new Ballistica( pos, enemy.pos, Ballistica.STOP_TARGET ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		if (super.canAttack( enemy )) return true;
		return canShriek( enemy ) && Random.Int( 2 ) == 0;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )) return super.doAttack( enemy );

		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( enemy.pos );
			return false;
		} else {
			shriek();
			return true;
		}
	}

	public void onZapComplete() {
		shriek();
		next();
	}

	//the damage source of the shriek
	public static class SoulShriek implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail( Aggregatus.class );
			GLog.n( Messages.get( Aggregatus.class, "shriek_kill" ) );
		}
	}

	protected void shriek() {
		spend( 1f );
		Invisibility.dispel( this );
		Char enemy = this.enemy;
		if (enemy == null) return;

		if (hit( this, enemy, false )) {
			if (Party.isHero(enemy)) GLog.w( Messages.get( this, "shriek_hit" ) );
			enemy.damage( Random.NormalIntRange( 12, 21 ), new SoulShriek() );
			if (enemy.isAlive()) Buff.affect( enemy, Paralysis.class, PARALYSIS );
			if (Dungeon.level.heroFOV[enemy.pos]) {
				CellEmitter.center( enemy.pos ).burst( Speck.factory( Speck.SCREAM ), 5 );
				Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
			}
		} else {
			if (Party.isHero(enemy)) GLog.w( Messages.get( this, "shriek_dodge" ) );
			Buff.affect( enemy, Slow.class, SLOW );
			if (enemy.sprite != null) enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
		}
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * SkullShaman: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.utils.Random;

//"Elder Jackal Shaman": an old shaman that sleeps (passive) until hurt, then zaps with lightning and
//sets you on fire or poisons you. The fork's quest hooks and boss bar are left out.
public class SkullShaman extends Mob {

	{
		spriteClass = NormalSprites.SkullShamanSprite.class;

		HP = HT = Dungeon.depth * Random.NormalIntRange( 1, 3 ) + 80;
		defenseSkill = 8;

		EXP = 6;
		maxLvl = 19;

		state = PASSIVE;

		properties.add( Property.ELECTRIC );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		int roll = Random.Int( 4 ) + 5;
		if (roll >= 6 && enemy.buff( Burning.class ) == null) {
			if (Dungeon.level.flamable[enemy.pos]) {
				GameScene.add( Blob.seed( enemy.pos, 4, Fire.class ) );
			}
			Buff.affect( enemy, Burning.class ).reignite( enemy );
		} else {
			Buff.affect( enemy, Poison.class ).set( (float) (roll - 2) );
		}
		return damage;
	}

	@Override
	public int attackSkill( Char target ) {
		return 22;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 24 );
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 0, 4 );
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )) {
			return super.doAttack( enemy );
		} else if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( enemy.pos );
			return false;
		} else {
			zap();
			return true;
		}
	}

	private void zap() {
		spend( 1f );
		Invisibility.dispel( this );
		Char enemy = this.enemy;
		if (hit( this, enemy, true )) {
			int dmg = Random.NormalIntRange( 3, 10 );
			if (Dungeon.level.water[enemy.pos] && !enemy.flying) {
				dmg = Math.round( dmg * 1.5f );
			}
			enemy.damage( dmg, this );
			enemy.sprite.centerEmitter().burst( SparkParticle.FACTORY, 3 );
			enemy.sprite.flash();
			if (Party.isHero(enemy)) {
				Camera.main.shake( 2, 0.3f );
				if (!enemy.isAlive()) {
					Dungeon.fail( this );
					GLog.n( Messages.get( this, "zap_kill" ) );
				}
			}
		} else {
			enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
		}
	}

	public void onZapComplete() {
		zap();
		next();
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (state == PASSIVE) {
			state = HUNTING;
		}
		super.damage( dmg, src );
	}
}

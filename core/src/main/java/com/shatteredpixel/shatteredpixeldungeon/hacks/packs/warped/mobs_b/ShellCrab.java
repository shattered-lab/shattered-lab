/*
 * Shattered Lab, content pack "Warped: monsters II".
 * ShellCrab: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (without its Shell and shell charge).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Berry;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

//a crab that spits lightning (a miniboss: its shell friend is not ported, so it is not in the spawn rotation)
public class ShellCrab extends Mob {

	private static final float TIME_TO_ZAP = 2f;

	{
		spriteClass = BSprites.ShellCrab.class;

		HP = HT = 20;
		defenseSkill = 22;

		EXP = 6;

		loot = Berry.class;
		lootChance = 0.33f / 4f;

		properties.add( Property.ELECTRIC );
	}

	@Override
	public float spawningWeight() {
		return 0f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 4 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy )
				|| new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {

		if (Dungeon.level.adjacent( pos, enemy.pos )
				|| new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos != enemy.pos) {
			return super.doAttack( enemy );
		}

		spend( TIME_TO_ZAP );

		Invisibility.dispel( this );
		if (hit( this, enemy, true )) {
			int dmg = Random.NormalIntRange( 15, 30 );
			if (Dungeon.level.water[enemy.pos] && !enemy.flying) {
				dmg = Math.round( dmg * 1.5f );
			}
			enemy.damage( dmg, new DM100.LightningBolt() );

			if (enemy.sprite.visible) {
				enemy.sprite.centerEmitter().burst( SparkParticle.FACTORY, 3 );
				enemy.sprite.flash();
			}

			if (Party.isHero(enemy)) {
				PixelScene.shake( 2, 0.3f );
				if (!enemy.isAlive()) {
					Dungeon.fail( this );
					GLog.n( Messages.get( this, "zap_kill" ) );
				}
			}
		} else {
			enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
		}

		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( enemy.pos );
			return false;
		}
		return true;
	}
}

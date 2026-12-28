/*
 * Shattered Lab, content pack "Warped: monsters I".
 * KoboldIcemancer: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from Remixed Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

//A kobold that hurls ice from range and slows what it hits
public class KoboldIcemancer extends Mob {

	public static class IceBolt {}

	{
		spriteClass = MobsASprites.KoboldIcemancerSprite.class;

		HP = HT = 70;
		defenseSkill = 18;

		EXP = 11;
		maxLvl = 21;

		loot = PotionOfFrost.class;
		lootChance = 0.2f;

		properties.add( Property.ICY );
		resistances.add( Grim.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 15, 17 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 11 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )) {
			return super.canAttack( enemy );
		}
		return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )) {
			return super.doAttack( enemy );
		}
		if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
			((MobsASprites.KoboldIcemancerSprite) sprite).zap( enemy.pos );
			return false;
		} else {
			zap();
			return true;
		}
	}

	private void zap() {
		spend( attackDelay() );
		Char enemy = this.enemy;
		if (enemy != null && enemy.isAlive() && hit( this, enemy, true )) {
			enemy.damage( damageRoll(), new IceBolt() );
			if (Random.Int( 2 ) == 0) {
				Buff.prolong( enemy, Slow.class, 1f );
			}
			if (Party.isHero(enemy) && !enemy.isAlive()) {
				Badges.validateDeathFromEnemyMagic();
				Dungeon.fail( this );
				GLog.n( Messages.get( this, "bolt_kill" ) );
			}
		} else if (enemy != null && enemy.sprite != null) {
			enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
		}
	}

	public void onZapComplete() {
		zap();
		next();
	}
}

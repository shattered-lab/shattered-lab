/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * Mayfly: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

//A harmless flier that keeps its distance and heals the monsters near it
public class Mayfly extends Mob {

	{
		spriteClass = GoldSprites.MayflySprite.class;

		HP = HT = 12;
		defenseSkill = 4;

		EXP = 2;
		maxLvl = 8;

		baseSpeed = 0.5f;
		flying = true;

		loot = Generator.Category.SEED;
		lootChance = 0.5f;
	}

	private static final int RANGE = 3;

	@Override
	public int damageRoll() {
		return 0;
	}

	private int healRoll() {
		return Random.NormalIntRange( 2, 4 );
	}

	private boolean inRange( int cell ) {
		return Dungeon.level.distance( pos, cell ) <= RANGE;
	}

	private boolean alone() {
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob != this && mob.isAlive() && inRange( mob.pos )) return false;
		}
		return true;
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
	}

	public void onZapComplete() {
		zap();
		next();
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		if (!isAlive()) return result;

		boolean alone = alone();
		if (alone && HP < HT) {
			GoldUtil.heal( this, Random.NormalIntRange( 0, 1 ) );
		} else if (buff( Corruption.class ) != null || buff( ScrollOfSirensSong.Enthralled.class ) != null) {
			//as an ally it heals the hero
			if (Dungeon.hero != null && inRange( Dungeon.hero.pos ) && fieldOfView != null && fieldOfView[Dungeon.hero.pos]) {
				if (GoldUtil.heal( Dungeon.hero, healRoll() ) > 0 && sprite != null && sprite.visible) {
					sprite.zap( Dungeon.hero.pos );
				}
			}
		} else if (state == HUNTING && fieldOfView != null) {
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (mob != this && mob.isAlive() && mob.alignment == Alignment.ENEMY
						&& mob.HP < mob.HT && inRange( mob.pos ) && fieldOfView[mob.pos]) {
					GoldUtil.heal( mob, healRoll() );
					if (sprite != null && sprite.visible) {
						sprite.zap( mob.pos );
					}
					break;
				}
			}
		}
		return result;
	}

	@Override
	public int attackSkill( Char target ) {
		return 8;
	}

	@Override
	protected boolean getCloser( int target ) {
		if (state == HUNTING && enemy != null && Dungeon.level.distance( pos, enemy.pos ) <= 2) {
			return enemySeen && getFurther( target );
		} else {
			return super.getCloser( target );
		}
	}

	@Override
	public void aggro( Char ch ) {
		if (ch == null || fieldOfView == null || fieldOfView[ch.pos]) {
			super.aggro( ch );
		}
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return !alone() && inRange( enemy.pos ) && !Dungeon.level.adjacent( pos, enemy.pos )
				&& new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 0, 2 );
	}
}

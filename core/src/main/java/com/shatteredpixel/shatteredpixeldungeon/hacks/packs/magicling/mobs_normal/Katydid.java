/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * Katydid: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

//"Poison Spraying Flower": a frail plant that sprays bleeding venom from two cells away and backs off
public class Katydid extends Mob {

	{
		spriteClass = NormalSprites.KatydidSprite.class;

		HP = HT = 4;
		defenseSkill = 16;

		EXP = 3;
		maxLvl = 10;

		loot = Generator.Category.SEED;
		lootChance = 0.4f;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 1, 2 );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 4 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 10;
	}

	public void onZapComplete() {
		onAttackComplete();
		next();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return Dungeon.level.distance( pos, enemy.pos ) <= 2
				&& !Dungeon.level.adjacent( pos, enemy.pos )
				&& new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (damage > 0 && Random.Int( 4 ) == 0) {
			Buff.affect( enemy, Bleeding.class ).set( damage / 2f );
		}
		return damage;
	}

	@Override
	protected boolean getCloser( int target ) {
		if (state == HUNTING && Dungeon.level.distance( pos, target ) <= 2) {
			return enemySeen && getFurther( target );
		}
		return super.getCloser( target );
	}

	@Override
	public void aggro( Char ch ) {
		//cannot be aggroed to something it can't see
		if (ch == null || fieldOfView == null || fieldOfView[ch.pos]) {
			super.aggro( ch );
		}
	}
}

/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Rat mage: a rat with a small staff. It bites up close and casts a magic bolt (2-5) at up to 6 cells.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

public class RatMage extends Rat {

	public static final int RANGE = 6;

	{
		spriteClass = RatCitySprites.Mage.class;

		HP = HT = 10;
		defenseSkill = 4;
		EXP = 3;
		maxLvl = 12;
	}

	//the damage source of the bolts (also the Multirat's)
	public static class MagicBolt {}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 1, 3 );
	}

	@Override
	public int attackSkill( Char target ){
		return 11;
	}

	@Override
	protected boolean canAttack( Char enemy ){
		return super.canAttack( enemy ) || (Dungeon.level.distance( pos, enemy.pos ) <= RANGE
				&& new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos);
	}

	@Override
	protected boolean doAttack( final Char enemy ){
		if (Dungeon.level.adjacent( pos, enemy.pos )) return super.doAttack( enemy );
		if (sprite != null && sprite.parent != null && (sprite.visible || enemy.sprite.visible)){
			sprite.attack( enemy.pos, () -> {
				sprite.idle();
				MagicMissile.boltFromChar( sprite.parent, MagicMissile.MAGIC_MISSILE, sprite, enemy.pos, () -> {
					cast( enemy );
					next();
				} );
			} );
			return false;
		}
		cast( enemy );
		return true;
	}

	private void cast( Char enemy ){
		Invisibility.dispel( this );
		spend( attackDelay() );
		if (enemy.isAlive() && hit( this, enemy, true )){
			enemy.damage( Random.NormalIntRange( 2, 5 ), new MagicBolt() );
			if (Party.isHero(enemy) && !enemy.isAlive()) Dungeon.fail( this );
		}
	}
}

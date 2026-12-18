/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Rat archer: a rat with a crude bow. It bites up close and shoots arrows at up to 6 cells, across the
 * chasms of Rat City.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.watabou.utils.Random;

public class RatArcher extends Rat {

	public static final int RANGE = 6;

	{
		spriteClass = RatCitySprites.Archer.class;

		HP = HT = 12;
		defenseSkill = 5;
		EXP = 3;
		maxLvl = 12;
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 2, 5 );
	}

	@Override
	public int attackSkill( Char target ){
		return 12;
	}

	@Override
	protected boolean canAttack( Char enemy ){
		return super.canAttack( enemy ) || (Dungeon.level.distance( pos, enemy.pos ) <= RANGE
				&& new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos);
	}

	@Override
	protected boolean doAttack( final Char enemy ){
		if (Dungeon.level.adjacent( pos, enemy.pos )) return super.doAttack( enemy );
		if (sprite != null && sprite.parent != null && (sprite.visible || enemy.sprite.visible)){
			sprite.attack( enemy.pos, () -> {
				sprite.idle();
				Item arrow = new Item();
				arrow.image = ItemSpriteSheet.SPIRIT_ARROW;
				((MissileSprite) sprite.parent.recycle( MissileSprite.class )).reset( sprite, enemy.pos, arrow, () -> {
					shoot( enemy );
					next();
				} );
			} );
			return false;
		}
		shoot( enemy );
		return true;
	}

	private void shoot( Char enemy ){
		if (enemy.isAlive()) attack( enemy );
		Invisibility.dispel( this );
		spend( attackDelay() );
	}
}

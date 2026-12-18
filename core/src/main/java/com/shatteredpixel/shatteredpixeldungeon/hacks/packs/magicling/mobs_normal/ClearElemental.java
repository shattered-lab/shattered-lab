/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * ClearElemental: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//"Pure Crystal Element": a flier that no longer hurts anyone. It keeps its distance and, the longer it
//casts, the more likely it releases confusion gas on its target. Quiet until woken.
public class ClearElemental extends Mob {

	{
		spriteClass = NormalSprites.ClearElementalSprite.class;

		HP = HT = 16;
		defenseSkill = 2;

		EXP = 8;
		maxLvl = 7;

		flying = true;
		state = HUNTING;

		immunities.add( CorrosiveGas.class );

		loot = Generator.Category.MISSILE;
		lootChance = 0.5f;
	}

	private int combo = 0;

	@Override
	public int attackSkill( Char target ) {
		return 7;
	}

	@Override
	public int damageRoll() {
		return 0;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return !Dungeon.level.adjacent( pos, enemy.pos )
				&& new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.attack( enemy.pos );
			return false;
		}
		zap();
		return true;
	}

	private void zap() {
		spend( 3f );
		combo++;
		int effect = Random.Int( 4 ) + combo;
		if (effect >= 4 && enemy != null && enemy.buff( Burning.class ) == null) {
			GameScene.add( Blob.seed( enemy.pos, 45, ConfusionGas.class ) );
		}
	}

	public void onZapComplete() {
		zap();
		next();
	}

	@Override
	protected boolean getCloser( int target ) {
		combo = 0; //if it is moving, it isn't casting
		if (state == HUNTING) {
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

	@Override
	public Item createLoot() {
		Item drop = super.createLoot();
		if (drop instanceof MissileWeapon) {
			//half quantity, rounded up
			drop.quantity( (drop.quantity() + 1) / 2 );
		}
		return drop;
	}

	private static final String COMBO = "combo";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( COMBO, combo );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		combo = bundle.getInt( COMBO );
	}
}

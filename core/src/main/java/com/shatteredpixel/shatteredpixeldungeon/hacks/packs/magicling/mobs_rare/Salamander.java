/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * Salamander: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//rare variant of the poison spraying flower (magicling_mobs_normal): a nimble little dragon that spits from
//two or three cells away and keeps its distance. The longer it hits you without having to move, the worse
//its poison gets, up to setting you on fire.
public class Salamander extends Mob {

	{
		spriteClass = RareSprites.SalamanderSprite.class;

		HP = HT = 5;
		defenseSkill = 25;

		EXP = 5;
		maxLvl = 10;

		loot = Generator.Category.SEED;
		lootChance = 0.5f;
	}

	private int combo = 0;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 4 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 16;
	}

	//its spit is its attack: it lands through the sprite's bolt
	public void onZapComplete() {
		onAttackComplete();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return Dungeon.level.distance( pos, enemy.pos ) <= 3
				&& !Dungeon.level.adjacent( pos, enemy.pos )
				&& new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		combo++;
		int effect = Random.Int( 4 ) + combo;
		if (effect > 2) {
			if (effect >= 6 && enemy.buff( Burning.class ) == null) {
				if (Dungeon.level.flamable[enemy.pos]) {
					GameScene.add( Blob.seed( enemy.pos, 4, Fire.class ) );
				}
				Buff.affect( enemy, Burning.class ).reignite( enemy );
			} else {
				Buff.affect( enemy, Poison.class ).set( effect - 2 );
			}
		}
		return damage;
	}

	@Override
	protected boolean getCloser( int target ) {
		combo = 0;
		if (state == HUNTING && Dungeon.level.distance( pos, target ) <= 3) {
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

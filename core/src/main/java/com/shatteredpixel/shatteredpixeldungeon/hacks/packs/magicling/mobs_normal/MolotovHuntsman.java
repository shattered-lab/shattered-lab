/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * MolotovHuntsman: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//"Blood Moon Flame Bounty Hunter": a mad hunter, asleep until disturbed, who throws fire bombs from range
//and shouts as it fights
public class MolotovHuntsman extends Mob {

	{
		spriteClass = NormalSprites.MolotovHuntsmanSprite.class;

		HP = HT = 25;
		defenseSkill = 10;

		EXP = 15;
		maxLvl = 25;

		state = SLEEPING;
		baseSpeed = 0.5625f;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (Random.Int( 11 ) > 7 && sprite != null) {
			sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "attack_msg_" + Random.IntRange( 1, 10 ) ) );
		}
		damage = super.attackProc( enemy, damage );

		//a burst of fire on the target and all cells around it
		int center = enemy.pos;
		CellEmitter.center( center ).burst( BlastParticle.FACTORY, 30 );
		GameScene.add( Blob.seed( center, 2, Fire.class ) );
		for (int offset : PathFinder.NEIGHBOURS9) {
			int cell = center + offset;
			if (!Dungeon.level.solid[cell]) {
				GameScene.add( Blob.seed( cell, 2, Fire.class ) );
			}
		}
		return damage;
	}

	@Override
	public int attackSkill( Char target ) {
		return 56;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return !Dungeon.level.adjacent( pos, enemy.pos )
				&& new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 7, 12 );
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		if (cause != Chasm.class && sprite != null) {
			sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "death_msg_" + Random.IntRange( 1, 8 ) ) );
		}
	}

	@Override
	protected boolean getCloser( int target ) {
		if (state == HUNTING) {
			return enemySeen && getFurther( target );
		}
		return super.getCloser( target );
	}
}

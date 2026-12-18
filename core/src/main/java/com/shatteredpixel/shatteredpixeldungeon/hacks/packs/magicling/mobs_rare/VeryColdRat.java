/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * VeryColdRat: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.FrostBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//rare variant of the frost magic rat (magicling_mobs_normal), "glacial rat": hitting it freezes the air
//around it, its bites may freeze and cost it a little of its own health. When it first drops to 0 health it
//does not die: it stands still, untouchable, for 5 turns while the cold gathers (DeadBombTime, a 5 point
//shield that melts by 1 a turn), then dies and leaves a lit frost bomb.
public class VeryColdRat extends Mob {

	public static final int RAGE_TURNS = 5;

	protected boolean hasRaged = false;

	{
		spriteClass = RareSprites.GlacialRatSprite.class;

		HP = HT = 70;
		defenseSkill = 5;

		EXP = 8;
		maxLvl = 16;

		baseSpeed = 1.5f;

		loot = FrozenCarpaccio.class;
		lootChance = 1f;

		properties.add( Property.ICY );
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return super.isInvulnerable( effect ) || buff( DeadBombTime.class ) != null;
	}

	@Override
	public synchronized boolean isAlive() {
		if (super.isAlive()) {
			return true;
		} else {
			if (!hasRaged) {
				triggerEnrage();
			}
			return !buffs( DeadBombTime.class ).isEmpty();
		}
	}

	protected void triggerEnrage() {
		hasRaged = true;
		Buff.affect( this, DeadBombTime.class ).setShield( RAGE_TURNS );
		if (sprite != null) {
			sprite.showStatusWithIcon( CharSprite.NEGATIVE, Integer.toString( RAGE_TURNS ), FloatingText.SHIELDING );
			if (Dungeon.level.heroFOV[pos]) {
				SpellSprite.show( this, SpellSprite.BERSERK );
			}
		}
		spend( TICK );
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		PathFinder.buildDistanceMap( pos, BArray.not( Dungeon.level.solid, null ), 1 );
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] < Integer.MAX_VALUE) {
				GameScene.add( Blob.seed( i, 20, Freezing.class ) );
			}
		}
		return super.defenseProc( enemy, damage );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (Random.Float() <= 0.25f) {
			Buff.affect( enemy, Frost.class, 6f );
		}
		//the cold costs it 5% of its health with every bite
		damage( (int) (HT * 0.05f), this );
		return super.attackProc( enemy, damage );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 15, 25 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 3 );
	}

	//the last turns of a glacial rat at 0 health: it can't be hurt, and when the shield is gone it dies and
	//bursts like a frost bomb
	public static class DeadBombTime extends ShieldBuff {

		{
			type = buffType.POSITIVE;
		}

		@Override
		public boolean act() {
			if (target instanceof Mob) {
				((Mob) target).state = ((Mob) target).PASSIVE;
			}

			if (target.HP > 0) {
				detach();
				return true;
			}

			absorbDamage( 1 );

			if (shielding() <= 0) {
				target.die( null );
			}

			spend( TICK );
			return true;
		}

		@Override
		public void detach() {
			boolean wasOn = target != null && target.buff( DeadBombTime.class ) == this;
			super.detach();
			if (wasOn && Dungeon.level != null) {
				//as in the fork, the fuse burns out at once: the bomb goes off this turn
				FrostBomb bomb = new FrostBomb();
				bomb.fuse = new Bomb.Fuse().ignite( bomb );
				Actor.add( bomb.fuse );
				Dungeon.level.drop( bomb, target.pos ).sprite.drop();
			}
		}

		@Override
		public int icon() {
			return BuffIndicator.FROST;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 0x0000FF ); //the fork's Window.BLUE_COLOR
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", shielding() );
		}
	}

	private static final String HAS_RAGED = "has_raged";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HAS_RAGED, hasRaged );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		hasRaged = bundle.getBoolean( HAS_RAGED );
	}
}

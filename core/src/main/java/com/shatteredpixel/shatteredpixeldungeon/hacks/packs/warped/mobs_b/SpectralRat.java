/*
 * Shattered Lab, content pack "Warped: monsters II".
 * SpectralRat: ported from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

//a very fast ghost rat that hurls shadow bolts (a miniboss: not in the spawn rotation)
public class SpectralRat extends Mob {

	private static final float TIME_TO_ZAP = 1f;

	{
		spriteClass = BSprites.SpectralRat.class;
		baseSpeed = 4f;

		HP = HT = 80 + (Dungeon.depth * 3);
		defenseSkill = 2;

		EXP = 0;

		properties.add( Property.UNDEAD );
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( Math.max( 1, Dungeon.depth / 2 ), Math.max( 2, Dungeon.depth ) );
	}

	@Override
	public int attackSkill( Char target ) {
		return 50;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )) {
			return super.doAttack( enemy );
		}
		spend( TIME_TO_ZAP );

		boolean visible = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos];
		if (visible && sprite != null) {
			sprite.zap( enemy.pos );
			return false;
		}
		zap();
		return true;
	}

	private void zap() {
		if (enemy == null) return;
		if (hit( this, enemy, true )) {
			enemy.damage( Random.NormalIntRange( 20, 45 ), this );

			if (Party.isHero(enemy) && Random.Int( 5 ) == 0) {
				Buff.prolong( enemy, Weakness.class, Weakness.DURATION );
			}

			if (!enemy.isAlive() && Party.isHero(enemy)) {
				Dungeon.fail( this );
				GLog.n( Messages.get( this, "bolt_kill" ) );
			}
		} else if (enemy.sprite != null) {
			enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
		}
	}

	public void onZapComplete() {
		zap();
		next();
	}
}

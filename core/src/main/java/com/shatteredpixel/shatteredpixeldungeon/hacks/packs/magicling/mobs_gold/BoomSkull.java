/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * BoomSkull: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//A flying skull that always finds the hero and blows itself up next to them
public class BoomSkull extends Mob {

	{
		spriteClass = GoldSprites.SkullSprite.class;

		HP = HT = 15;
		defenseSkill = 0;

		viewDistance = 30;
		flying = true;
	}

	@Override
	protected boolean act() {
		if (alignment == Alignment.ENEMY && Dungeon.hero() != null && Dungeon.hero().isAlive()) {
			beckon( Dungeon.hero().pos );
		}
		return super.act();
	}

	//the explosion is its attack
	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		die( this );
		return true;
	}

	@Override
	public void die( Object cause ) {
		boolean wasAlive = isAlive();
		super.die( cause );
		if (!wasAlive) return;

		for (int i : PathFinder.NEIGHBOURS9) {
			int cell = pos + i;
			if (cell < 0 || cell >= Dungeon.level.length()) continue;
			Char ch = Char.findChar( cell );
			if (ch != null && ch != this && ch.alignment != Alignment.ALLY) {
				ch.damage( Math.max( 0, damageRoll() - ch.drRoll() ), this );
				if (ch.isAlive() && i != 0) {
					Ballistica trajectory = new Ballistica( ch.pos, ch.pos + i, Ballistica.MAGIC_BOLT );
					WandOfBlastWave.throwChar( ch, trajectory, 4, false, true, getClass() );
				}
				if (ch.isAlive() && ch == enemy) {
					Buff.affect( ch, Vertigo.class, 3f );
				}
			}
			if (Dungeon.level.heroFOV[cell]) {
				CellEmitter.center( cell ).burst( BlastParticle.FACTORY, 5 );
			}
		}
	}

	@Override
	public int attackSkill( Char target ) {
		return 1000;
	}

	@Override
	public int damageRoll() {
		return Random.Int( Dungeon.hero().lvl * 2 + 4, Dungeon.hero().lvl * 3 + 5 );
	}
}

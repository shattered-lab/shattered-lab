/*
 * Shattered Lab, content pack "Warped: monsters II".
 * MossySkeleton: ported from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//a huge, mossy skeleton from Warped's battle field (a miniboss: not in the spawn rotation)
public class MossySkeleton extends Mob {

	{
		spriteClass = BSprites.MossySkeleton.class;

		HP = HT = 35 + 10 * Random.NormalIntRange( 7, 10 );
		defenseSkill = 15;

		EXP = 12;

		loot = Dewdrop.class;
		lootChance = 0.5f;

		properties.add( Property.UNDEAD );
		properties.add( Property.INORGANIC );
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * 1.5f;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 45 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 28;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 27 );
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );

		if (cause == Chasm.class) return;

		boolean heroKilled = false;
		for (int i = 0; i < PathFinder.NEIGHBOURS8.length; i++) {
			Char ch = findChar( pos + PathFinder.NEIGHBOURS8[i] );
			if (ch != null && ch.isAlive()) {
				int damage = Math.max( 0, Random.NormalIntRange( 3, 8 ) - Random.IntRange( 0, ch.drRoll() / 2 ) );
				ch.damage( damage, this );
				if (Party.isHero(ch) && !ch.isAlive()) heroKilled = true;
			}
		}

		if (Dungeon.level.heroFOV[pos]) {
			Sample.INSTANCE.play( Assets.Sounds.BONES );
		}

		if (heroKilled) {
			Dungeon.fail( this );
			GLog.n( Messages.get( this, "explo_kill" ) );
		}
	}
}

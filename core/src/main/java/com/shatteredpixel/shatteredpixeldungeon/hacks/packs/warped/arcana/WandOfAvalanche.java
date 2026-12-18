/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * WandOfAvalanche: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

public class WandOfAvalanche extends DamageWand {

	{
		image = ArcanaSheet.WAND_AVALANCHE;

		//no STOP_TARGET: the avalanche flies over whoever is in the way and comes down on the wall behind them
		collisionProperties = Ballistica.STOP_SOLID;
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 8 + 3 * lvl;
	}

	@Override
	public void onZap(Ballistica bolt) {

		SpatialSound.play(Assets.Sounds.ROCKS, bolt.collisionPos);

		int level = buffedLvl();
		int size = 1 + level / 3;

		PathFinder.buildDistanceMap(bolt.collisionPos, BArray.not(Dungeon.level.solid, null), size);

		for (int c = 0; c < Dungeon.level.length(); c++) {
			int d = PathFinder.distance[c];
			if (d == Integer.MAX_VALUE) continue;

			Char ch = Actor.findChar(c);
			if (ch != null) {
				//and it falls off with distance from the impact
				ch.damage(damageRoll() + (size - d) * 2, this);
				wandProc(ch, chargesPerCast());

				if (ch.isAlive() && Random.Int(2 + d) == 0) {
					Buff.prolong(ch, Paralysis.class, Random.IntRange(2, 4));
				}
			}

			if (Dungeon.level.heroFOV[c]) {
				CellEmitter.get(c).start(Speck.factory(Speck.ROCK), 0.07f, 3 + size - d);
			}
		}

		PixelScene.shake(3, 0.3f);

		if (!curUser.isAlive()) {
			Dungeon.fail(this);
		}
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.EARTH, curUser.sprite, bolt.collisionPos, callback);
		SpatialSound.play(Assets.Sounds.ZAP, curUser);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		int level = Math.max(0, buffedLvl());
		float procChance = (level + 1f) / (level + 3f) * procChanceMultiplier(attacker);
		if (Random.Float() < procChance) {
			Buff.prolong(defender, Paralysis.class, Random.IntRange(1, 3));
		}
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(0x664400);
		particle.am = 0.6f;
		particle.setLifespan(1f);
		particle.acc.set(0, 30);
		particle.setSize(1f, 3f);
		particle.shuffleXY(1f);
	}
}

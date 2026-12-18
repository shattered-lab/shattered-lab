/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * WandOfFirebolt: from Warped Pixel Dungeon (GabriWar, GPLv3).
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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.ColorMath;

public class WandOfFirebolt extends DamageWand {

	{
		image = ArcanaSheet.WAND_FIREBOLT;

		collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;
	}

	@Override
	public int min(int lvl) {
		return 1 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 8 + lvl * lvl;
	}

	@Override
	public void onZap(Ballistica bolt) {

		for (int i = 1; i < bolt.dist; i++) {
			int c = bolt.path.get(i);
			if (Dungeon.level.flamable[c]) {
				GameScene.add(Blob.seed(c, 1, Fire.class));
			}
		}

		GameScene.add(Blob.seed(bolt.collisionPos, 1, Fire.class));

		Char ch = Actor.findChar(bolt.collisionPos);
		if (ch != null) {
			ch.damage(damageRoll(), this);
			Buff.affect(ch, Burning.class).reignite(ch);
			ch.sprite.emitter().burst(FlameParticle.FACTORY, 5);
			wandProc(ch, chargesPerCast());

			if (!curUser.isAlive()) {
				Dungeon.fail(this);
			}
		}
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.FIRE, curUser.sprite, bolt.collisionPos, callback);
		SpatialSound.play(Assets.Sounds.ZAP, curUser);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		int level = Math.max(0, buffedLvl());
		float procChance = (level + 1f) / (level + 3f) * procChanceMultiplier(attacker);
		if (Random.Float() < procChance) {
			Buff.affect(defender, Burning.class).reignite(defender);
		}
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(ColorMath.random(0xFF7700, 0xFFCC00));
		particle.am = 0.6f;
		particle.setLifespan(0.7f);
		particle.acc.set(0, -40);
		particle.setSize(0.5f, 3f);
		particle.shuffleXY(1.5f);
	}
}

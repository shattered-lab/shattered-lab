// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;

public class DM720Sprite extends MobSprite {
	private Animation charge;
	private Animation slam;

	private Emitter superchargeSparks;

	public DM720Sprite() {
		super();

		texture("sprites/packs/magicling_bosses/dm720.png");

		updateChargeState(false);
	}

	public void attack(int cell) {
		if (!Dungeon.level.adjacent(cell, this.ch.pos)) {
			((MissileSprite) this.parent.recycle(MissileSprite.class))
			    .reset(this.ch.pos, cell, new Tengu.BombAbility.BombItem(), new Callback() {
				    public void call() {
					    DM720Sprite.this.ch.onAttackComplete();
				    }
			    });
			this.play(this.attack);
			this.turnTo(this.ch.pos, cell);
		} else {
			super.attack(cell);
		}
	}

	public void updateChargeState(boolean enraged) {
		if (superchargeSparks != null)
			superchargeSparks.on = enraged;

		int c = enraged ? 11 : 0;

		TextureFilm frames = new TextureFilm(texture, 22, 20);

		idle = new Animation(enraged ? 15 : 10, true);
		idle.frames(frames, c, c + 1);

		run = new Animation(enraged ? 15 : 10, true);
		run.frames(frames, c, c + 2);

		attack = new Animation(15, false);
		attack.frames(frames, c + 3, c + 4, c + 5);

		//unaffected by enrage state

		if (charge == null) {
			charge = new Animation(4, true);
			charge.frames(frames, 0, 11);

			slam = attack.clone();

			zap = new Animation(15, false);
			zap.frames(frames, 6, 7, 7, 6);

			die = new Animation(20, false);
			die.frames(frames, 0, 10, 0, 10, 0, 10, 0, 10, 0, 10, 0, 10, 0, 10, 0, 10, 0, 10, 0, 10);
		}

		if (curAnim != charge)
			play(idle);
	}

	public void zap(int cell) {
		turnTo(ch.pos, cell);
		play(zap);

		MagicMissile.boltFromChar(parent, MagicMissile.POISON, this, cell, new Callback() {
			@Override
			public void call() {
				((NewDM720) ch).onZapComplete();
			}
		});
		Sample.INSTANCE.play(Assets.Sounds.GAS);
	}

	public void charge() { play(charge); }

	public void slam(int cell) {
		turnTo(ch.pos, cell);
		play(slam);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		Camera.main.shake(3, 0.7f);
	}

	@Override
	public void onComplete(Animation anim) {
		if (anim == zap || anim == slam) {
			idle();
		}

		if (anim == slam) {
			((NewDM720) ch).onSlamComplete();
		}

		super.onComplete(anim);

		if (anim == die) {
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			emitter().burst(BlastParticle.FACTORY, 100);
			killAndErase();
		}
	}

	@Override
	public void place(int cell) {
		if (parent != null)
			parent.bringToFront(this);
		super.place(cell);
	}

	@Override
	public void link(Char ch) {
		super.link(ch);

		superchargeSparks = emitter();
		superchargeSparks.autoKill = false;
		superchargeSparks.pour(SparkParticle.STATIC, 0.05f);
		superchargeSparks.on = false;

		if (ch instanceof NewDM720 && ((NewDM720) ch).isSupercharged()) {
			updateChargeState(true);
		}
	}

	@Override
	public void update() {
		super.update();

		if (superchargeSparks != null) {
			superchargeSparks.visible = visible;
		}
	}

	@Override
	public void die() {
		super.die();
		if (superchargeSparks != null) {
			superchargeSparks.on = false;
		}
	}

	@Override
	public void kill() {
		super.kill();
		if (superchargeSparks != null) {
			superchargeSparks.killAndErase();
		}
	}

	@Override
	public int blood() {
		return 0xFFFFFF88;
	}
}

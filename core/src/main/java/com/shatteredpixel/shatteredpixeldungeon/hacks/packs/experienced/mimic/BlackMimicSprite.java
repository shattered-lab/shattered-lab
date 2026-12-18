/*
 * Shattered Lab, content pack "Experienced: Black Mimic".
 * BlackMimicSprite: from Experienced Pixel Dungeon Redone (TrashboxBobylev, GPLv3),
 * based on Shattered Pixel Dungeon (Evan Debenham, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;

public class BlackMimicSprite extends MobSprite {

	public static final String TEXTURE = "sprites/packs/experienced_black_mimic/black_mimic.png";

	protected Animation hiding;
	protected Animation slam;
	protected Animation throww;

	private Emitter superchargeSparks;
	private boolean exploded = false;

	{
		//adjust shadow slightly to account for 1 empty bottom pixel
		perspectiveRaise = 5 / 16f;
		shadowWidth = 1f;
		shadowOffset = -0.4f;
	}

	public BlackMimicSprite() {
		super();

		texture(TEXTURE);

		TextureFilm frames = new TextureFilm(texture, 16, 16);

		hiding = new Animation(1, true);
		hiding.frames(frames, 1, 1, 1, 1, 1, 2);

		idle = new Animation(5, true);
		idle.frames(frames, 3, 3, 3, 4, 4);

		run = new Animation(10, true);
		run.frames(frames, 3, 4, 5, 6, 6, 5, 4);

		attack = new Animation(10, false);
		attack.frames(frames, 3, 7, 8, 9);

		throww = attack.clone();
		zap = attack.clone();
		slam = new Animation(15, false);
		slam.frames(frames, 0, 0, 0, 0, 0, 1, 1, 1, 1);

		die = new Animation(5, false);
		die.frames(frames, 10, 11, 12);

		play(idle);
	}

	public void throww(int cell) {
		turnTo(ch.pos, cell);
		play(throww);
		Sample.INSTANCE.play(Assets.Sounds.MIMIC);
		PixelScene.shake(3, 0.7f);
	}

	@Override
	public void zap(int cell) {
		turnTo(ch.pos, cell);
		play(zap);

		MagicMissile.boltFromChar(parent,
				MagicMissile.CORROSION,
				this,
				cell,
				new Callback() {
					@Override
					public void call() {
						((BlackMimic) ch).onZapComplete();
					}
				});
		Sample.INSTANCE.play(Assets.Sounds.PUFF);
	}

	public void slam(int cell) {
		turnTo(ch.pos, cell);
		play(slam);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		PixelScene.shake(10, 0.7f);
	}

	@Override
	public void onComplete(Animation anim) {
		if (anim == zap || anim == slam || anim == throww) {
			idle();
		}

		if (anim == slam) {
			((BlackMimic) ch).onSlamComplete();
		}

		if (anim == throww) {
			((BlackMimic) ch).onThrowComplete();
		}

		super.onComplete(anim);

		if (anim == die && !exploded) {
			exploded = true;
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			emitter().burst(BlastParticle.FACTORY, 100);
			killAndErase();
		}
	}

	@Override
	public void place(int cell) {
		if (parent != null) parent.bringToFront(this);
		super.place(cell);
	}

	@Override
	public void link(Char ch) {
		super.link(ch);
		if (ch instanceof BlackMimic && ((BlackMimic) ch).isCopy) {
			hardlight(0x333333);
			alpha(0.75f);
		}

		superchargeSparks = emitter();
		superchargeSparks.autoKill = false;
		superchargeSparks.pour(SparkParticle.STATIC, 0.05f);
		superchargeSparks.on = false;

		if (ch instanceof BlackMimic && ((BlackMimic) ch).isSupercharged()) {
			superchargeSparks.on = true;
		}
	}

	@Override
	public void resetColor() {
		super.resetColor();
		if (ch instanceof BlackMimic && ((BlackMimic) ch).isCopy) {
			hardlight(0x333333);
			alpha(0.75f);
		}
	}

	@Override
	public void update() {
		super.update();

		if (superchargeSparks != null) {
			superchargeSparks.visible = visible;
			if (ch instanceof BlackMimic
					&& ((BlackMimic) ch).isSupercharged() != superchargeSparks.on) {
				superchargeSparks.on = ((BlackMimic) ch).isSupercharged();
			}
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
}

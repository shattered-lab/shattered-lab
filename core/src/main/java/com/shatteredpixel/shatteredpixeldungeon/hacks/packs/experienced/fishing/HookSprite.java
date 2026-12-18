/*
 * Shattered Lab, content pack "Experienced: fishing & smithing".
 * HookSprite: from Experienced Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon.
 * A bobbing float; one frame per rod tier (sprites/packs/experienced_fishing/hooks.png, 7x15).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.AlphaTweener;

public class HookSprite extends CharSprite {

	private Animation[] tierIdles = new Animation[7];

	public HookSprite() {
		super();

		texture("sprites/packs/experienced_fishing/hooks.png");

		TextureFilm frames = new TextureFilm(texture, 7, 15);

		for (int i = 1; i <= 6; i++){
			tierIdles[i] = new Animation(1, true);
			tierIdles[i].frames(frames, i - 1);
		}
		updateTier(1);
	}

	@Override
	public void turnTo(int from, int to) {
		//do nothing
	}

	@Override
	public void die() {
		super.die();
		//cancels the die animation and fades out at once
		play(idle, true);
		if (parent != null) {
			parent.add(new AlphaTweener(this, 0, 1.25f) {
				@Override
				protected void onComplete() {
					HookSprite.this.killAndErase();
					parent.erase(this);
				}
			});
		}
	}

	@Override
	public void linkVisuals(Char ch) {
		if (ch instanceof Hook) updateTier(((Hook) ch).tier);
	}

	public void updateTier(int tier){
		tier = Math.max(1, Math.min(6, tier));

		idle = tierIdles[tier];
		run = idle.clone();
		attack = idle.clone();
		die = idle.clone();

		//always render first
		if (parent != null) {
			parent.sendToBack(this);
		}

		resetColor();
		if (ch != null) place(ch.pos);
		idle();
	}

	private float baseY = Float.NaN;

	@Override
	public void place(int cell) {
		super.place(cell);
		baseY = y;
	}

	@Override
	public void update() {
		super.update();
		if (!paused){
			if (Float.isNaN(baseY)) baseY = y;
			y = baseY + (float) Math.sin(Game.timeTotal) * 3;
			shadowOffset = 0.25f - 0.8f*(float) Math.sin(Game.timeTotal) * 3;
		}
	}
}

/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * Sprouting: from Warped Pixel Dungeon (GabriWar, GPLv3), originally Overgrown Pixel Dungeon's.
 * Halves movement speed (WarpedHooks.speed) and leaves high grass on the cells its target walks off.
 * The fork grew the grass from Char.move; here the buff looks each turn at where its target was.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Sprouting extends Buff {

	public static final int DURATION = 10;

	private int left = DURATION;
	private int was = -1;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	public void renew() {
		left = DURATION;
	}

	@Override
	public boolean act() {
		if (was != -1 && was != target.pos && was < Dungeon.level.length()
				&& (Dungeon.level.map[was] == Terrain.GRASS || Dungeon.level.map[was] == Terrain.EMPTY)) {
			Level.set(was, Terrain.HIGH_GRASS);
			GameScene.updateMap(was);
		}
		was = target.pos;
		if (--left < 0) detach();
		else spend(TICK);
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.ROOTS;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0.4f, 1f, 0.4f);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - left) / (float) DURATION);
	}

	@Override
	public String desc() {
		return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this, "desc", left);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("left", left);
		bundle.put("was", was);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		left = bundle.getInt("left");
		was = bundle.getInt("was");
	}
}

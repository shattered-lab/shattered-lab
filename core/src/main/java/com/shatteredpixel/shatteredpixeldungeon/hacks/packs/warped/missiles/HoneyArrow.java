/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * HoneyArrow: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Tier 1, single use; shatters and lets an angry bee out where it lands.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bee;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class HoneyArrow extends MissileWeapon {

	{
		image = MissileSheet.HONEY_ARROW;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.2f;

		bones = false;

		tier = 1;
		baseUses = 1;
		sticky = false;
	}

	@Override
	public int defaultQuantity() {
		return 2;
	}

	@Override
	protected void onThrow(int cell) {
		Char enemy = Actor.findChar(cell);
		if (enemy == null || enemy == curUser) {
			shatter(cell);
		} else {
			super.onThrow(cell);
		}
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		shatter(defender.pos);
		return super.proc(attacker, defender, damage);
	}

	//spawns an angry bee on or next to the given position, as a honeypot does
	private void shatter(int pos) {
		if (Dungeon.level.heroFOV[pos]) {
			SpatialSound.play(Assets.Sounds.SHATTER, pos);
			Splash.at(pos, 0xffd500, 5);
		}

		int newPos = pos;
		if (Actor.findChar(pos) != null) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS4) {
				int c = pos + n;
				if (!Dungeon.level.solid[c] && Actor.findChar(c) == null) {
					candidates.add(c);
				}
			}
			newPos = candidates.size() > 0 ? Random.element(candidates) : -1;
		}

		if (newPos != -1) {
			Bee bee = new Bee();
			bee.spawn(Dungeon.scalingDepth());
			bee.setPotInfo(pos, null);
			bee.HP = bee.HT;
			bee.pos = newPos;

			GameScene.add(bee);
			if (newPos != pos) Actor.add(new Pushing(bee, pos, newPos));

			bee.sprite.alpha(0);
			bee.sprite.parent.add(new AlphaTweener(bee.sprite, 1, 0.15f));

			SpatialSound.play(Assets.Sounds.BEE, pos);
		}
	}
}

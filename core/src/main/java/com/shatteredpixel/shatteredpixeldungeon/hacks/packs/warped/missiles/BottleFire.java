/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * BottleFire: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Tier 1, single use; sets the target alight, or the ground around where it lands.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

public class BottleFire extends MissileWeapon {

	{
		image = MissileSheet.BOTTLE_FIRE;
		hitSound = Assets.Sounds.SHATTER;
		hitSoundPitch = 1f;

		bones = false;

		tier = 1;
		baseUses = 1;
		sticky = false;
	}

	@Override
	protected void onThrow(int cell) {
		Char enemy = Actor.findChar(cell);
		if (enemy == null || enemy == curUser) {
			//shatters on the ground, igniting the surrounding tiles
			for (int offset : PathFinder.NEIGHBOURS9) {
				int c = cell + offset;
				if (c < 0 || c >= Dungeon.level.length()) continue;
				if (Dungeon.level.flamable[c]
						|| Actor.findChar(c) != null
						|| Dungeon.level.heaps.get(c) != null) {
					GameScene.add(Blob.seed(c, 5, Fire.class));
				}
			}
			if (Dungeon.level.heroFOV[cell]) {
				SpatialSound.play(Assets.Sounds.SHATTER, cell);
			}
		} else {
			super.onThrow(cell);
		}
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Buff.affect(defender, Burning.class).reignite(defender, 10f);
		return super.proc(attacker, defender, damage);
	}
}

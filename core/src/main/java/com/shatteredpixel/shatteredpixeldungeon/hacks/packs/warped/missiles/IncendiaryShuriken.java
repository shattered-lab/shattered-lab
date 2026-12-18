/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * IncendiaryShuriken: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Sprouted Pixel Dungeon (dachhack).
 * Tier 2; sets the target on fire, thrown twice as fast.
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
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class IncendiaryShuriken extends MissileWeapon {

	{
		image = MissileSheet.INCENDIARY_SHURIKEN;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.2f;

		tier = 2;
		baseUses = 5;
		DLY = 0.5f; //2x throw speed
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 6 + 2 * lvl;
	}

	@Override
	protected void onThrow(int cell) {
		Char enemy = Actor.findChar(cell);
		if ((enemy == null || enemy == curUser) && Dungeon.level.flamable[cell]) {
			//lights the flammable ground it lands on and is burnt up
			GameScene.add(Blob.seed(cell, 4, Fire.class));
		} else {
			super.onThrow(cell);
		}
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Buff.affect(defender, Burning.class).reignite(defender);
		return super.proc(attacker, defender, damage);
	}

	//tells it apart from a plain shuriken

}

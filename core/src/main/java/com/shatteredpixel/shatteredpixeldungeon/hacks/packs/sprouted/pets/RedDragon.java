/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/RedDragon.java. Hatches from an egg that was in fire for 30 turns.
 * Its fire breath may set the target alight (a chance of level in the damage dealt).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

public class RedDragon extends PetDragon {

	{
		spriteClass = PetSprites.RedDragonSprite.class;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		HT = (2 + level) * 15;
		defenseSkill = 1 + level * level;
	}

	@Override
	protected int drMax() {
		return level * 3;
	}

	@Override
	protected void onReady() {
		yell(Messages.get(this, "ready"));
	}

	@Override
	protected void breathEffect(Char enemy, int dmg) {
		if (dmg > 0 && Random.Int(dmg) < level){
			GameScene.add(Blob.seed(enemy.pos, 1, Fire.class));
		}
	}
}

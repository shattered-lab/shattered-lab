/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/Spider.java. Hatches from an egg carried for 2000 turns.
 * Ready: its next hit poisons (10 to 24 turns), webs the target and does double damage. Otherwise one hit
 * in ten poisons for 7 or 8 turns and leaves a smaller web.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Nut;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class Spider extends PET {

	{
		spriteClass = PetSprites.SpiderSprite.class;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		HT = (2 + level) * 5;
		defenseSkill = 1 + level;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(HT / 5, HT / 2);
	}

	@Override
	protected void onReady() {
		GLog.w(Messages.get(this, "ready"));
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		if (cooldown > 0 && Random.Int(10) == 0){
			Buff.affect(enemy, Poison.class).set(Random.Int(7, 9));
			GameScene.add(Blob.seed(enemy.pos, Random.Int(5, 7), Web.class));
		}
		if (cooldown == 0){
			Buff.affect(enemy, Poison.class).set(Random.Int(10, 25));
			GameScene.add(Blob.seed(enemy.pos, Random.Int(8, 9), Web.class));
			damage += damage;
			cooldown = COOLDOWN;
		}
		return super.attackProc(enemy, damage);
	}

	@Override
	public boolean eats(Object food) {
		return food instanceof Nut;
	}
}

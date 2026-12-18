/*
 * Shattered Lab, content pack "Antiworld: heretic".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The loyal disciple of the heresy crown ability: an ally until death, as strong as the hero's level at the
 * summon (health 12 + 2 per level, damage n to 2n with n = 2 + level/3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.Crown33;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class LoyalDisciple extends Mob {

	private int rank = 1;

	{
		alignment = Alignment.ALLY;
		state = WANDERING;
		intelligentAlly = true;
		EXP = 0;
		lootChance = 0;
		spriteClass = Sprite.class;
		scale(1);
	}

	public void scale(int level){
		rank = Math.max(1, level);
		HP = HT = Crown33.discipleHP(rank);
		defenseSkill = 5 + rank;
	}

	public int rank(){
		return rank;
	}

	@Override
	public int attackSkill(Char target){
		return 8 + rank;
	}

	@Override
	public int damageRoll(){
		int n = Crown33.discipleDamage(rank);
		return Random.NormalIntRange(n, n * 2);
	}

	@Override
	public void storeInBundle(Bundle b){
		super.storeInBundle(b);
		b.put("rank", rank);
	}

	@Override
	public void restoreFromBundle(Bundle b){
		super.restoreFromBundle(b);
		rank = Math.max(1, b.getInt("rank"));
		defenseSkill = 5 + rank;
	}

	public static class Sprite extends MobSprite {
		public Sprite(){
			super();
			texture(HereticSheet.DISCIPLE);
			TextureFilm f = new TextureFilm(texture, 16, 16);
			idle = new Animation(3, true);
			idle.frames(f, 0, 0, 2, 0);
			run = new Animation(10, true);
			run.frames(f, 0, 2, 0, 3);
			attack = new Animation(12, false);
			attack.frames(f, 0, 1, 1, 0);
			die = new Animation(8, false);
			die.frames(f, 0, 4, 5, 6);
			play(idle);
		}
	}
}

/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/Scorpion.java. Hatches from an egg carried for 10000 turns.
 * Ready: its next hit paralyses, does double damage and heals both the scorpion and the hero by the damage
 * dealt. Otherwise one hit in ten paralyses.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class Scorpion extends PET {

	{
		spriteClass = PetSprites.ScorpionSprite.class;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		HT = (2 + level) * 8;
		defenseSkill = 1 + level * 2;
	}

	@Override
	protected int drMax() {
		return level * 2;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(HT / 4, HT);
	}

	@Override
	protected void onReady() {
		GLog.w(Messages.get(this, "ready"));
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		if (cooldown > 0 && Random.Int(10) == 0){
			Buff.prolong(enemy, Paralysis.class, Random.Float(1, 1.5f + level));
		}
		if (cooldown == 0){
			Buff.prolong(enemy, Paralysis.class, Random.Float(1, 1.5f + level));
			heal(this, damage);
			heal(Dungeon.hero, damage);
			damage += damage;
			yell(Messages.get(this, "sting"));
			cooldown = COOLDOWN;
		}
		return super.attackProc(enemy, damage);
	}

	static void heal(Char ch, int amount){
		if (ch == null || amount <= 0) return;
		ch.HP = Math.min(ch.HT, ch.HP + amount);
		if (ch.sprite != null){
			ch.sprite.emitter().start(Speck.factory(Speck.HEALING), 0.4f, 1);
			ch.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(amount), FloatingText.HEALING);
		}
	}

	@Override
	public boolean eats(Object food) {
		return PetFood.meat(food);
	}
}

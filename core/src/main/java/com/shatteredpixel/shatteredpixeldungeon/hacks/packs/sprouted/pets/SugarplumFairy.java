/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/SugarplumFairy.java. Hatches in December from an egg that was on 10 summoning traps.
 * Ready and next to the hero she heals every turn, and sometimes gives 5 experience (1 in 20) or 1 max HP
 * (1 in 100), which starts her cooldown again.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

public class SugarplumFairy extends PetFairy {

	{
		spriteClass = PetSprites.SugarplumFairySprite.class;
		adjustStats(level);
		HP = HT;
	}

	@Override
	public void adjustStats(int level) {
		this.level = level;
		HT = level * 10;
		defenseSkill = 5 + level * level;
	}

	@Override
	protected int drMax() {
		return level * 5;
	}

	@Override
	protected boolean blesses() {
		return true;
	}

	@Override
	protected void gifts() {
		Hero hero = Dungeon.hero();
		if (Random.Int(20) == 0){
			hero.earnExp(5, getClass());
			if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "exp"));
			cooldown = COOLDOWN;
		}
		if (Random.Int(100) == 0){
			hero.HTBoost += 1;
			hero.updateHT(false);
			if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "ht"));
			cooldown = COOLDOWN;
		}
	}
}

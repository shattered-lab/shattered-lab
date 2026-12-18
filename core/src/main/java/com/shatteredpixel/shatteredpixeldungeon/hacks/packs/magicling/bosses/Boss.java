// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.watabou.utils.Random;

public abstract class Boss extends Mob {
	private int min, max, accuracy, minDef, maxDef;

	protected void initProperty(){
		properties.add(Property.BOSS);
		immunities.add(Grim.class);
		immunities.add(ScrollOfPsionicBlast.class);
		immunities.add(ScrollOfRetribution.class);
		immunities.add(Corruption.class);
	}

	protected void initBaseStatus(int low, int high, int acc, int evade, int health, int drLow, int drHigh){
		min = low;
		max = high;
		accuracy = acc;
		defenseSkill = evade;
		HT = HP = health;
		minDef = drLow;
		maxDef = drHigh;
	}

	public int damageRoll(){ return Math.round(Random.NormalFloat(min, max)); }
	public int attackSkill(Char target){ return accuracy; }
	public int drRoll(){ return Math.round(Random.NormalFloat(minDef, maxDef)); }
}

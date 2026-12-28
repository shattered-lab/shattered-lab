/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The horseman's saddle: every kill heals the spirit horse, ridden or not, more as the hero levels.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class Saddle extends Item {

	{
		image = KnightSheet.SADDLE;
		levelKnown = true;

		bones = false;
		unique = true;
	}

	@Override
	public int level(){
		return Party.holder(this) == null ? 0 : Party.holder(this).lvl / 5;
	}

	@Override
	public int buffedLvl(){
		//level isn't affected by buffs/debuffs
		return level();
	}

	//the hero killed enemy
	public static void kill(Mob enemy){
		Hero hero = Dungeon.hero();
		Saddle saddle = hero.belongings.getItem(Saddle.class);
		if (saddle == null) return;
		HorseRiding.HorseAlly horse = null;
		for (Char ch : Actor.chars()){
			if (ch instanceof HorseRiding.HorseAlly){
				horse = (HorseRiding.HorseAlly) ch;
			}
		}
		if (hero.buff(HorseRiding.class) != null){
			hero.buff(HorseRiding.class).healHorse(1 + saddle.buffedLvl());
		} else if (horse != null){
			KnightClass.heal(horse, 1 + saddle.buffedLvl(), true);
		}
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", 1 + this.buffedLvl());
	}
}

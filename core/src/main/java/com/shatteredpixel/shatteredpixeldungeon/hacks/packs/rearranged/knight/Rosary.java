/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The crusader's rosary: praying also gives a barrier that grows with the hero's level.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class Rosary extends Item {

	{
		image = KnightSheet.ROSARY;
		levelKnown = true;

		bones = false;
		unique = true;
	}

	public void onPray(Hero hero){
		Buff.affect(hero, Bless.class, 2f);
		if (hero.buff(Barrier.class) == null){
			Buff.affect(hero, Barrier.class).setShield(1 + this.buffedLvl());
		} else {
			Buff.affect(hero, Barrier.class).incShield(1 + this.buffedLvl());
		}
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

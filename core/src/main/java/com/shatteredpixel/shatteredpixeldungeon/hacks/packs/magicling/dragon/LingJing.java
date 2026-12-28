/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import java.util.ArrayList;

public class LingJing extends Item {
	{
		image = MagicLingDragon.SHEET.base+0;
		stackable = unique = true;
	}

	public boolean isUpgradable(){ return false; }
	public boolean isIdentified(){ return true; }

	@Override
	public ArrayList<String> actions(Hero hero){
		return DragonBranch.slain() ? super.actions(hero) : new ArrayList<>();
	}

	@Override
	public boolean collect(Bag bag){
		boolean ok = super.collect(bag);
		if (ok && Dungeon.hero()!=null && Dungeon.hero().belongings.getItem(LingJing.class)!=null){
			Buff.affect(Dungeon.hero(),BlessLingJing.class);
		}
		return ok;
	}

	@Override
	protected void onDetach(){
		super.onDetach();
		if (Dungeon.hero()!=null && Dungeon.hero().belongings.getItem(LingJing.class)==null){
			Buff.detach(Dungeon.hero(),BlessLingJing.class);
			Buff.detach(Dungeon.hero(),BlessLingJing.LanterBarrier.class);
		}
	}
}

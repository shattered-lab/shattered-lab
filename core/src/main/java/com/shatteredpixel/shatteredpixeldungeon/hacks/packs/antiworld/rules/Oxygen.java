/* Adapted from Antiworld Pixel Dungeon by artstrnv-code (GPL-3.0-or-later). */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class Oxygen extends Buff implements Hero.Doom {

	private int air = Flood.CAPACITY;
	private int suffocation;
	{ type = buffType.NEUTRAL; }

	public int air(){ return air; }
	public void change(int amount){
		air = (int) Math.max(0, Math.min(Flood.CAPACITY, (long) air + amount));
		if (air > 0) suffocation = 0;
		BuffIndicator.refreshHero();
	}

	@Override public boolean act(){
		if (!Flood.active(Dungeon.level) || !target.isAlive()){ detach(); return true; }
		if (Flood.breathable(Dungeon.level, target.pos)) change(Flood.CAPACITY);
		else if (air > 0) change(-1);
		else {
			target.damage(Flood.suffocation(++suffocation), this);
			BuffIndicator.refreshHero();
		}
		spend(TICK);
		return true;
	}

	@Override public int icon(){ return BuffIndicator.HUNGER; }
	@Override public String iconTextDisplay(){ return Integer.toString(air); }
	@Override public float iconFadePercent(){ return 1f - air/(float) Flood.CAPACITY; }
	@Override public String desc(){ return Messages.get(this, "desc", air, Flood.CAPACITY); }
	@Override public void onDeath(){ Dungeon.fail(this); }
	@Override public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle); bundle.put("air", air); bundle.put("suffocation", suffocation);
	}
	@Override public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		air = bundle.contains("air") ? bundle.getInt("air") : Flood.CAPACITY;
		suffocation = bundle.getInt("suffocation");
	}
}

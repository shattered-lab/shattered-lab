// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's BlackjackTracker (tcpd/actors/buffs/BlackjackTracker.kt): a hero buff that acts once right after a
// Blackjack event: the keeper's welcome in the shop, the keepers leaving the floor after the shop, or the keeper
// coming to the hero after a boss (Protected Goods) with the items it holds until then.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

public class BlackjackTracker extends Buff {

	{
		//acts just before the hero
		actPriority = HERO_PRIO + 1;
		revivePersists = true;
	}

	public static final int NONE = 0;
	public static final int ENTER_SHOP = 1;
	public static final int LEAVE_SHOP = 2;
	public static final int SUMMON_SHOPKEEPER = 3;

	private final ArrayList<Item> items = new ArrayList<>();
	private int state = NONE;

	public void addItemsToNextSummon(Collection<Item> more){
		items.addAll(more);
	}

	public boolean hasPending(){
		return !items.isEmpty();
	}

	public ArrayList<Item> pending(){
		return items;
	}

	public int state(){
		return state;
	}

	public void summonKeeper(Collection<Item> more){
		items.addAll(more);
		enterState(SUMMON_SHOPKEEPER);
	}

	public void enterShop(){
		enterState(ENTER_SHOP);
	}

	public void leaveShop(){
		enterState(LEAVE_SHOP);
	}

	@Override
	public boolean attachTo(Char target){
		if (super.attachTo(target)){
			diactivate();
			return true;
		}
		return false;
	}

	@Override
	public boolean act(){
		Level level = Dungeon.level;
		if (state == ENTER_SHOP && level instanceof BlackjackShopLevel){
			for (Mob m : level.mobs) if (m instanceof BlackjackKeeper) ((BlackjackKeeper) m).sayWelcome();
		} else if (state == LEAVE_SHOP && !(level instanceof BlackjackShopLevel)){
			ArrayList<BlackjackKeeper> flee = new ArrayList<>();
			for (Mob m : level.mobs) if (m instanceof BlackjackKeeper) flee.add((BlackjackKeeper) m);
			for (BlackjackKeeper k : flee) k.flee();
		} else if (state == SUMMON_SHOPKEEPER){
			BlackjackKeeper.appear(findGoodKeeperCell(), items);
			items.clear();
		}
		state = NONE;
		diactivate();
		return true;
	}

	//a free cell next to the hero
	private int findGoodKeeperCell(){
		Level lvl = Dungeon.level;
		int origin = Party.of(this).pos;
		boolean[] blocked = new boolean[lvl.length()];
		for (Mob m : lvl.mobs) blocked[m.pos] = true;
		blocked[origin] = true;
		for (LevelTransition t : lvl.transitions){
			blocked[t.cell()] = true;
			for (Point p : t.getPoints()) blocked[lvl.pointToCell(p)] = true;
		}
		ArrayList<Integer> good = new ArrayList<>();
		for (int o : PathFinder.NEIGHBOURS8){
			int cell = origin + o;
			if (!lvl.insideMap(cell) || blocked[cell] || lvl.solid[cell] || lvl.pit[cell]) continue;
			good.add(cell);
		}
		if (!good.isEmpty()) return Random.element(good);
		return origin + PathFinder.NEIGHBOURS8[Random.Int(8)];
	}

	private void enterState(int s){
		state = s;
		timeToNow();
	}

	private static final String ITEMS = "items";
	private static final String STATE = "state";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(ITEMS, items);
		bundle.put(STATE, state);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		items.clear();
		for (Object o : bundle.getCollection(ITEMS)) if (o != null) items.add((Item) o);
		state = bundle.getInt(STATE);
	}
}

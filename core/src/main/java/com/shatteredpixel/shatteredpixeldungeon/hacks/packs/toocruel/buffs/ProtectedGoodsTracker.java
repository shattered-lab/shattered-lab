// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's ProtectedGoodsTracker (tcpd/actors/buffs/ProtectedGoodsTracker.kt): keeps the items that Protected
// Goods took off the floors and drops them around the hero when a boss dies (with Blackjack, as tokens, and the
// Blackjack keeper comes to sell the items themselves).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.BlackjackToken;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.BlackjackTracker;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcLevels;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

public class ProtectedGoodsTracker extends Buff {

	{
		//acts just before the hero
		actPriority = HERO_PRIO + 1;
		revivePersists = true;
	}

	private final ArrayList<Item> items = new ArrayList<>();

	public void addItem(Item item){
		items.add(item.duplicate());
	}

	public ArrayList<Item> items(){
		return items;
	}

	@Override
	public boolean attachTo(Char target){
		if (super.attachTo(target)){
			diactivate();
			return true;
		}
		return false;
	}

	//GameScene.bossSlain
	public void onBossSlain(){
		timeToNow();
	}

	@Override
	public boolean act(){
		BlackjackTracker bj = Party.keeper().buff(BlackjackTracker.class);
		if (items.isEmpty()){
			//the keeper of a boss floor still comes when nothing was protected (the fork lost its items then)
			if (TooCruel.on(Tc.BLACKJACK) && bj != null && bj.hasPending()) bj.summonKeeper(new ArrayList<Item>());
			diactivate();
			return true;
		}
		if (TooCruel.on(Tc.BLACKJACK)){
			ArrayList<Item> forKeeper = new ArrayList<>();
			for (int i = 0; i < items.size(); i++){
				Item it = items.get(i);
				int value = BlackjackToken.amountForItem(it);
				if (value > 0){
					forKeeper.add(it);
					items.set(i, new BlackjackToken(value));
				}
			}
			affect(Party.keeper(), BlackjackTracker.class).summonKeeper(forKeeper);
		}

		Level level = Dungeon.level;
		PathFinder.buildDistanceMap(target.pos, BArray.or(level.passable, level.avoid, null));
		ArrayList<float[]> cells = new ArrayList<>();
		for (int i = 0; i < level.length(); i++){
			int d = PathFinder.distance[i];
			if (d <= 0 || d == Integer.MAX_VALUE) continue;
			int t = level.map[i];
			if (level.pit[i] || t == Terrain.TRAP || t == Terrain.SECRET_TRAP || TcLevels.transitionAt(level, i) != null) continue;
			//the fork's weightedPair(1/distance): a shuffle in which near cells tend to come first
			cells.add(new float[]{d * (float) -Math.log(Random.Float()), i});
		}
		cells.sort((a, b) -> a[0] != b[0] ? Float.compare(a[0], b[0]) : Float.compare(a[1], b[1]));
		if (cells.isEmpty()) cells.add(new float[]{0, target.pos});

		for (int i = 0; i < items.size(); i++){
			int cell = (int) cells.get(i % cells.size())[1];
			TcLevels.furrowCell(level, cell);
			level.pressCell(cell);
			Heap heap = level.drop(items.get(i), cell);
			if (level.heroFOV[cell] && heap.sprite != null) heap.sprite.drop();
		}
		items.clear();
		affect(target, Awareness.class, Awareness.DURATION);
		Dungeon.observe();
		GameScene.updateMap();

		diactivate();
		return true;
	}

	private static final String ITEMS = "items";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(ITEMS, items);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		items.clear();
		Collection<?> c = bundle.getCollection(ITEMS);
		for (Object o : c) if (o != null) items.add((Item) o);
	}
}

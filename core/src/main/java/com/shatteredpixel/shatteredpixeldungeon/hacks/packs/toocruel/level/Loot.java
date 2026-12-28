// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's loot modifiers (tcpd/hooks/level/Loot.kt and createItemsHook of tcpd/hooks/LevelHooks.kt): Head Start,
// Loot Paradise, Cursed, Protected Goods (with Boss Rush's floor 1) and Blackjack.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.BlackjackKeeper;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.BlackjackToken;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.BlackjackTracker;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.ProtectedGoodsTracker;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.items.IOU;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcItems;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcLevels;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class Loot {

	private Loot(){}

	// ------------------------------------------------------------------ Head Start

	//guaranteed upgrades and strength on floor 1 (Prison Express: one more of each)
	public static int headStartSoU(){
		return TooCruel.on(Tc.PRISON_EXPRESS) ? 3 : 2;
	}

	public static int headStartPoS(){
		return TooCruel.on(Tc.PRISON_EXPRESS) ? 2 : 1;
	}

	//the fork put them in RegularLevel.createItems with a generator of its own; here they come after the floor is
	//made, so a floor with the modifier off is built exactly as in the game. They count as guaranteed items, so
	//Second Try keeps them (the fork's Second Try took them away again).
	public static void headStart(Level level){
		if (!(level instanceof RegularLevel) || Dungeon.depth != 1 || Dungeon.branch != 0) return;
		Random.pushGenerator(Random.Long());
		int nUpgrades = headStartSoU() - Dungeon.LimitedDrops.UPGRADE_SCROLLS.count;
		int nStrength = headStartPoS() - Dungeon.LimitedDrops.STRENGTH_POTIONS.count;
		for (int i = 0; i < nUpgrades; i++){
			place(level, new ScrollOfUpgrade());
			Dungeon.LimitedDrops.UPGRADE_SCROLLS.count++;
		}
		for (int i = 0; i < nStrength; i++){
			place(level, new PotionOfStrength());
			Dungeon.LimitedDrops.STRENGTH_POTIONS.count++;
		}
		Random.popGenerator();
	}

	private static void place(Level level, Item item){
		TooCruel.guaranteed(level, item);
		int cell = TcLevels.placeItemPos(level);
		if (cell >= 0) level.drop(item, cell);
		else TcLevelGen.guaranteedNearEntrance.add(item);
	}

	// ------------------------------------------------------------------ Loot Paradise

	//ten times the floor's usual number of random items more, on random open cells (not in the Blackjack shop)
	public static void lootParadise(Level level){
		ArrayList<Integer> valid = new ArrayList<>();
		for (int i = 0; i < level.length(); i++){
			if (!level.solid[i] && !level.pit[i]) valid.add(i);
		}
		for (LevelTransition t : level.transitions) valid.remove(Integer.valueOf(t.cell()));
		Random.shuffle(valid);
		int amount = TcLevels.defaultNItems(level) * 10;
		for (int i = 0; i < amount; i++){
			if (valid.size() <= i) break;
			int cell = valid.get(i);
			Item drop = Generator.random();
			if (drop == null) continue;
			TcLevels.furrowCell(level, cell);
			level.drop(drop, cell);
		}
	}

	// ------------------------------------------------------------------ Cursed

	public static void cursed(Level level){
		TcLevels.transformItems(level, it -> {
			TcItems.curseIfAllowed(it, true);
			return it;
		});
	}

	// ------------------------------------------------------------------ Protected Goods

	//upgrades, strength and styli become IOUs, paid by the next boss (Boss Rush: every item but keys). Head Start's
	//items on floor 1 stay. Not on boss floors, floor 26 or branch levels.
	public static void protectedGoods(Level level){
		if (TooCruel.isSpecial()) return;
		final boolean rush = TooCruel.on(Tc.BOSS_RUSH);
		final boolean head = TooCruel.on(Tc.HEAD_START) && Dungeon.depth == 1;
		final int[] allowed = {head ? headStartSoU() : 0, head ? headStartPoS() : 0};
		TcLevels.transformItems(level, it -> {
			if ((rush && !(it instanceof Key)) || it instanceof ScrollOfUpgrade || it instanceof PotionOfStrength || it instanceof Stylus){
				if (head && it instanceof ScrollOfUpgrade && allowed[0] > 0){
					allowed[0]--;
					return it;
				} else if (head && it instanceof PotionOfStrength && allowed[1] > 0){
					allowed[1]--;
					return it;
				} else if (Dungeon.hero() != null){
					Buff.affect(Party.keeper(), ProtectedGoodsTracker.class).addItem(it);
					return IOU.protectedItem(it);
				}
			}
			return it;
		});

		//Boss Rush: floor 1 is the only floor before Goo, its puzzles are solved
		if (rush && Dungeon.depth == 1){
			for (int i = 0; i < level.length(); i++){
				int t = level.map[i];
				if (t == Terrain.LOCKED_DOOR){
					Level.set(i, Terrain.DOOR, level);
				} else if (t == Terrain.CRYSTAL_DOOR){
					Level.set(i, Terrain.EMPTY, level);
				} else if (t == Terrain.BARRICADE){
					Level.set(i, Terrain.EMBERS, level);
				} else if (t == Terrain.TRAP || t == Terrain.SECRET_TRAP){
					int near = 0;
					for (int o : PathFinder.NEIGHBOURS4){
						int c = i + o;
						if (c < 0 || c >= level.length()) continue;
						int ot = level.map[c];
						//the fork tested the trap's own terrain for hidden traps here, so every hidden trap counted
						if (ot == Terrain.TRAP || ot == Terrain.INACTIVE_TRAP || ot == Terrain.SECRET_TRAP) near++;
					}
					//traps next to at least two other traps are switched off
					if (near >= 2){
						Trap trap = level.traps.get(i);
						if (trap != null){
							trap.visible = true;
							trap.active = false;
						}
						Level.set(i, Terrain.INACTIVE_TRAP, level);
					}
				} else if (t == Terrain.CHASM){
					Level.set(i, Terrain.EMPTY_SP, level);
				}
			}
		}
	}

	// ------------------------------------------------------------------ Blackjack

	//every item worth something becomes tokens, and the keeper gets the item to sell, with a few more. He stands
	//somewhere reachable from the entrance; on a boss floor with Protected Goods he only comes after the boss.
	public static void blackjack(Level level){
		final BlackjackKeeper keeper = new BlackjackKeeper();
		Random.pushGenerator(Random.Long());

		final boolean full = TooCruel.on(Tc.BOSS_RUSH) && Dungeon.depth == 1;
		TcLevels.transformItems(level, it -> {
			int amount = full ? it.value() : BlackjackToken.amountForItem(it);
			if (amount > 0){
				keeper.heldItems.add(it);
				return new BlackjackToken(amount);
			}
			return it;
		});

		keeper.pos = keeperCell(level, keeper);
		keeper.generateExtraLoot();

		if (Dungeon.bossLevel() && TooCruel.on(Tc.PROTECTED_GOODS)){
			if (Dungeon.hero() != null) Buff.affect(Party.keeper(), BlackjackTracker.class).addItemsToNextSummon(keeper.heldItems);
		} else {
			level.mobs.add(keeper);
			Level.set(keeper.pos, Terrain.PEDESTAL, level);
		}

		Random.popGenerator();
	}

	private static int keeperCell(Level level, Mob keeper){
		boolean[] traversable = TcLevels.passableOrAvoidNotPit(level);
		LevelTransition ent = level.getTransition(null);
		int entrance = ent != null ? ent.cell() : 0;
		int[] dist = TcLevels.distances(level, entrance, traversable);

		int cell = level.randomRespawnCell(keeper);
		//not on a monster or a (hidden) trap either: the fork could put him on both
		if (cell >= 0 && dist[cell] != Integer.MAX_VALUE && level.heaps.get(cell) == null
				&& level.findMob(cell) == null && level.traps.get(cell) == null && TcLevels.transitionAt(level, cell) == null){
			return cell;
		}

		//not on monsters or transitions
		for (Mob m : level.mobs) traversable[m.pos] = false;
		for (LevelTransition t : level.transitions){
			traversable[t.cell()] = false;
			for (Point p : t.getPoints()) traversable[level.pointToCell(p)] = false;
		}
		//avoid heaps and traps
		boolean[] avoid = new boolean[level.length()];
		for (Heap h : level.heaps.valueList()) avoid[h.pos] = true;
		for (Trap t : level.traps.valueList()) avoid[t.pos] = true;
		ArrayList<Integer> high = new ArrayList<>();
		ArrayList<Integer> low = new ArrayList<>();
		//the fork tested and added the failed random cell here instead of each candidate (spec 1.7.6)
		for (int pos = 0; pos < dist.length; pos++){
			if (dist[pos] == Integer.MAX_VALUE || !traversable[pos]) continue;
			if (avoid[pos] || !level.passable[pos]) continue;
			//not too close to the entrance, not in a narrow place
			if (level.distance(entrance, pos) > 6 && level.openSpace[pos]){
				high.add(pos);
			} else if (high.isEmpty()){
				low.add(pos);
			}
		}
		if (!high.isEmpty()) return Random.element(high);
		if (!low.isEmpty()) return Random.element(low);
		//no place at all: next to the entrance
		ArrayList<Integer> near = new ArrayList<>();
		for (int o : PathFinder.NEIGHBOURS8){
			int c = entrance + o;
			if (c >= 0 && c < level.length() && level.passable[c]) near.add(c);
		}
		return near.isEmpty() ? entrance + PathFinder.NEIGHBOURS8[Random.Int(8)] : Random.element(near);
	}
}

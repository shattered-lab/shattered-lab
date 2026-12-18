/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Engineer's construction: an action button that opens the building window (WndBuild). Every
 * building costs vine ropes and is put up on a tile next to the hero:
 * - wooden barricade (10 ropes): the game's barricade terrain; choosing an existing one tears it down;
 * - floor (free): fills a chasm, or digs a chasm out of the floor (not on boss floors or branches);
 * - with talents: sand barricade, wire trap, watchtower, cannon, machine gun turret, mortar.
 * A building takes 2 turns and costs 4 turns' worth of hunger, half of both while the hero carries a
 * pickaxe or a mining tool.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.MinersTool;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.Rope;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;

import java.util.ArrayList;

public class Build extends Buff implements ActionIndicator.Action {

	{
		revivePersists = true;
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		ActionIndicator.setAction(this);
	}

	@Override
	public boolean attachTo(Char target) {
		if (super.attachTo(target)){
			if (target instanceof Hero && ((Hero) target).subClass == HeroSubClass.ENGINEER) {
				ActionIndicator.setAction(this);
			}
			return true;
		} else {
			return false;
		}
	}

	@Override
	public void detach() {
		super.detach();
		ActionIndicator.clearAction(this);
	}

	@Override
	public String actionName() {
		return Messages.get(this, "action_name");
	}

	@Override
	public int actionIcon() {
		return AdventurerClass.ICONS + AdventurerSheet.ICON_BUILD;
	}

	@Override
	public int indicatorColor() {
		return 0xB3B3B3;
	}

	@Override
	public void doAction() {
		GameScene.show(new WndBuild(this));
	}

	public enum Building {
		WALL        (10),
		FLOOR       (0),
		BARRICADE   (4),
		WIRE        (4),
		WATCHTOWER  (8),
		CANNON      (15),
		MACHINEGUN  (10),
		MORTAR      (50);

		public final int ropeReq;

		Building(int ropeReq){
			this.ropeReq = ropeReq;
		}

		public String title(){
			return Messages.get(this, name() + ".name");
		}

		public String desc(){
			return Messages.get(this, name() + ".desc");
		}
	}

	//the ropes a building costs this hero: the sand barricade, wire and watchtower cost half with
	//their talent at +3
	public static int ropeCost(Hero hero, Building building){
		int cost = building.ropeReq;
		switch (building){
			case BARRICADE:  if (hero.pointsInTalent(Talent.BARRICADE) > 2)  cost /= 2; break;
			case WIRE:       if (hero.pointsInTalent(Talent.WIRE) > 2)       cost /= 2; break;
			case WATCHTOWER: if (hero.pointsInTalent(Talent.WATCHTOWER) > 2) cost /= 2; break;
			default: break;
		}
		return cost;
	}

	public static int ropes(Hero hero){
		int n = 0;
		for (Rope r : hero.belongings.getAllItems(Rope.class)) n += r.quantity();
		return n;
	}

	public static boolean canBuild(Hero hero, Building building){
		boolean haveRope = ropes(hero) >= ropeCost(hero, building);
		switch (building) {
			case WALL:
			case FLOOR:
				return haveRope;
			case BARRICADE:
				return haveRope && hero.hasTalent(Talent.BARRICADE);
			case WIRE:
				return haveRope && hero.hasTalent(Talent.WIRE);
			case WATCHTOWER:
				return haveRope && hero.hasTalent(Talent.WATCHTOWER);
			case CANNON:
				return haveRope && hero.hasTalent(Talent.CANNON);
			case MACHINEGUN:
				return haveRope && hero.hasTalent(Talent.MACHINEGUN);
			case MORTAR:
				return haveRope && hero.hasTalent(Talent.MORTAR);
		}
		return false;
	}

	public static Building beingBuilt;

	public void build(Building building) {
		beingBuilt = building;
		GameScene.selectCell(builder);
	}

	//can something be put up on target? Floors and wires can't go on special floor pictures (carpets,
	//statues' rooms and the like); buildings that stand on a tile can
	public static boolean isBuildable(int target, boolean isEntity) {
		if (!isEntity) {
			Point p = Dungeon.level.cellToPoint(target);
			for (CustomTilemap cust : Dungeon.level.customTiles){
				if (cust instanceof WireTiles) continue;
				Point custPoint = new Point(p);
				custPoint.x -= cust.tileX;
				custPoint.y -= cust.tileY;
				if (custPoint.x >= 0 && custPoint.y >= 0
						&& custPoint.x < cust.tileW && custPoint.y < cust.tileH){
					if (cust.image(custPoint.x, custPoint.y) != null){
						return false;
					}
				}
			}
		}

		return Dungeon.level.passable[target]
				&& Dungeon.level.map[target] != Terrain.ENTRANCE
				&& Dungeon.level.map[target] != Terrain.UNLOCKED_EXIT
				&& Dungeon.level.map[target] != Terrain.DOOR
				&& Dungeon.level.map[target] != Terrain.OPEN_DOOR
				&& Dungeon.level.map[target] != Terrain.EXIT
				&& Actor.findChar(target) == null;
	}

	//puts up a building, sets off a hidden trap under it
	private static void place(Level level, Structure b, int target){
		b.pos = target;
		b.onBuilt();
		GameScene.add(b);
		Trap t = level.traps.get(b.pos);
		if (t != null && t.active){
			if (t.disarmedByActivation) t.disarm();
			t.reveal();
			t.activate();
		}
		level.occupyCell(b);
		GameScene.updateMap(target);
	}

	//builds beingBuilt on target, as the hero's turn
	public void buildAt(int target){
		Hero hero = (Hero) this.target;
		int ropeUse = ropeCost(hero, beingBuilt);
		Level level = Dungeon.level;

		Point coordinate = level.cellToPoint(target);
		int x = coordinate.x;
		int y = coordinate.y;
		if (x == 0 || x == level.width()-1 || y == 0 || y == level.height()-1) {
			GLog.w(Messages.get(Build.class, "cant_edge"));
			return;
		}

		if (!level.adjacent(hero.pos, target)) {
			GLog.w(Messages.get(Build.class, "cant_build"));
			return;
		}

		switch (beingBuilt) {
			case WALL:
				if (isBuildable(target, false)) {
					buildEffect(hero, target);
					//builds a wooden barricade
					WireBlob.remove(target);
					Level.set(target, Terrain.BARRICADE);
					GameScene.updateMap(target);
					Dungeon.observe();
				} else {
					if (level.map[target] == Terrain.BARRICADE) {
						Sample.INSTANCE.play(Assets.Sounds.ROCKS);
						if (Dungeon.level.heroFOV[ target ]){
							CellEmitter.get( target - Dungeon.level.width() ).start(Speck.factory(Speck.ROCK), 0.07f, 10);
						}
						//tears a wooden barricade down
						Level.set(target, Terrain.EMPTY);
						GameScene.updateMap(target);
						Dungeon.observe();
					} else {
						GLog.w(Messages.get(Build.class, "invalid"));
					}
					return;
				}
				break;
			case FLOOR:
				if (level.map[target] == Terrain.CHASM) {
					buildEffect(hero, target);
					//builds a floor over the chasm
					Level.set(target, Terrain.EMPTY);
					GameScene.updateMap(target);
					Dungeon.observe();
					level.addVisuals();
				} else {
					if (Dungeon.depth % 5 == 0 || Dungeon.branch != 0) {
						GLog.w(Messages.get(Build.class, "cant_regular"));
						return;
					}
					if (isBuildable(target, false)) {
						hero.sprite.operate(target);
						hero.spend(3f);
						hero.buff(Hunger.class).affectHunger(-3);
						spendTurn(hero);

						//the items there fall down
						Heap heap = Dungeon.level.heaps.get(target);
						if (heap != null && heap.type != Heap.Type.FOR_SALE
								&& heap.type != Heap.Type.LOCKED_CHEST
								&& heap.type != Heap.Type.CRYSTAL_CHEST) {
							for (Item item : heap.items) {
								Dungeon.dropToChasm(item);
							}
							heap.sprite.kill();
							GameScene.discard(heap);
							Dungeon.level.heaps.remove(target);
						}
						if (heap != null && (heap.type == Heap.Type.FOR_SALE
								|| heap.type == Heap.Type.LOCKED_CHEST
								|| heap.type == Heap.Type.CRYSTAL_CHEST)) {
							GLog.w(Messages.get(Build.class, "cannot_mine"));
							return;
						}

						Sample.INSTANCE.play(Assets.Sounds.ROCKS);
						if (Dungeon.level.heroFOV[ target ]){
							CellEmitter.get( target ).start(Speck.factory(Speck.ROCK), 0.07f, 10);
						}
						//digs the floor out
						WireBlob.remove(target);
						Level.set(target, Terrain.CHASM);
						GameScene.updateMap(target);
						Dungeon.observe();
						level.addVisuals();
					} else {
						GLog.w(Messages.get(Build.class, "invalid"));
						return;
					}
				}
				break;
			case WIRE:
				if (!isBuildable(target, false)) {
					GLog.w(Messages.get(Build.class, "invalid"));
					return;
				}
				buildEffect(hero, target);
				WireBlob.place(target);
				break;
			default:
				if (!isBuildable(target, true)) {
					GLog.w(Messages.get(Build.class, "invalid"));
					return;
				}
				buildEffect(hero, target);
				place(level, newBuilding(beingBuilt), target);
				break;
		}

		useRopes(hero, ropeUse);
		Item.updateQuickslot();
	}

	public static Structure newBuilding(Building b){
		switch (b){
			case BARRICADE:  return new Barricade();
			case WATCHTOWER: return new WatchTower();
			case CANNON:     return new Cannon();
			case MACHINEGUN: return new MachineGun();
			case MORTAR: default: return new Mortar();
		}
	}

	private static void useRopes(Hero hero, int n){
		ArrayList<Rope> stacks = hero.belongings.getAllItems(Rope.class);
		for (Rope rope : stacks){
			if (n <= 0) break;
			int take = Math.min(n, rope.quantity());
			rope.quantity(rope.quantity() - take);
			n -= take;
			if (rope.quantity() <= 0) {
				rope.detachAll(hero.belongings.backpack);
			}
		}
	}

	private final CellSelector.Listener builder = new CellSelector.Listener() {
		@Override
		public void onSelect(Integer target) {
			if (target != null && beingBuilt != null) {
				buildAt(target);
			}
		}

		@Override
		public String prompt() {
			return Messages.get(Build.class, "prompt");
		}
	};

	private static void buildEffect(Hero hero, int target) {
		CellEmitter.center( target ).burst( Speck.factory( Speck.STAR ), 7 );
		Sample.INSTANCE.play( Assets.Sounds.EVOKE );
		hero.sprite.operate(target);
		spendTurn(hero);
	}

	//2 turns and 4 turns' worth of hunger, halved with a pickaxe or mining tool in the pack
	private static void spendTurn(Hero hero) {
		float turn = Actor.TICK*2;
		float hungerUse = 6-turn;
		if (hero.belongings.getItem(Pickaxe.class) != null || hero.belongings.getItem(MinersTool.class) != null) {
			turn *= 0.5f;
			hungerUse *= 0.5f;
		}
		Hunger hunger = hero.buff(Hunger.class);
		if (hunger != null) hunger.affectHunger(-hungerUse);
		hero.spendAndNext(turn);
	}
}

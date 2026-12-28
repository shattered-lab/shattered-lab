// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's BlackjackShopLevel (tcpd/levels/BlackjackShopLevel.kt, ReturnInfo.kt): the keeper's shop, a level of
// branch 13 at the depth of the floor it is entered from, in that region's tiles. The smallest of seven fixed
// layouts that has a place for every item is used; items that still don't fit are lost, as in the fork. The keeper
// stands where the shop's entrance is; talking to him is the only way out (back to where the hero stood).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.HallsPainter;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

public class BlackjackShopLevel extends Level {

	{
		viewDistance = 16;
	}

	//where the hero came from (the fork's ReturnInfo)
	private int fromDepth = pendingFromDepth, fromBranch = pendingFromBranch, fromPos = pendingFromPos;
	//a shop made without enter() (only a test does that) gets the first layout
	private final Layout layout = chosenLayout != null ? chosenLayout : LAYOUTS[0];

	public int fromDepth(){ return fromDepth; }
	public int fromBranch(){ return fromBranch; }
	public int fromPos(){ return fromPos; }

	@Override
	public String tilesTex(){
		int d = Dungeon.depth;
		if (d <= 5) return Assets.Environment.TILES_SEWERS;
		if (d <= 10) return Assets.Environment.TILES_PRISON;
		if (d <= 15) return Assets.Environment.TILES_CAVES;
		if (d <= 20) return Assets.Environment.TILES_CITY;
		return Assets.Environment.TILES_HALLS;
	}

	@Override
	public String waterTex(){
		int d = Dungeon.depth;
		if (d <= 5) return Assets.Environment.WATER_SEWERS;
		if (d <= 10) return Assets.Environment.WATER_PRISON;
		if (d <= 15) return Assets.Environment.WATER_CAVES;
		if (d <= 20) return Assets.Environment.WATER_CITY;
		return Assets.Environment.WATER_HALLS;
	}

	@Override
	protected boolean build(){
		setSize(layout.width, layout.height);
		System.arraycopy(layout.terrain, 0, map, 0, layout.terrain.length);
		entrance = layout.keeperPos;
		new HallsPainter().setGrass(0f, 3).setWater(0.3f, 6).paint(this, null);
		//the fork led this (unused) way back to branch 0 of the depth; it leads where the hero came from
		transitions.add(new LevelTransition(this, layout.keeperPos, LevelTransition.Type.BRANCH_ENTRANCE,
				fromDepth, fromBranch, LevelTransition.Type.REGULAR_ENTRANCE));
		return true;
	}

	@Override
	protected void createMobs(){
		BlackjackKeeper keeper = new BlackjackKeeper();
		keeper.pos = layout.keeperPos;
		mobs.add(keeper);
	}

	@Override
	protected void createItems(){
		Random.pushGenerator(Random.Long());
		ArrayList<Integer> positions = new ArrayList<>();
		for (int p : layout.itemPositions) positions.add(p);
		List<Item> items = pendingItems;
		pendingItems = new ArrayList<>();
		Random.shuffle(positions);
		//items that don't fit are lost; let's hope the important ones fit (the fork's words)
		for (int i = 0; i < Math.min(items.size(), positions.size()); i++){
			placeItem(items.get(i), positions.get(i));
		}
		Random.popGenerator();
	}

	private void placeItem(Item item, int pos){
		if (TooCruel.on(Tc.GAMBLECORE)){
			ObscuredItem box = new ObscuredItem(item);
			box.rollPrice();
			drop(box, pos).type = Heap.Type.FOR_SALE;
		} else {
			drop(item, pos).type = Heap.Type.FOR_SALE;
		}
	}

	//no monsters come to the shop (the fork's shop had a spawner, which Fractal Hive used)
	@Override
	public Actor addRespawner(){
		return null;
	}

	//back to where the hero entered from
	public void exitShop(){
		Level.beforeTransition();
		Invisibility.dispel();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = fromDepth;
		InterlevelScene.returnBranch = fromBranch;
		InterlevelScene.returnPos = fromPos;
		Game.switchScene(InterlevelScene.class);
	}

	private static final String FROM_DEPTH = "from_depth";
	private static final String FROM_BRANCH = "from_branch";
	private static final String FROM_POS = "from_pos";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(FROM_DEPTH, fromDepth);
		bundle.put(FROM_BRANCH, fromBranch);
		bundle.put(FROM_POS, fromPos);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		fromDepth = bundle.getInt(FROM_DEPTH);
		fromBranch = bundle.getInt(FROM_BRANCH);
		fromPos = bundle.getInt(FROM_POS);
	}

	// ------------------------------------------------------------------ entering

	private static List<Item> pendingItems = new ArrayList<>();
	private static Layout chosenLayout;
	private static int pendingFromDepth, pendingFromBranch, pendingFromPos;

	//the hero goes into the shop with these items for sale. Each visit builds a new shop: the fork loaded the shop
	//of an earlier visit of the same depth again, with what was left in it and without the new items.
	public static void enter(List<Item> items){
		pendingItems = new ArrayList<>(items);
		chosenLayout = layoutFor(items.size());
		pendingFromDepth = Dungeon.depth;
		pendingFromBranch = Dungeon.branch;
		pendingFromPos = Dungeon.hero().pos;
		Dungeon.generatedLevels.remove(Integer.valueOf(Dungeon.depth + 1000 * BlackjackBranch.ID));

		Level.beforeTransition();
		Invisibility.dispel();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = Dungeon.depth;
		InterlevelScene.returnBranch = BlackjackBranch.ID;
		InterlevelScene.returnPos = chosenLayout.heroPos;
		Game.switchScene(InterlevelScene.class);
	}

	//the first layout with a place for every item, else the largest
	public static Layout layoutFor(int count){
		Layout l = null;
		for (Layout x : LAYOUTS){
			l = x;
			if (x.itemPositions.length >= count) break;
		}
		return l;
	}

	// ------------------------------------------------------------------ layouts

	//# wall, . floor, ~ region decoration, p item place, k the keeper (on a pedestal), @ where the hero arrives
	public static class Layout {
		public final int width, height, heroPos, keeperPos;
		public final int[] terrain, itemPositions;

		Layout(String... rows){
			height = rows.length;
			width = rows[0].replace(" ", "").length();
			terrain = new int[width * height];
			ArrayList<Integer> items = new ArrayList<>();
			int hero = -1, keeper = -1, pos = 0;
			for (String row : rows){
				String line = row.replace(" ", "");
				if (line.length() != width) throw new IllegalStateException("bad line length: " + line);
				for (char c : line.toCharArray()){
					switch (c){
						case '#': terrain[pos] = Terrain.WALL; break;
						case '.': terrain[pos] = Terrain.EMPTY; break;
						case '~': terrain[pos] = Terrain.REGION_DECO; break;
						case 'p': terrain[pos] = Terrain.EMPTY_SP; items.add(pos); break;
						case 'k': terrain[pos] = Terrain.PEDESTAL; keeper = pos; break;
						case '@': terrain[pos] = Terrain.EMPTY; hero = pos; break;
						default: throw new IllegalStateException("unknown map character " + c);
					}
					pos++;
				}
			}
			if (hero < 0 || keeper < 0) throw new IllegalStateException("a layout needs a hero and a keeper");
			heroPos = hero;
			keeperPos = keeper;
			itemPositions = new int[items.size()];
			for (int i = 0; i < items.size(); i++) itemPositions[i] = items.get(i);
		}
	}

	public static final Layout[] LAYOUTS = {
			new Layout(
					"# # # # # # # # #",
					"# . . . . . . . #",
					"# . ~ . k . ~ . #",
					"# . . . p . . . #",
					"# . . . . . . . #",
					"# . . . . . . . #",
					"# # # # @ # # # #",
					"# # # # . # # # #"),
			new Layout(
					"# # # # # # #",
					"# p . . . p #",
					"# p . k . p #",
					"# p . . . p #",
					"# p . @ . p #",
					"# p . . . p #",
					"# # # # # # #"),
			new Layout(
					"# # # # # # # # # # #",
					"# # . . . . . . . # #",
					"# . p p . k . p p . #",
					"# . p p . . . p p . #",
					"# . . . . . . . . . #",
					"# . p p . . . p p . #",
					"# . p p . . . p p . #",
					"# . . . . . . . . . #",
					"# . p p . . . p p . #",
					"# . p p . @ . p p . #",
					"# # . . . . . . . # #",
					"# # # # # # # # # # #"),
			new Layout(
					"# # # # # # # # # # # # # # #",
					"# # # # # # . p . # # # # # #",
					"# # # # # . p . p . # # # # #",
					"# # # # . p . . . p . # # # #",
					"# # # . p . . . . . p . # # #",
					"# # . p . . . k . . . p . # #",
					"# . p . . p . . . p . . p . #",
					"# p . . p p . . . p p . . p #",
					"# . p . . p . . . p . . p . #",
					"# # . p . . . @ . . . p . # #",
					"# # # . p . . . . . p . # # #",
					"# # # # . p . . . p . # # # #",
					"# # # # # . p . p . # # # # #",
					"# # # # # # . p . # # # # # #",
					"# # # # # # # # # # # # # # #"),
			new Layout(
					"# # # # # # # # # # # # # # # # #",
					"# # # # # # ~ p p p ~ # # # # # #",
					"# # # # # # p . . . p # # # # # #",
					"# # # # # # p . . . p # # # # # #",
					"# # # # # # p . . . p # # # # # #",
					"# # # # # # p . . . p # # # # # #",
					"# ~ p p p p p . k . p p p p p ~ #",
					"# p . . . . . . . . . . . . . p #",
					"# p . . . . . . . . . . . . . p #",
					"# p . . . . . . . . . . . . . p #",
					"# ~ p p p p p . @ . p p p p p ~ #",
					"# # # # # # p . . . p # # # # # #",
					"# # # # # # p . . . p # # # # # #",
					"# # # # # # p . . . p # # # # # #",
					"# # # # # # p . . . p # # # # # #",
					"# # # # # # ~ p p p ~ # # # # # #",
					"# # # # # # # # # # # # # # # # #"),
			new Layout(
					"# # # # # # # # # # # # # # # # # # # # #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p k p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . . . . . . . . . . . . . . . . . . . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p @ p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# . p p . p p . p p . p p . p p . p p . #",
					"# # # # # # # # # # # # # # # # # # # # #"),
			new Layout(
					"# # # # # # # # # # # # # # # # # # # # # # # # #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p . . . p p p p p p p p p p #",
					"# p p p p p p p p p p . k . p p p p p p p p p p #",
					"# p p p p p p p p p p . . . p p p p p p p p p p #",
					"# p p p p p p p p p p . @ . p p p p p p p p p p #",
					"# p p p p p p p p p p . . . p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# p p p p p p p p p p p p p p p p p p p p p p p #",
					"# # # # # # # # # # # # # # # # # # # # # # # # #")
	};
}

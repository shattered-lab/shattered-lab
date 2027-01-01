/*
 * Shattered Lab
 * Floor 0: a library with every item in the game.
 *
 * The core is flanked by two retractable pack wings, accessed from the arena.
 * Core layout (top view):
 *   +-------------------------------------+
 *   |        MOD SECTION (full width)     |
 *   +------------+-------+----------------+
 *   | artifacts  |       | stones/seeds   |
 *   | wands      | hall  | alchemy        |
 *   | weapons    | (hero | POTIONS        |
 *   | thrown/arm | here) | scrolls        |
 *   | enchants   |       | food and bombs |
 *   |            |       | glyphs         |
 *   +------------+-------+----------------+
 *   | misc       | down  | quest          |
 *   +------------+-------+----------------+
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Alchemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.SurfaceScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.Reflection;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LibraryLevel extends Level {

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
		viewDistance = 14;
	}

	// ===== geometry =====
	private static final int CORE = 39;
	//Reserve the two galleries up front. Toggling a pack never changes a cell index.
	private static final int PAD = 18;
	public static final int W = CORE + 2*PAD;
	private static final int CORE_H = 62;
	public static final int H = 88;

	private static final int SIDE_W = 14;          //inner width of a side room
	private static final int LEFT_X = PAD+1;           //left rooms: x 1..14
	private static final int HALL_X = PAD+16;          //hall: x 16..22
	private static final int HALL_W = 7;
	private static final int RIGHT_X = PAD+24;         //right rooms: x 24..37
	private static final int TOP_Y = 1;            //mod section: y 1..4
	private static final int TOP_H = 4;
	private static final int MID_Y = 6;            //side rooms: y 6..34
	private static final int MID_H = 29;
	private static final int BOT_Y = 36;           //bottom rooms: y 36..40
	private static final int BOT_H = 5;
	private static final int ARENA_Y = 42;         //arena: y 42..50, full width
	private static final int ARENA_H = 9;
	//dummies and the bestiary lectern on the arena
	private static final int[][] DUMMIES = {{5, 45}, {11, 47}, {27, 47}, {33, 45}};
	private static final int LECTERN_X = PAD+15, LECTERN_Y = 43;
	private static final int PLAY_Y = 52;          //trap range, garden and wells: y 52..60
	private static final int PLAY_H = 9;
	private static final int TRAPS_W = 22;         //trap range: x 1..22

	public static final int SPAWN = (MID_Y + 14) * W + HALL_X + HALL_W/2;  //hall center, stairs up
	public static final int EXIT_CELL = (ARENA_Y + ARENA_H - 1) * W + HALL_X + HALL_W/2;

	//Two banks around the stairs. Keep the paths to the garden and trap range clear.
	private static final int GATE_ROW = (ARENA_Y + ARENA_H - 1) * W + PAD;
	public static final int[] GATE_SLOTS = {
			GATE_ROW+14, GATE_ROW+24, GATE_ROW+17, GATE_ROW+21,
			GATE_ROW-3*W+14, GATE_ROW-3*W+24, GATE_ROW-3*W+17, GATE_ROW-3*W+21,
			GATE_ROW-6*W+17,  //a third bank row above the stairs (the Abyss)
			GATE_ROW-6*W+21,  //the same row, right of the hall (the Antiworld door)
			GATE_ROW-6*W+24   //further right (Choco's clearing); left of the hall is the bestiary's lectern
	};
	public static final int GATE_TERRAIN = Terrain.PEDESTAL;

	public static boolean inCore(int cell){ return cell/W < CORE_H && cell%W >= PAD && cell%W < W-PAD; }

	//the cell of a branch's gate, -1 if it has no place
	public static int gateCell(Branch b){
		int i = Branches.libraryGates().indexOf(b);
		return i >= 0 && i < GATE_SLOTS.length ? GATE_SLOTS[i] : -1;
	}

	// ===== shelves =====
	public static class Shelf {
		public final LibraryCatalog.Maker maker;
		public final String sig;
		public final Class<? extends Item> cls;
		public final boolean blocked;

		Shelf(LibraryCatalog.Maker maker){
			this.maker = maker;
			Item sample = maker.make();
			this.cls = sample.getClass();
			this.sig = signature(sample);
			this.blocked = Challenges.isItemBlocked(sample);
		}
	}

	private static class Label {
		final String key;
		final float x, y; //in cells
		final int color;
		final int align; //-1: x = left edge, 0: x = center, 1: x = right edge
		Label(String key, float x, float y, int color, int align){
			this.key = key; this.x = x; this.y = y; this.color = color; this.align = align;
		}
	}

	private LinkedHashMap<Integer, Shelf> shelves = new LinkedHashMap<>();
	private LinkedHashMap<Integer, Class<?>> trapSpots = new LinkedHashMap<>();
	private LinkedHashMap<Integer, Class<?>> gardenSpots = new LinkedHashMap<>();
	private LinkedHashMap<Integer, Class<?>> wellSpots = new LinkedHashMap<>();
	private ArrayList<Label> labels = new ArrayList<>();
	private int[] originalMap;

	public static String signature(Item item){
		String s = item.getClass().getName();
		if (item instanceof Weapon && ((Weapon) item).enchantment != null){
			s += "|" + ((Weapon) item).enchantment.getClass().getName();
		}
		if (item instanceof Armor && ((Armor) item).glyph != null){
			s += "|" + ((Armor) item).glyph.getClass().getName();
		}
		return s;
	}

	//for the self-test
	public java.util.Map<Integer, Class<?>> testTraps(){ return trapSpots; }
	public java.util.Map<Integer, Class<?>> testGarden(){ return gardenSpots; }
	public java.util.Map<Integer, Class<?>> testWells(){ return wellSpots; }

	public Shelf shelfAt(int cell){
		return shelves.get(cell);
	}

	//true if the cell holds the display copy itself (not something the player dropped on it)
	public boolean isShelfItem(int cell, Item item){
		Shelf s = shelves.get(cell);
		return s != null && item != null && (inCore(cell) ? s.sig.equals(signature(item)) : item == displays.get(cell));
	}

	// ===== music and tiles =====

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.THEME_1, true);
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	// ===== building =====

	@Override
	protected boolean build() {
		setSize(W, H);
		originalMap = paint(map);

		LevelTransition entry = new LevelTransition(this, SPAWN, LevelTransition.Type.SURFACE);
		transitions.add(entry);
		LevelTransition exit = new LevelTransition(this, EXIT_CELL, LevelTransition.Type.REGULAR_EXIT);
		transitions.add(exit);
		syncGates(false);

		feeling = Feeling.NONE;
		return true;
	}

	// ===== branch gates =====

	private Group gateVisuals;

	//turns gate statues into gates and back as branch packs are switched on and off; draws no random
	//numbers. A gate is a pedestal with a transition to the branch's entry depth.
	private void syncGates(boolean inScene){
		ArrayList<Branch> gates = Branches.libraryGates();
		if (originalMap == null || width != W) return;
		boolean changed = syncWings(inScene);
		for (int i = 0; i < GATE_SLOTS.length; i++){
			int cell = GATE_SLOTS[i];
			Branch b = i < gates.size() ? gates.get(i) : null;
			boolean open = b != null && Branches.gateOpen(b);
			LevelTransition t = null;
			for (LevelTransition x : transitions) if (x.cell() == cell) t = x;
			if (open){
				if (t == null || t.destBranch != b.id() || t.destDepth != b.entryDepth()){
					if (t != null) transitions.remove(t);
					transitions.add(new LevelTransition(this, cell, LevelTransition.Type.BRANCH_EXIT,
							b.entryDepth(), b.id(), LevelTransition.Type.BRANCH_ENTRANCE));
					changed = true;
				}
				if (map[cell] != GATE_TERRAIN){
					setTile(cell, GATE_TERRAIN, inScene);
					changed = true;
				}
			} else {
				if (t != null){
					transitions.remove(t);
					changed = true;
				}
				boolean free = findMob(cell) == null && heaps.get(cell) == null
						&& !heroAt(cell);
				if (map[cell] != originalMap[cell] && free){
					setTile(cell, originalMap[cell], inScene);
					changed = true;
				}
			}
		}
		if (changed && inScene) Game.runOnRenderThread(this::drawGates);
	}

	private void setTile(int cell, int terrain, boolean inScene){
		set(cell, terrain, this);
		if (inScene) GameScene.updateMap(cell);
	}

	private void drawGates(){
		if (visuals == null) return;
		if (gateVisuals != null) gateVisuals.killAndErase();
		gateVisuals = new Group();
		visuals.add(gateVisuals);
		for (Map.Entry<Integer, ArrayList<ContentPack>> entry : roomDoors.entrySet()){
			int door = entry.getKey();
			boolean left = door%W < PAD;
			float center = door%W + 0.5f + (left ? -1 : 1)*(SIDE_W+1)/2f;
			for (ContentPack pack : entry.getValue()){
				Branches.sign(gateVisuals, center, firstItems.get(pack)/W-1, pack.title(), 0xFFDD88, SIDE_W*16-10);
			}
		}
		for (int cell : packTraps){
			Branches.sign(gateVisuals, cell%W+0.5f, cell/W-1, Messages.get(trapSpots.get(cell), "sign"), 0xFFAA88, 88);
		}
		for (LevelTransition t : transitions){
			if (t.type != LevelTransition.Type.BRANCH_EXIT) continue;
			Branch b = Branches.byId(t.destBranch);
			if (b != null) Branches.gate(gateVisuals, t.cell(), W, b.sign(), b.signColor());
		}
		if (wallVisuals != null && wallVisuals.parent != null) drawAisleSigns();
	}

	//The aisle signs are wider than the two-cell aisle, so they hang above the walls instead of under them.
	private Group aisleSigns;

	@Override
	public Group addWallVisuals() {
		super.addWallVisuals();
		drawAisleSigns();
		return wallVisuals;
	}

	private void drawAisleSigns(){
		if (aisleSigns != null) aisleSigns.killAndErase();
		aisleSigns = new Group();
		wallVisuals.add(aisleSigns);
		for (Map.Entry<Integer, ArrayList<ContentPack>> entry : roomDoors.entrySet()){
			int door = entry.getKey();
			boolean left = door%W < PAD;
			ArrayList<ContentPack> packs = entry.getValue();
			StringBuilder sign = new StringBuilder();
			for (int i=0; i<packs.size(); i++){
				ContentPack pack = packs.get(i);

				// The aisle sign lists the rows in floor order, with the mod name only once.
				String name = Messages.get(LibraryLevel.class, "door_"+pack.id());
				if (Messages.NO_TEXT_FOUND.equals(name)) name = pack.title();
				int split = name.indexOf(": ");
				if (i == 0 && split >= 0) sign.append(name, 0, split+1).append("\n");
				if (i > 0) sign.append("\n");
				boolean arrow = i == (packs.size()-1)/2;
				if (left && arrow) sign.append("< ");
				sign.append(split < 0 ? name : name.substring(split+2));
				if (!left && arrow) sign.append(" >");
			}
			float row = door/W - (packs.size()%2 == 1 ? 0.25f : 0);
			// beside the door without covering it; the rest hangs over the core wall
			Branches.sign(aisleSigns, door%W + (left ? 2.5f : -1.5f), row, sign.toString(), 0xEEDDAA, 40);
		}
	}

	//draws the map into target and fills shelves/labels; returns a copy of the map
	private int[] paint(int[] target){
		shelves = new LinkedHashMap<>();
		labels = new ArrayList<>();
		trapSpots = new LinkedHashMap<>();
		gardenSpots = new LinkedHashMap<>();
		wellSpots = new LinkedHashMap<>();

		Arrays.fill(target, Terrain.WALL);

		//mod section on top
		fill(target, LEFT_X, TOP_Y, CORE-2, TOP_H, Terrain.EMPTY_SP);
		placeSection(LibraryCatalog.mod(), LEFT_X, TOP_Y, CORE-2, TOP_H, 0xFF66FF, 0);

		//hall
		fill(target, HALL_X, MID_Y-1, HALL_W, MID_H+3+BOT_H, Terrain.EMPTY);
		fill(target, HALL_X+2, MID_Y-1, 3, MID_H+3+BOT_H, Terrain.EMPTY_SP);

		//arena
		fill(target, LEFT_X, ARENA_Y, CORE-2, ARENA_H, Terrain.EMPTY);
		fill(target, HALL_X+2, ARENA_Y, 3, ARENA_H, Terrain.EMPTY_SP);
		target[LECTERN_Y*W + LECTERN_X] = Terrain.PEDESTAL;
		shelves.put(LECTERN_Y*W + LECTERN_X, new Shelf(LibraryCatalog.of(
				com.shatteredpixel.shatteredpixeldungeon.hacks.items.BestiaryBook.class)));
		target[GATE_SLOTS[0]] = target[GATE_SLOTS[1]] = Terrain.STATUE_SP;
		labels.add(new Label("sec_arena", HALL_X + HALL_W/2f, ARENA_Y - 1, 0xFF8866, 0));

		//trap range: every trap type on every other cell, so you can walk between them
		fill(target, LEFT_X, PLAY_Y, TRAPS_W, PLAY_H, Terrain.EMPTY_SP);
		target[(PLAY_Y-1)*W + PAD+12] = Terrain.DOOR;
		ArrayList<Class<?>> trapClasses = new ArrayList<>(
				com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary.TRAP.entities());
		int ti = 0;
		for (int ty = PLAY_Y + 2; ty <= PLAY_Y + 6 && ti < trapClasses.size(); ty += 2){
			for (int tx = PAD+2; tx <= PAD+TRAPS_W && ti < trapClasses.size(); tx += 2){
				int cell = ty*W + tx;
				target[cell] = Terrain.TRAP;
				trapSpots.put(cell, trapClasses.get(ti++));
			}
		}
		labels.add(new Label("sec_traps", LEFT_X + TRAPS_W/2f, PLAY_Y - 1, 0xFF6666, 0));

		//garden and wells
		fill(target, RIGHT_X, PLAY_Y, SIDE_W, PLAY_H, Terrain.EMPTY);
		target[(PLAY_Y-1)*W + PAD+30] = Terrain.DOOR;
		Class<?>[] seeds = com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.SEED.classes;
		int si = 0;
		for (int gy = PLAY_Y + 2; gy <= PLAY_Y + 4 && si < seeds.length; gy += 2){
			for (int gx = RIGHT_X + 1; gx < RIGHT_X + SIDE_W && si < seeds.length; gx += 2){
				int cell = gy*W + gx;
				target[cell] = Terrain.GRASS;
				gardenSpots.put(cell, seeds[si++]);
			}
		}
		int w1 = (PLAY_Y + 7)*W + RIGHT_X + 3, w2 = (PLAY_Y + 7)*W + RIGHT_X + 10;
		target[w1] = Terrain.WELL;
		target[w2] = Terrain.WELL;
		wellSpots.put(w1, com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth.class);
		wellSpots.put(w2, com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfAwareness.class);
		labels.add(new Label("sec_garden", RIGHT_X + SIDE_W/2f, PLAY_Y - 1, 0x88FF88, 0));

		//side rooms
		LibraryCatalog.Section[] left = {
				LibraryCatalog.artifacts(), LibraryCatalog.wandsRings(), LibraryCatalog.melee(),
				LibraryCatalog.missilesArmor(), LibraryCatalog.enchants()};
		LibraryCatalog.Section[] right = {
				LibraryCatalog.stonesSeeds(), LibraryCatalog.alchemy(), LibraryCatalog.potions(),
				LibraryCatalog.scrolls(), LibraryCatalog.foodBombs(), LibraryCatalog.glyphs()};
		column(target, left, LEFT_X, HALL_X-1);
		int alchemyTop = column(target, right, RIGHT_X, HALL_X+HALL_W);

		//alchemy pot in the alchemy room (bottom right corner)
		int potX = RIGHT_X + SIDE_W - 1;
		int potY = alchemyTop + 3;
		target[potY*W + potX] = Terrain.ALCHEMY;
		potCell = potY*W + potX;

		//bottom rooms
		fill(target, LEFT_X, BOT_Y, SIDE_W, BOT_H, Terrain.EMPTY_SP);
		target[(BOT_Y+1)*W + HALL_X-1] = Terrain.DOOR;
		doorSign("sec_misc", BOT_Y+1, true);
		placeSection(LibraryCatalog.misc(), LEFT_X, BOT_Y, SIDE_W, BOT_H, 0xFFFF44, 1);
		fill(target, RIGHT_X, BOT_Y, SIDE_W, BOT_H, Terrain.EMPTY_SP);
		target[(BOT_Y+1)*W + HALL_X+HALL_W] = Terrain.DOOR;
		doorSign("sec_quest", BOT_Y+1, false);
		placeSection(LibraryCatalog.quest(), RIGHT_X, BOT_Y, SIDE_W, BOT_H, 0xFFFF44, -1);

		//walls between rooms are bookshelves
		for (int i = 0; i < target.length; i++){
			int x = i % W, y = i / W;
			if (target[i] == Terrain.WALL && x > PAD && x < PAD+CORE-1 && y > 0 && y < CORE_H-1){
				target[i] = Terrain.BOOKSHELF;
			}
		}

		//statues along the hall (not blocking the doors)
		for (int y = MID_Y+2; y < MID_Y+MID_H-1; y += 6){
			if (Math.abs(y - SPAWN / W) <= 1) continue;
			for (int x : new int[]{HALL_X, HALL_X+HALL_W-1}){
				int wallX = x == HALL_X ? x-1 : x+1;
				boolean nearDoor = false;
				for (int dy = -1; dy <= 1; dy++){
					if (target[(y+dy)*W + wallX] == Terrain.DOOR) nearDoor = true;
				}
				if (!nearDoor) target[y*W + x] = Terrain.STATUE_SP;
			}
		}

		//stairs
		target[SPAWN] = Terrain.ENTRANCE_SP;
		target[EXIT_CELL] = Terrain.EXIT;

		labels.add(new Label("up", SPAWN % W + 0.5f, SPAWN / W + 1.0f, 0xAAFFAA, 0));
		labels.add(new Label("down", EXIT_CELL % W + 0.5f, EXIT_CELL / W - 2f, 0xAAFFAA, 0));

		return target.clone();
	}

	private int potCell = -1;

	//builds a column of rooms; returns the top of the alchemy room (for the pot), if any
	private int column(int[] target, LibraryCatalog.Section[] sections, int x, int doorX){
		int needed = 0;
		for (LibraryCatalog.Section s : sections) needed += roomHeight(s);
		needed += sections.length - 1;
		int extra = MID_H - needed;

		int y = MID_Y;
		int alchemyTop = -1;
		for (int i = 0; i < sections.length; i++){
			LibraryCatalog.Section s = sections[i];
			int h = roomHeight(s);
			//extra rows go to the last rooms
			if (extra > 0 && i >= sections.length - extra){
				h++;
			}
			if (i == sections.length-1){
				h = MID_Y + MID_H - y;
			}
			fill(target, x, y, SIDE_W, h, Terrain.EMPTY_SP);
			target[(y+1)*W + doorX] = Terrain.DOOR;
			doorSign(s.key, y+1, x == LEFT_X);
			if (s.key.equals("sec_alchemy")) alchemyTop = y;
			placeSection(s, x, y, SIDE_W, h, 0xFFFF44, x == LEFT_X ? 1 : -1);
			y += h + 1;
		}
		return alchemyTop;
	}

	//short sign in the hall right by the door: "< WEAPONS" on the left, "POTIONS >" on the right
	private void doorSign(String key, int row, boolean leftSide){
		if (leftSide){
			labels.add(new Label("door_" + key, HALL_X + 0.15f, row, 0xEEDDAA, -1));
		} else {
			labels.add(new Label("door_" + key, HALL_X + HALL_W - 0.15f, row, 0xEEDDAA, 1));
		}
	}

	private static int roomHeight(LibraryCatalog.Section s){
		return Math.max(3, s.rows.size()*2 - 1);
	}

	//item rows on every other line (item row, aisle, item row...)
	//room label - a sign centered on the bookshelf wall above it
	private void placeSection(LibraryCatalog.Section s, int x, int y, int w, int h, int color, int align){
		int row = 0;
		for (ArrayList<LibraryCatalog.Maker> items : s.rows){
			int ry = y + row*2;
			if (ry >= y + h) break;
			int start = x + Math.max(0, (w - items.size()) / 2);
			for (int i = 0; i < items.size() && i < w; i++){
				shelves.put(ry*W + start + i, new Shelf(items.get(i)));
			}
			row++;
		}
		labels.add(new Label(s.key, x + w/2f, y - 1, color, 0));
	}

	private static void fill(int[] target, int x, int y, int w, int h, int value){
		for (int j = y; j < y + h; j++){
			for (int i = x; i < x + w; i++){
				target[j*W + i] = value;
			}
		}
	}

	@Override
	public void create() {
		super.create();
		//the whole library is visible at once
		for (int i = 0; i < length(); i++){
			visited[i] = mapped[i] = inCore(i) || map[i] != Terrain.WALL;
		}
		if (potCell != -1){
			Blob.seed(potCell, 1, Alchemy.class, this);
		}
		restockPlayground();
	}

	//Only retract a plant grown by the Library. A player can plant their own seed on the same cell.
	private final LinkedHashMap<Integer,Plant> packBeds = new LinkedHashMap<>();

	//Use the two spare beds, then a third row, without moving any existing plant or well.
	private static int bedCell(int i){
		return i<2 ? (PLAY_Y+4)*W+RIGHT_X+11+2*i : (PLAY_Y+6)*W+RIGHT_X+1+2*(i-2);
	}

	private void syncGarden(ArrayList<ContentPack> packs, boolean inScene){
		ArrayList<Class<?>> seeds = new ArrayList<>(), wells = new ArrayList<>();
		for (int i=0; i<9; i++) gardenSpots.remove(bedCell(i));
		for (Map.Entry<Integer,Shelf> entry : shelves.entrySet()){
			Shelf shelf = entry.getValue();
			if (!inCore(entry.getKey()) && !shelf.blocked && Plant.Seed.class.isAssignableFrom(shelf.cls)
					&& !gardenSpots.containsValue(shelf.cls) && !seeds.contains(shelf.cls)) seeds.add(shelf.cls);
		}
		for (ContentPack pack : packs) wells.addAll(pack.libraryWells());
		for (int i=0; i<9; i++){
			int cell = bedCell(i);
			Class<?> seed = i<seeds.size() ? seeds.get(i) : null;
			Plant plant = plants.get(cell);
			if (plant != null && plant == packBeds.get(cell)
					&& plant.getClass() != (seed == null ? null : seed.getDeclaringClass())){
				plants.remove(cell);
				packBeds.remove(cell);
				if (map[cell] == Terrain.GRASS) set(cell,Terrain.EMPTY,this);
				if (inScene) GameScene.updateMap(cell);
			}
			if (seed != null){
				gardenSpots.put(cell,seed);
				if (map[cell] == Terrain.EMPTY) set(cell,Terrain.GRASS,this);
			}
		}
		int i = 0;
		for (int col : new int[]{6, 8, 1, 12}){
			int cell = (PLAY_Y+7)*W+RIGHT_X+col;
			Class<?> type = i<wells.size() ? wells.get(i++) : null;
			wellSpots.remove(cell);
			for (Blob blob : blobs.values()){
				if (blob instanceof WellWater && blob.getClass() != type && blob.cur != null && blob.cur[cell] > 0) blob.clear(cell);
			}
			if (type == null){
				if (map[cell] == Terrain.WELL || map[cell] == Terrain.EMPTY_WELL) setTile(cell,Terrain.EMPTY,inScene);
			} else wellSpots.put(cell,type);
		}
		restockGarden(inScene);
	}

	//Registered traps keep their cells even if an earlier pack is switched off.
	private static final int[] TRAP_COLUMNS = {8, 14, 2, 20};
	private final ArrayList<Integer> packTraps = new ArrayList<>();

	private void syncPackTraps(ArrayList<ContentPack> packs, boolean inScene){
		packTraps.clear();
		int slot = 0;
		for (ContentPack pack : Packs.all()){
			for (Class<? extends Trap> type : pack.libraryTraps()){
				if (slot >= TRAP_COLUMNS.length) throw new IllegalStateException("Trap range full");
				int col = TRAP_COLUMNS[slot++];
				int cell = (PLAY_Y+PLAY_H-1)*W + PAD+col;
				if (packs.contains(pack)){
					trapSpots.put(cell,type);
					packTraps.add(cell);
					armTrap(cell,type,inScene);
				} else {
					trapSpots.remove(cell);
					Trap old = traps.get(cell);
					if (type.isInstance(old) && !old.reclaimed) setTile(cell,originalMap[cell],inScene);
				}
			}
		}
	}

	private void armTrap(int cell, Class<?> type, boolean inScene){
		Trap trap = traps.get(cell);
		if (packTraps.contains(cell) && (heroAt(cell) || findMob(cell) != null || heaps.get(cell) != null
				|| plants.get(cell) != null || trap != null && (trap.reclaimed || !type.isInstance(trap)))) return;
		if (!type.isInstance(trap)){
			trap = (Trap)Reflection.newInstance(type);
			if (trap == null) return;
			traps.put(cell,trap.set(cell));
		}
		trap.active = true;
		if (inScene && !trap.visible) trap.reveal();
		else trap.visible = true;
		if (map[cell] != Terrain.TRAP && Actor.findChar(cell) == null) setTile(cell,Terrain.TRAP,inScene);
	}

	//arms traps, plants seeds, fills wells
	private void restockPlayground(){
		boolean inScene = Dungeon.level == this;
		for (Map.Entry<Integer, Class<?>> e : trapSpots.entrySet()){
			armTrap(e.getKey(),e.getValue(),inScene);
		}
		restockGarden(inScene);
	}

	private void restockGarden(boolean inScene){
		for (Map.Entry<Integer, Class<?>> e : gardenSpots.entrySet()){
			int cell = e.getKey();
			if (plants.get(cell) != null || Actor.findChar(cell) != null || heaps.get(cell) != null) continue;
			Plant.Seed seed = (Plant.Seed) Reflection.newInstance(e.getValue());
			if (seed == null) continue;
			if (inScene){
				plant(seed, cell);
			} else {
				plants.put(cell, seed.couch(cell, this));
			}
			if (originalMap[cell] == Terrain.EMPTY && plants.get(cell) != null) packBeds.put(cell, plants.get(cell));
		}
		for (Map.Entry<Integer, Class<?>> e : wellSpots.entrySet()){
			int cell = e.getKey();
			if (map[cell] == Terrain.EMPTY_WELL || blobs.get(e.getValue()) == null
					|| blobs.get(e.getValue()).cur == null || blobs.get(e.getValue()).cur[cell] <= 0){
				if (map[cell] != Terrain.WELL){
					set(cell, Terrain.WELL, this);
					if (inScene) GameScene.updateMap(cell);
				}
				boolean added = blobs.get(e.getValue()) == null;
				WellWater water = Blob.seed(cell, 1, (Class<? extends WellWater>) e.getValue(), this);
				if (inScene && added) GameScene.add(water);
			}
		}
	}

	@Override
	public Mob createMob() {
		return null;
	}

	//no monsters spawn in the library (e.g. during ascension)
	@Override
	public boolean spawnMob(int disLimit) {
		return false;
	}

	@Override
	protected void createMobs() {
		respawnDummies();
	}

	//dummies come back if they get destroyed anyway
	private void respawnDummies(){
		for (int[] d : DUMMIES){
			int cell = d[1]*W + PAD+d[0];
			boolean found = false;
			for (Mob m : mobs){
				if (m instanceof TrainingDummy && m.pos == cell) { found = true; break; }
			}
			if (found || Actor.findChar(cell) != null) continue;
			TrainingDummy dummy = new TrainingDummy();
			dummy.pos = cell;
			if (Dungeon.level == this){
				GameScene.add(dummy);
			} else {
				mobs.add(dummy);
			}
		}
	}

	//tapping a shelf: the bestiary opens summon, anything else opens the "take" window
	public static void onShelfTap(Heap heap, Shelf shelf){
		if (heap.peek() instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.items.BestiaryBook){
			final LibraryCatalog.Maker maker = shelf.maker;
			Item book = heap.peek();
			GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(
					new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite(book),
					Messages.titleCase(book.name()), book.desc(),
					Messages.get(LibraryLevel.class, "lectern_summon"),
					Messages.get(LibraryLevel.class, "lectern_take")){
				@Override
				protected void onSelect(int index) {
					if (index == 0) GameScene.show(new WndSummon());
					else if (index == 1) WndLibraryItem.take(maker, 1);
				}
			});
		} else {
			GameScene.show(new WndLibraryItem(heap, shelf));
		}
	}

	@Override
	protected void createItems() {
		for (Map.Entry<Integer, Shelf> e : shelves.entrySet()){
			restockShelf(e.getKey(), e.getValue());
		}
	}

	private void restockShelf(int cell, Shelf shelf){
		if (shelf.blocked) return;
		if (!inCore(cell)){
			if (heaps.get(cell) == null && plants.get(cell) == null && traps.get(cell) == null){
				Random.pushGenerator(cell);
				try {
					stockDisplay(cell, shelf, Dungeon.level == this);
				} finally {
					Random.popGenerator();
				}
			}
			return;
		}
		Heap heap = heaps.get(cell);
		if (heap != null){
			for (Item i : heap.items){
				if (shelf.sig.equals(signature(i))) return;
			}
		}
		Item item = shelf.maker.make();
		if (item == null) return;
		Heap h = drop(item, cell);
		h.seen = true;
	}

	public void restockAll(){
		syncGates(Dungeon.level == this);
		for (Map.Entry<Integer, Shelf> e : shelves.entrySet()){
			restockShelf(e.getKey(), e.getValue());
		}
		repairShelves();
		respawnDummies();
		restockPlayground();
	}

	//burnt bookshelves and doors repair themselves
	private void repairShelves(){
		if (originalMap == null) return;
		Blob fire = blobs.get(Fire.class);
		for (int i = 0; i < length(); i++){
			int orig = originalMap[i];
			if (!inCore(i) || isGateSlot(i)) continue; //gates come and go with their packs (syncGates)
			if ((orig == Terrain.BOOKSHELF || orig == Terrain.DOOR || orig == Terrain.STATUE_SP)
					&& map[i] != orig && map[i] != Terrain.OPEN_DOOR
					&& (fire == null || fire.cur == null || fire.cur[i] <= 0)
					&& Actor.findChar(i) == null && heaps.get(i) == null){
				set(i, orig, this);
				if (Dungeon.level == this) GameScene.updateMap(i);
			}
		}
	}

	//library keeper: every few turns puts items back on the shelves
	public static class Keeper extends Actor {
		{
			actPriority = BUFF_PRIO;
		}

		@Override
		protected boolean act() {
			if (Dungeon.level instanceof LibraryLevel){
				((LibraryLevel) Dungeon.level).restockAll();
			}
			spend(5f);
			return true;
		}
	}

	@Override
	public Actor addRespawner() {
		Keeper k = new Keeper();
		Actor.addDelayed(k, 1f);
		return k;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = SPAWN + i;
			if (passable[cell] && Actor.findChar(cell) == null){
				candidates.add(cell);
			}
		}
		return candidates.isEmpty() ? -1 : Random.element(candidates);
	}

	private static boolean isGateSlot(int cell){
		for (int g : GATE_SLOTS) if (g == cell) return true;
		return false;
	}

	// ===== transitions =====

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (transition.type == LevelTransition.Type.BRANCH_EXIT){
			//a gate to a content pack branch: its window asks before the hero goes through
			Branch b = Branches.byId(transition.destBranch);
			if (b != null && Branches.gateOpen(b)) b.enterFromLibrary(hero, transition);
			return false;
		}
		if (transition.type == LevelTransition.Type.SURFACE){
			if (hero.belongings.getItem( Amulet.class ) == null) {
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show( new WndMessage( Messages.get(Hero.class, "leave") ) );
					}
				});
				return false;
			} else {
				Statistics.ascended = true;
				Game.switchScene(SurfaceScene.class, new Game.SceneChangeCallback() {
					@Override
					public void beforeCreate() {
					}

					@Override
					public void afterCreate() {
						Badges.validateHappyEnd();
						Dungeon.win( Amulet.class );
						Dungeon.deleteGame( GamesInProgress.curSlot, true );
						Badges.saveGlobal();
					}
				});
				return true;
			}
		}
		return super.activateTransition(hero, transition);
	}

	// ===== section labels =====

	@Override
	public Group addVisuals() {
		super.addVisuals();
		for (Label l : labels){
			RenderedTextBlock t = new RenderedTextBlock(6 * PixelScene.defaultZoom);
			t.text(Messages.get(LibraryLevel.class, l.key));
			t.zoom(1f / PixelScene.defaultZoom);
			t.hardlight(l.color);
			float tw = t.width(), th = t.height();
			float left = l.align == 0 ? l.x * 16f - tw / 2f
					: (l.align > 0 ? l.x * 16f - tw : l.x * 16f);
			float top = l.y * 16f + (16f - th) / 2f;

			ColorBlock frame = new ColorBlock(tw + 6, th + 4, 0xFF8A6A3A);
			frame.x = left - 3; frame.y = top - 2;
			visuals.add(frame);
			ColorBlock plate = new ColorBlock(tw + 4, th + 2, 0xFF221A12);
			plate.x = left - 2; plate.y = top - 1;
			visuals.add(plate);

			t.setPos(left, top);
			visuals.add(t);
		}
		drawGates();
		return visuals;
	}

	@Override
	public String tileName(int tile) {
		switch (tile) {
			case Terrain.BOOKSHELF:
				return Messages.get(LibraryLevel.class, "shelf_name");
			default:
				return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.BOOKSHELF:
				return Messages.get(LibraryLevel.class, "shelf_desc");
			case Terrain.ENTRANCE_SP:
				return Messages.get(LibraryLevel.class, "entrance_desc");
			default:
				return super.tileDesc(tile);
		}
	}

	// ===== content pack rooms =====

	private final LinkedHashMap<Integer, ArrayList<ContentPack>> roomDoors = new LinkedHashMap<>();
	private final LinkedHashMap<ContentPack, Integer> firstItems = new LinkedHashMap<>();
	private final LinkedHashMap<Integer, Item> displays = new LinkedHashMap<>();
	private ArrayList<ContentPack> layout;
	private boolean pendingClosure;

	public int firstItemCell(ContentPack pack){
		Integer cell = firstItems.get(pack);
		return cell == null ? -1 : cell;
	}

	public void refreshPacks(){
		if (Dungeon.level == this) syncGates(true);
	}

	private boolean heroAt(int cell){
		return Party.heroAt(cell) != null
				&& (Dungeon.level == this || InterlevelScene.mode == InterlevelScene.Mode.CONTINUE);
	}

	//A player's drop must never stack into a display or turn into a free catalog item.
	@Override
	public Heap drop(Item item, int cell){
		if (displays.containsKey(cell) && item != null && !Challenges.isItemBlocked(item)){
			removeDisplay(cell);
		}
		return super.drop(item, cell);
	}

	private void removeDisplay(int cell){
		Item display = displays.remove(cell);
		Heap heap = heaps.get(cell);
		if (heap == null || !heap.items.remove(display)) return;
		if (heap.isEmpty()){
			heaps.remove(cell);
			if (heap.sprite != null) heap.sprite.kill();
		} else if (heap.sprite != null){
			heap.sprite.view(heap).place(cell);
		}
	}

	private void stockDisplay(int cell, Shelf shelf, boolean inScene){
		Heap heap = new Heap();
		heap.pos = cell;
		heap.seen = true;
		Item item = shelf.maker.make();
		heap.items.add(item);
		displays.put(cell, item);
		heaps.put(cell, heap);
		if (inScene) GameScene.add(heap);
	}

	private static final int CROSSING = 46;

	// A single-row category can share a room with two others from the same mod.
	// Group by the stable pack id prefix so changing language never moves a shelf.
	private static class DisplayRoom {
		final ArrayList<ContentPack> packs = new ArrayList<>();
		final ArrayList<List<LibraryCatalog.Maker>> rows = new ArrayList<>();
	}

	private static ArrayList<DisplayRoom> displayRooms(ArrayList<ContentPack> packs){
		ArrayList<DisplayRoom> rooms = new ArrayList<>();
		Map<String, DisplayRoom> open = new LinkedHashMap<>();
		for (ContentPack pack : packs){
			ArrayList<LibraryCatalog.Maker> items = new ArrayList<>();
			for (LibraryCatalog.Section section : pack.sections()){
				for (ArrayList<LibraryCatalog.Maker> row : section.rows) items.addAll(row);
			}
			if (items.isEmpty()) continue;
			boolean small = items.size() <= SIDE_W;
			String mod = pack.id().split("_", 2)[0];
			DisplayRoom room = small ? open.get(mod) : null;
			if (room == null){
				room = new DisplayRoom();
				rooms.add(room);
				if (small) open.put(mod, room);
			}
			room.packs.add(pack);
			for (int start=0; start<items.size(); start+=SIDE_W){
				room.rows.add(items.subList(start, Math.min(start+SIDE_W, items.size())));
			}
			if (room.packs.size() == 3) open.remove(mod);
		}
		return rooms;
	}

	//Keep the old coordinates when its original plan fits. In an overflowing catalog,
	//only consecutive rows of the same pack get closer: shared rooms still have separate
	//space for the title of every pack, and every catalog entry keeps a shelf.
	private static int roomStride(DisplayRoom room, boolean compact){
		return compact && room.packs.size() == 1 ? 1 : 2;
	}

	private static int roomHeight(DisplayRoom room, boolean compact){
		if (!compact || room.packs.size() > 1) return Math.max(4, 2*room.rows.size());
		return Math.max(3, room.rows.size()+1); //leave the door and at least one walking row inside
	}

	private static int[] roomLanes(ArrayList<DisplayRoom> rooms, int[] capacity, boolean compact){
		int[] used = new int[capacity.length], lanes = new int[rooms.size()];
		ArrayList<Integer> order = new ArrayList<>();
		for (int i=0; i<rooms.size(); i++) order.add(i);
		//Largest first in the fallback limits fragmentation. The painter still uses pack order.
		if (compact) java.util.Collections.sort(order, (a,b) -> Integer.compare(roomHeight(rooms.get(b),true),roomHeight(rooms.get(a),true)));
		for (int r : order){
			int height = roomHeight(rooms.get(r),compact), lane = -1;
			for (int i=0; i<used.length; i++){
				if (used[i]+height <= capacity[i] && (lane < 0 || used[i]*capacity[lane] < used[lane]*capacity[i])) lane = i;
			}
			if (lane < 0) return null;
			lanes[r] = lane;
			used[lane] += height;
		}
		return lanes;
	}

	//Each wing has a two-cell aisle next to the core. Rooms grow north and south from the arena.
	private void arrangeRooms(ArrayList<ContentPack> packs){
		for (int cell : new ArrayList<>(displays.keySet())) removeDisplay(cell);
		for (int c : new ArrayList<>(shelves.keySet())) if (!inCore(c)) shelves.remove(c);
		roomDoors.clear();
		firstItems.clear();
		int[] used = new int[4];
		int[] capacity = {CROSSING, CROSSING, H-CROSSING-2, H-CROSSING-2};
		ArrayList<DisplayRoom> rooms = displayRooms(packs);
		int[] lanes = roomLanes(rooms,capacity,false);
		boolean compact = lanes == null;
		if (compact) lanes = roomLanes(rooms,capacity,true);
		if (lanes == null) throw new IllegalStateException("Library shelves exceed the fixed galleries");
		for (int r=0; r<rooms.size(); r++){
			DisplayRoom room = rooms.get(r);
			int lane = lanes[r], height = roomHeight(room,compact), stride = roomStride(room,compact);
			int wall = lane < 2 ? CROSSING-used[lane]-height+1 : CROSSING+1+used[lane];
			used[lane] += height;
			boolean left = lane%2 == 0;
			int x = left ? 1 : W-1-SIDE_W;
			int divider = left ? x+SIDE_W : x-1;
			fill(originalMap, x, wall, SIDE_W, 1, Terrain.BOOKSHELF);
			fill(originalMap, x, wall+1, SIDE_W, height-1, Terrain.EMPTY_SP);
			fill(originalMap, x, wall+height, SIDE_W, 1, Terrain.BOOKSHELF);
			fill(originalMap, divider, wall, 1, height+1, Terrain.BOOKSHELF);
			int door = (wall+2)*W+divider;
			originalMap[door] = Terrain.DOOR;
			roomDoors.put(door, room.packs);
			for (int row=0; row<room.rows.size(); row++){
				ContentPack pack = room.packs.get(room.packs.size() == 1 ? 0 : row);
				List<LibraryCatalog.Maker> items = room.rows.get(row);
				int n = items.size();
				int start = (wall+1+stride*row)*W+x+(SIDE_W-n)/2;
				if (row == 0 || room.packs.size()>1) firstItems.put(pack,start);
				for (int i=0; i<n; i++) shelves.put(start+i, new Shelf(items.get(i)));
			}
		}
		for (int side=0; side<2; side++){
			int top = CROSSING-used[side]+1;
			int bottom = CROSSING+1+used[side+2];
			if (bottom == top) continue;
			fill(originalMap, side == 0 ? PAD-2 : W-PAD, top, 2, bottom-top+1, Terrain.EMPTY);
			fill(originalMap, side == 0 ? PAD : W-PAD-1, CROSSING-1, 1, 3, Terrain.EMPTY_SP);
		}
	}

	private boolean occupied(int cell){
		return heroAt(cell) || findMob(cell) != null || plants.get(cell) != null || traps.get(cell) != null
				|| heaps.get(cell) != null && heaps.get(cell).peek() != displays.get(cell);
	}

	private boolean syncWings(boolean inScene){
		ArrayList<ContentPack> packs = Packs.active();
		boolean rebuild = !packs.equals(layout);
		if (!rebuild && !pendingClosure) return false;
		if (rebuild){
			for (int y=1; y<H-1; y++){
				fill(originalMap, 1, y, PAD, 1, Terrain.WALL);
				fill(originalMap, W-PAD-1, y, PAD, 1, Terrain.WALL);
			}
			//Some catalog entries roll stats when made. Keep the run's generator intact.
			Random.pushGenerator(0L);
			try {
				arrangeRooms(packs);
				syncGarden(packs, inScene);
				syncPackTraps(packs, inScene);
			} finally {
				Random.popGenerator();
			}
			layout = packs;
		}
		int[] target = originalMap.clone();
		pendingClosure = false;
		for (int side=0; side<2; side++){
			int dir = side == 0 ? 1 : -1;
			int door = side == 0 ? PAD : W-PAD-1;
			int aisle = door-dir;
			//Keep an escape route for a hero, creature or dropped item in a closing room.
			for (int y=1; y<H-1; y++) for (int x=door; x>0 && x<W-1; x-=dir){
				int c = y*W+x;
				if (map[c] == Terrain.WALL || !occupied(c)) continue;
				if (originalMap[c] != Terrain.WALL && originalMap[c] != Terrain.BOOKSHELF) continue;
				pendingClosure = true;
				for (int xx=Math.min(x,aisle); xx<=Math.max(x,aisle); xx++) target[y*W+xx] = Terrain.EMPTY;
				for (int yy=Math.min(y,CROSSING); yy<=Math.max(y,CROSSING); yy++) target[yy*W+aisle] = Terrain.EMPTY;
				target[CROSSING*W+door] = Terrain.EMPTY_SP;
			}
			for (int y=1; y<H-1; y++) for (int x=door; x>0 && x<W-1; x-=dir){
				int cell = y*W+x;
				int tile = target[cell];
				if (map[cell] != tile && !(map[cell] == Terrain.OPEN_DOOR && tile == Terrain.DOOR)
						&& traps.get(cell) == null && plants.get(cell) == null) set(cell,tile,this);
				visited[cell] = mapped[cell] = tile != Terrain.WALL;
			}
		}
		if (rebuild){
			Random.pushGenerator(0L);
			try {
				for (Map.Entry<Integer,Shelf> e : shelves.entrySet()){
					int cell = e.getKey();
					if (!inCore(cell) && !e.getValue().blocked && heaps.get(cell) == null
							&& plants.get(cell) == null && traps.get(cell) == null) stockDisplay(cell,e.getValue(),inScene);
				}
			} finally {
				Random.popGenerator();
			}
		}
		cleanWalls();
		if (inScene){
			Dungeon.observe();
			GameScene.updateMap();
		}
		return true;
	}

	// ===== saving =====

	private static int widenCell(int old){
		return old<0 || old>=CORE*CORE_H ? old : (old/CORE)*W+PAD+old%CORE;
	}

	//Migrate the original floor before Level builds its indices and blob buffers.
	private static void widen(Bundle b){
		int[] old = b.getIntArray("map"), map = new int[W*H];
		Arrays.fill(map,Terrain.WALL);
		for (int i=0; i<old.length; i++) map[widenCell(i)] = old[i];
		b.put("map",map);
		b.put("width",W);
		b.put("height",H);
		for (String key : new String[]{"visited","mapped"}){
			boolean[] was = b.getBooleanArray(key), now = new boolean[W*H];
			for (int i=0; i<was.length; i++) now[widenCell(i)] = was[i];
			b.put(key,now);
		}
		for (String key : new String[]{"heaps","traps","plants","mobs","targeted_cells","transitions",
				"customTiles","customTerrain","customWalls","blobs"}){
			if (!b.contains(key)) continue;
			for (Bundle entry : b.getBundleArray(key)){
				for (String field : new String[]{"pos","prev_pos","target","center"}){
					if (entry.contains(field)) entry.put(field,widenCell(entry.getInt(field)));
				}
				if (key.equals("transitions")){
					entry.put("left",entry.getInt("left")+PAD);
					entry.put("right",entry.getInt("right")+PAD);
				}
				if (entry.contains("tileX")) entry.put("tileX",entry.getInt("tileX")+PAD);
				if (key.equals("blobs") && entry.contains("cur")){
					int[] cur = entry.getIntArray("cur"), expanded = new int[W*H];
					int start = entry.getInt("start");
					for (int i=0; i<cur.length; i++) expanded[widenCell(i+start)] = cur[i];
					entry.put("cur",expanded);
					entry.put("length",expanded.length);
					entry.put("start",0);
				}
			}
		}
		if (Dungeon.hero()!=null && InterlevelScene.mode==InterlevelScene.Mode.CONTINUE){
			for (Hero h : Party.heroes) h.pos = widenCell(h.pos);
		}
	}

	//Display copies are regenerated from enabled packs. Save only actual loot in the wings.
	@Override
	public void storeInBundle(Bundle bundle){
		int beds = 0;
		for (int i=0; i<9; i++){
			int c = bedCell(i);
			if (packBeds.containsKey(c) && plants.get(c) == packBeds.get(c)) beds |= 1<<i;
		}
		bundle.put("library_beds",beds);
		ArrayList<Heap> omitted = new ArrayList<>();
		for (Map.Entry<Integer,Item> e : displays.entrySet()){
			Heap heap = heaps.get(e.getKey());
			if (heap != null && heap.size() == 1 && heap.peek() == e.getValue()){
				omitted.add(heap);
				heaps.remove(heap.pos);
			}
		}
		try {
			super.storeInBundle(bundle);
		} finally {
			for (Heap heap : omitted) heaps.put(heap.pos,heap);
		}
	}

	private static void extend(Bundle b){
		int[] map = b.getIntArray("map");
		int[] extended = Arrays.copyOf(map,W*H);
		Arrays.fill(extended,map.length,extended.length,Terrain.WALL);
		b.put("map",extended);
		b.put("height",H);
		for (String key : new String[]{"visited","mapped"}) b.put(key,Arrays.copyOf(b.getBooleanArray(key),W*H));
		for (Bundle blob : b.getBundleArray("blobs")) if (blob.contains("cur")) blob.put("length",W*H);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		boolean old = bundle.getInt("height") == CORE_H;
		if (old && bundle.getInt("width") == CORE) widen(bundle);
		else if (old && bundle.getInt("width") == W) extend(bundle);
		super.restoreFromBundle(bundle);
		//the layout is deterministic, so just rebuild the shelf list
		int[] scratch = new int[W*H];
		originalMap = paint(scratch);
		//save from an old library version of another size - disable shelves and repairs
		if (width != W || height != H){
			originalMap = null;
			shelves = new LinkedHashMap<>();
			labels = new ArrayList<>();
			trapSpots = new LinkedHashMap<>();
			gardenSpots = new LinkedHashMap<>();
			wellSpots = new LinkedHashMap<>();
		} else {
			for (int i=0; i<9; i++){
				if ((bundle.getInt("library_beds") & (1<<i)) != 0) packBeds.put(bedCell(i),plants.get(bedCell(i)));
			}
			if (old){
				for (LevelTransition t : new ArrayList<>(transitions)) if (t.type == LevelTransition.Type.BRANCH_EXIT) transitions.remove(t);
				for (int x : new int[]{3,9,12,15,22,27,30,33}){
					int cell = GATE_ROW+x;
					if (map[cell] == Terrain.PEDESTAL || map[cell] == Terrain.STATUE_SP) set(cell,originalMap[cell],this);
				}
			}
			syncGates(false);
		}
	}
}

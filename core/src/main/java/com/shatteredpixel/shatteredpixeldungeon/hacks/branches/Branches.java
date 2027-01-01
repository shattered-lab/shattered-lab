/*
 * Shattered Lab
 * Registry of content pack branches (Branch) and the hooks the game calls for them.
 *
 * Vanilla hooks (all marked //SHD, each one line):
 *   Dungeon.newLevel               - newLevel(depth, branch): the level of a branch floor
 *   Dungeon.interfloorTeleportAllowed - noTeleport()
 *   MobSpawner.getMobRotation      - mobRotation(depth): a branch's own monsters
 *   InterlevelScene.create         - loadingDepth(depth): loading art of the branch's look-alike region
 *   Mob.die                        - onEnemyDeath(mob, cause)
 *   RegularLevel.createItems       - independentLore(), loreDoc(regionDoc): branch lore pages
 *   RegularLevel.initRooms         - mainRooms(rooms): a branch's way-in room on a main floor (pack on)
 *   ConnectionRoom.createRoom      - connectionRoom(): a branch's own corridors
 *   InterlevelScene.fall           - localFall(): a fall that lands on the same floor (LocalFall levels)
 *   Hero.actOpenChest/actUnlock/onOperateComplete, KeyDisplay.updateKeys - keys(): iron, golden and crystal keys
 *                                    work and show on branch floors
 * Every hook returns at once for the main dungeon (Dungeon.branch 0 and 1) and draws no random numbers,
 * so with every branch pack off the game is exactly vanilla. Branch floors count for nothing in the
 * records: Statistics.deepestFloor, the explore score and the floor badges only look at branch 0.
 *
 * Entry: the Library (hacks/LibraryLevel) turns a statue into a gate for each branch whose pack is on. The
 * gate is a LevelTransition (BRANCH_EXIT to the branch's entry depth), entered the 4.0.2 way (DESCEND). A
 * branch level leads back with toLibrary(), which lands on its gate.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.branches;

import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShaftParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadEndLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class Branches {

	public static Document loreDoc(Document d){
		Branch b = current();
		return b == null ? d : b.loreDoc(d);
	}

	public static boolean independentLore(){
		Branch b = current();
		return b != null && b.independentLore();
	}


	//branch numbers below this belong to the game (0 main dungeon, 1 quest areas)
	public static final int FIRST_ID = 2;

	private static LinkedHashMap<Integer, Branch> byId;

	//branches left out because their id is reserved or taken (the test stand reports them)
	public static final ArrayList<String> problems = new ArrayList<>();

	//every branch of every pack, on or off: a save made inside a branch must load and rebuild its levels
	//whatever the switches say. Built once, in pack order.
	private static synchronized LinkedHashMap<Integer, Branch> registry(){
		if (byId == null){
			LinkedHashMap<Integer, Branch> map = new LinkedHashMap<>();
			for (ContentPack p : Packs.all()){
				for (Branch b : p.branches()){
					if (b.id() < FIRST_ID || map.containsKey(b.id())){
						problems.add("branch id " + b.id() + " of pack " + p.id() + " is reserved or taken");
						continue;
					}
					b.pack = p;
					map.put(b.id(), b);
				}
			}
			byId = map;
		}
		return byId;
	}

	public static ArrayList<Branch> all(){
		return new ArrayList<>(registry().values());
	}

	public static Branch byId(int id){
		return id < FIRST_ID ? null : registry().get(id);
	}

	//the branch the hero is in, null in the main dungeon
	public static Branch current(){
		return byId(Dungeon.branch);
	}

	//the game's keys (iron, golden, crystal) work on this floor: the main dungeon, or a branch floor. Branch
	//floors place locked rooms and chests with their keys like main floors do, but the game turns keys off
	//off branch 0 (its quest areas, branch 1, keep that). A key still belongs to its depth, as in Warped.
	public static boolean keys(){
		return Dungeon.branch == 0 || current() != null;
	}

	// ===== vanilla hooks =====

	//Dungeon.newLevel, for branch 2 and up: the branch's level, or a dead end as vanilla does
	public static Level newLevel(int depth, int branch){
		Branch b = byId(branch);
		Level level = b == null ? null : b.newLevel(depth);
		return level != null ? level : new DeadEndLevel();
	}

	//Dungeon.interfloorTeleportAllowed
	public static boolean noTeleport(){
		Branch b = current();
		return b != null && b.noTeleport();
	}

	//MobSpawner.getMobRotation: null keeps the standard rotation of the depth
	public static ArrayList<Class<? extends Mob>> mobRotation(int depth){
		Branch b = current();
		return b == null ? null : b.mobRotation(depth);
	}

	//Mob.die, enemies only
	public static void onEnemyDeath(Mob mob, Object cause){
		Branch b = current();
		if (b != null) b.onEnemyDeath(mob, cause);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedHooks.onEnemyDeath(mob, cause);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alchemy.EnemyAlchemy.dropFor(mob);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots.MachineDiagnostics.dropFor(mob);
	}

	//ConnectionRoom.createRoom: null keeps the game's random corridor for the depth (always in the main
	//dungeon, where nothing is looked up and nothing random is drawn)
	public static com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom connectionRoom(){
		Branch b = current();
		return b == null ? null : b.connectionRoom(Dungeon.depth);
	}

	//a branch floor whose chasms drop the hero back onto the same floor (at its fallCell) instead of the
	//floor below, as a branch's last floor with chasms must: there is no floor below it
	public interface LocalFall {
	}

	//InterlevelScene.fall: true keeps the depth
	public static boolean localFall(){
		if (Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.ForestHardBossLevel)
			return Dungeon.level.locked || Dungeon.branch >= FIRST_ID;
		return Dungeon.branch >= FIRST_ID && Dungeon.level instanceof LocalFall;
	}

	//RegularLevel.initRooms, after the floor's own rooms: way-in rooms of branches whose pack is on (main
	//dungeon only). Draws no random numbers and adds nothing while those packs are off.
	public static void mainRooms(ArrayList<Room> rooms){
		if (Dungeon.branch != 0) return;
		if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.active()) return;
		for (Branch b : registry().values()){
			if (!gateOpen(b)) continue;
			Room r = b.mainRoom(Dungeon.depth);
			if (r != null) rooms.add(r);
		}
	}

	//InterlevelScene.create: the depth whose loading art and story rules apply. A branch floor shows the art
	//of its look-alike region and never the region's story page (the look depth is never 1 past a region).
	public static int loadingDepth(int depth){
		int branch = loadingBranch();
		Branch b = branch >= FIRST_ID ? byId(branch) : branch == -1 ? ownerPast26(depth) : null;
		return b == null ? depth : b.lookRegion(depth) * 5 - 2;
	}

	//where the loading screen is going: -1 if unknown (continuing a saved game)
	private static int loadingBranch(){
		switch (InterlevelScene.mode){
			case DESCEND: case ASCEND:
				if (Dungeon.hero() == null) return 0; //a new run
				return InterlevelScene.curTransition != null ? InterlevelScene.curTransition.destBranch : Dungeon.branch;
			case RETURN:
				return InterlevelScene.returnBranch;
			case CONTINUE:
				return -1;
			default:
				return Dungeon.branch;
		}
	}

	//a save slot only knows its depth: past the main dungeon's 26 floors that names the branch
	private static Branch ownerPast26(int depth){
		if (depth <= 26) return null;
		for (Branch b : registry().values()){
			if (depth >= b.entryDepth() && depth <= b.lastDepth()) return b;
		}
		return null;
	}

	// ===== the Lab's own travel =====

	//floor lift and library card: as interfloorTeleportAllowed, but a branch may let them in and out
	//where it bars the game's own teleports
	public static boolean labTravelAllowed(){
		//Too Cruel's Crumbled Stairs bars the game's teleports, not the Lab's travel
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.labTravel = true;
		try {
			if (Dungeon.interfloorTeleportAllowed()) return true;
		} finally {
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.labTravel = false;
		}
		Branch b = current();
		return b != null && b.labTravel() && !Dungeon.level.locked
				&& (Dungeon.hero() == null || Dungeon.hero().belongings.getItem(Amulet.class) == null);
	}

	// ===== Library gates =====

	//branches with a gate in the Library, in pack order, on or off: a branch keeps its gate's place
	public static ArrayList<Branch> libraryGates(){
		ArrayList<Branch> out = new ArrayList<>();
		for (Branch b : registry().values()) if (b.libraryGate()) out.add(b);
		return out;
	}

	//the gate is there while the branch's pack is on (Branch.open)
	public static boolean gateOpen(Branch b){
		return b.open();
	}

	//through a gate (a LevelTransition to the branch), as Level.activateTransition does for stairs
	public static void enter(Branch b, LevelTransition gate){
		if (Dungeon.hero() == null || !Dungeon.hero().isAlive()) return;
		Level.beforeTransition();
		InterlevelScene.curTransition = gate;
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene(InterlevelScene.class);
	}

	//back to the Library, onto the branch's gate (or by the spawn if the gate is gone)
	public static void toLibrary(Branch b){
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = 0;
		InterlevelScene.returnBranch = 0;
		int cell = b == null ? -1 : LibraryLevel.gateCell(b);
		InterlevelScene.returnPos = cell >= 0 && gateOpen(b) ? cell : LibraryLevel.SPAWN + LibraryLevel.W;
		Game.switchScene(InterlevelScene.class);
	}

	// ===== look of gates =====

	//a sign like the Library's section signs, centred on (x, y) in cells
	public static void sign(Group g, float x, float y, String text, int color){
		sign(g, x, y, text, color, 112);
	}

	public static void sign(Group g, float x, float y, String text, int color, int maxWidth){
		RenderedTextBlock t = new RenderedTextBlock(6 * PixelScene.defaultZoom);
		int line = text.indexOf('\n');
		if (line < 0){
			t.text(text);
		} else {
			t.tokens(text.split("(?<=\n)|(?=\n)"));
			t.align(RenderedTextBlock.CENTER_ALIGN);
		}
		t.zoom(1f / PixelScene.defaultZoom);
		if (t.width() > maxWidth) t.zoom(maxWidth / t.width() / PixelScene.defaultZoom);
		t.hardlight(color);
		float tw = t.width(), th = t.height();
		float left = x * 16f - tw / 2f;
		float top = y * 16f + (16f - th) / 2f;

		ColorBlock frame = new ColorBlock(tw + 6, th + 4, 0xFF8A6A3A);
		frame.x = left - 3; frame.y = top - 2;
		g.add(frame);
		ColorBlock plate = new ColorBlock(tw + 4, th + 2, 0xFF221A12);
		plate.x = left - 2; plate.y = top - 1;
		g.add(plate);

		t.setPos(left, top);
		g.add(t);
	}

	//a pillar of light over a gate cell, with its sign above
	public static void gate(Group g, int cell, int width, String text, int color){
		Emitter e = new Emitter();
		PointF p = DungeonTilemap.tileToWorld(cell);
		e.pos(p.x + 3, p.y + 6, 10, 8);
		e.pour(ShaftParticle.FACTORY, 0.3f);
		g.add(e);
		sign(g, cell % width + 0.5f, cell / width - 1, text, color, Dungeon.level instanceof LibraryLevel ? 40 : 112);
	}
}

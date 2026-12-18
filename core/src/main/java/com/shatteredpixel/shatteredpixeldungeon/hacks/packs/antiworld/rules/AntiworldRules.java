/*
 * Shattered Lab. Adapted from Antiworld Pixel Dungeon by artstrnv-code (GPL-3.0-or-later).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.SealedBubble;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AntiworldRules extends ContentPack {

	public static final String ID = "antiworld_rules";
	public static final String HARD = "antiworld_hard";
	public static final String CHESTS = "antiworld_chests";
	public static final String SHOPS = "antiworld_shops";
	public static final String FLOODED = "antiworld_flooded";

	public static class Hard extends com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule {
		@Override public String id(){ return HARD; }
	}
	public static class ChestMadness extends ModRule {
		@Override public String id(){ return CHESTS; }
	}
	public static class CrookedShops extends ModRule {
		@Override public String id(){ return SHOPS; }
	}
	public static class Flooded extends ModRule {
		@Override public String id(){ return FLOODED; }
	}

	@Override public String id(){ return ID; }
	@Override public Image icon(){ return new ItemSprite(new SealedBubble()); }
	@Override public ArrayList<LibraryCatalog.Section> sections(){ return new ArrayList<>(); }
	@Override public ArrayList<ModRule> rules(){
		return new ArrayList<>(java.util.Arrays.asList(new Hard(), new TemporalAnomaly(),
				new CrookedShops(), new ChestMadness(), new Flooded()));
	}

	static boolean transitionAt(Level level, int cell){
		for (com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition t : level.transitions){
			if (t.inside(level.cellToPoint(cell))) return true;
		}
		return false;
	}

	public static float enemyFactor(Char ch){
		return ModRules.on(HARD) && ch instanceof Mob && !(ch instanceof NPC)
				&& ch.alignment == Char.Alignment.ENEMY && !Char.hasProp(ch, Char.Property.BOSS)
				&& !Char.hasProp(ch, Char.Property.OBJECT) ? 1.1f : 1f;
	}

	public static void hardHealth(Mob mob){
		float factor = enemyFactor(mob);
		if (factor != 1f && mob.HT > 0) {
			float health = mob.HP / (float) mob.HT;
			mob.HT = Math.round(mob.HT * factor);
			mob.HP = Math.round(mob.HT * health);
		}
	}

	public static int generationCount(int n){ return ModRules.on(HARD) ? Math.round(n * 1.2f) : n; }
	public static int score(int amount){ return ModRules.on(HARD) ? Math.round(amount * 1.3f) : amount; }

	public static List<Integer> extraFloors(long seed, boolean strength){
		java.util.Random rng = new java.util.Random(seed ^ (strength ? 0x4f674d3L : 0x73e4561L));
		ArrayList<Integer> floors = new ArrayList<>();
		for (int depth = 2; depth < 25; depth++) if (depth % 5 != 0) floors.add(depth);
		Collections.shuffle(floors, rng);
		return floors.subList(0, 2 + rng.nextInt(2));
	}

	public static void hardSupplies(Level level){
		if (!ModRules.on(HARD) || Dungeon.branch != 0) return;
		if (extraFloors(Dungeon.seed, true).contains(Dungeon.depth)) level.addItemToSpawn(new PotionOfStrength());
		if (extraFloors(Dungeon.seed, false).contains(Dungeon.depth)) level.addItemToSpawn(new ScrollOfUpgrade());
	}

	public static void hardShop(ArrayList<Item> stock){
		if (ModRules.on(HARD) && Random.Int(100) < 35) stock.add(new TrinketCatalyst());
	}

	public static int salePrice(Item item, int original){
		return ModRules.on(HARD) && item instanceof TrinketCatalyst ? 300 : original;
	}

	public static void challengeBurst(){
		if (!ModRules.on(HARD)) return;
		ArrayList<Integer> unused = new ArrayList<>();
		for (int mask : Challenges.MASKS) if ((Dungeon.challenges & mask) == 0) unused.add(mask);
		Collections.shuffle(unused, new java.util.Random(Dungeon.seed ^ 0x594f47L));
		for (int i = 0; i < Math.min(3, unused.size()); i++){
			int mask = unused.get(i);
			Dungeon.challenges |= mask;
			for (int j = 0; j < Challenges.MASKS.length; j++){
				if (Challenges.MASKS[j] == mask) GLog.w(Messages.get("challenges." + Challenges.NAME_IDS[j]));
			}
		}
	}

	public static boolean crookedShop(){
		return ModRules.on(SHOPS) && !Dungeon.bossLevel() && Dungeon.branch == 0;
	}

	public static boolean fraudRoll(){ return ModRules.on(SHOPS) && Random.Int(2) == 0; }

	public static boolean fraud(Heap stock){
		if (!ModRules.on(SHOPS) || Dungeon.level == null || stock == null) return false;
		Shopkeeper merchant = null;
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof Shopkeeper && mob.isAlive() && (merchant == null
					|| Dungeon.level.distance(stock.pos, mob.pos) < Dungeon.level.distance(stock.pos, merchant.pos))) {
				merchant = (Shopkeeper) mob;
			}
		}
		if (merchant == null || !fraudRoll()) return false;
		GLog.w(Messages.get(CrookedShops.class, "fraud"));
		merchant.flee();
		return true;
	}

	public static void afterGeneration(Level level){
		if (level instanceof LibraryLevel) return;
		if (ModRules.on(SHOPS) && !Dungeon.bossLevel() && !(level instanceof RegularLevel && Dungeon.branch == 0)) ShopAnnex.addIfPossible(level);
		if (ModRules.on(FLOODED)) Flood.generate(level);
		if (ModRules.on(CHESTS)) packChests(level);
	}

	public static boolean[] reachable(Level level){
		boolean[] seen = new boolean[level.length()];
		int entry = level.entrance();
		if (entry < 0 || entry >= seen.length) return seen;
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		seen[entry] = true;
		queue.add(entry);
		while (!queue.isEmpty()){
			int cell = queue.removeFirst(), width = level.width();
			for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++){
				int x = cell % width + dx, y = cell / width + dy;
				if (x < 0 || y < 0 || x >= width || y >= level.height()) continue;
				int next = x + y * width;
				if (seen[next] || level.pit[next] || (!level.passable[next] && level.map[next] != Terrain.DOOR)
						|| (level.solid[next] && level.map[next] != Terrain.DOOR)) continue;
				seen[next] = true;
				queue.add(next);
			}
		}
		return seen;
	}

	public static Heap.Type chestType(int roll, boolean hasPredecessor){
		if (!hasPredecessor || roll < 40) return Heap.Type.CHEST;
		return roll < 75 ? Heap.Type.LOCKED_CHEST : Heap.Type.CRYSTAL_CHEST;
	}

	private static void packChests(Level level){
		ArrayList<Heap> candidates = new ArrayList<>();
		boolean[] reachable = reachable(level);
		for (Heap heap : new ArrayList<>(level.heaps.valueList())){
			if (heap.items.isEmpty() || heap.type != Heap.Type.HEAP) continue;
			heap.type = Heap.Type.CHEST;
			if (Dungeon.branch != 0 || !(level instanceof RegularLevel) || Dungeon.bossLevel()
					|| !reachable[heap.pos] || heap.haunted || transitionAt(level, heap.pos)) continue;
			boolean protectedItem = false;
			for (Item item : heap.items) {
				if (item.unique || item instanceof Key) { protectedItem = true; break; }
			}
			if (!protectedItem) candidates.add(heap);
		}
		if (candidates.size() < 2) return;
        layOutChestKeys(candidates, Dungeon.seedCurDepth(), Dungeon.depth);
    }

    /** Vanilla keys open any lock of the same kind at that depth. Keeping each key
     * in an earlier plain chest prevents choosing the wrong locked chest from
     * cutting off the generated key supply. Native puzzle chests are not touched. */
    public static void layOutChestKeys(ArrayList<Heap> candidates, long seed, int depth){
        if (candidates.isEmpty()) return;
        candidates.sort(java.util.Comparator.comparingInt(heap -> heap.pos));
        Random.pushGenerator(seed ^ 0x531fa62bL);
        try {
            Random.shuffle(candidates);
            Heap previousPlain = candidates.get(0);
            previousPlain.type = Heap.Type.CHEST;
            for (int i = 1; i < candidates.size(); i++){
                Heap chest = candidates.get(i);
                chest.type = chestType(Random.Int(100), true);
                if (chest.type == Heap.Type.LOCKED_CHEST) {
                    previousPlain.items.addFirst(new GoldenKey(depth));
                } else if (chest.type == Heap.Type.CRYSTAL_CHEST) {
                    previousPlain.items.addFirst(new CrystalKey(depth));
                } else {
                    previousPlain = chest;
                }
            }
        } finally { Random.popGenerator(); }
	}
}

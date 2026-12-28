/*
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.TreeSet;

public final class Colony extends Buff {

	public static final class Floor implements Bundlable {
		String key;
		int depth, enemies;
		int[] ids = new int[0], kinds = new int[0];
		final TreeSet<Integer> lost = new TreeSet<>();
		final ArrayList<Fungus.GnollForm> parked = new ArrayList<>();

		@Override
		public void storeInBundle(Bundle bundle) {
			bundle.put("key", key);
			bundle.put("depth", depth);
			bundle.put("enemies", enemies);
			bundle.put("ids", ids);
			bundle.put("kinds", kinds);
			bundle.put("lost", lost.stream().mapToInt(Integer::intValue).toArray());
			bundle.put("parked", parked);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			key = bundle.getString("key");
			depth = bundle.getInt("depth");
			enemies = bundle.getInt("enemies");
			ids = bundle.getIntArray("ids");
			kinds = bundle.getIntArray("kinds");
			lost.clear();
			for (int id : bundle.getIntArray("lost")) lost.add(id);
			parked.clear();
			if (bundle.contains("parked")) for (Bundlable value : bundle.getCollection("parked")) parked.add((Fungus.GnollForm) value);
		}
	}

	private final LinkedHashMap<String, Floor> floors = new LinkedHashMap<>();
	private final java.util.HashMap<Integer, String> origins = new java.util.HashMap<>();
	private float clock;
	private int permanentGrowth;
	private transient Level active;
	{ revivePersists = true; }

	public static boolean huntress(Hero hero) {
		return hero != null && hero.heroClass == HeroClass.TAINTED_HUNTRESS;
	}

	public static boolean mother(Hero hero) {
		return huntress(hero) && hero.subClass == HeroSubClass.MYCELIUM_MOTHER;
	}

	public static boolean queen(Hero hero) {
		return huntress(hero) && hero.subClass == HeroSubClass.BLIGHTED_QUEEN;
	}

	public static Colony state(Hero hero) {
		return huntress(hero) ? hero.buff(Colony.class) : null;
	}

	private static String key() {
		return Dungeon.branch + ":" + Dungeon.depth;
	}

	public static int weight(int distance) {
		return Math.max(10, 200 - 19 * Math.min(10, Math.abs(distance)));
	}

	public static int cap(int passable) {
		return passable * 3 / 5;
	}

	public int units() {
		int result = 0;
		for (Floor floor : floors.values()) {
			int w = weight(floor.depth - Dungeon.depth);
			for (int id : floor.ids) if (!floor.lost.contains(id)) result += w;
		}
		return result;
	}

	public static int units(Hero hero) {
		Colony state = state(hero);
		return state == null ? 0 : state.units();
	}

	public static int damage(Hero hero) {
		Colony state = state(hero);
		if (state == null) return 0;
		return hero.hasTalent(Talent.MUSHROOM_BOOST) ? state.permanentGrowth / 5 : state.units() / 1000;
	}

	//the huntress the fungi of the floor belong to: the one whose turn it is, or any
	public static Hero owner() {
		Hero hero = Party.one(Colony::huntress);
		return hero != null ? hero : Dungeon.hero();
	}

	public static int sporeDamage() {
		return 1 + units(owner()) / 700;
	}

	public static int interval() {
		return Math.max(1, 10 - units(owner()) / 5000);
	}

	public static boolean gasImmune(Char recipient, Class<?> effect) {
		if (!(recipient instanceof Hero) || !queen((Hero) recipient)) return false;
		return ToxicGas.class.isAssignableFrom(effect)
				|| com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas.class.isAssignableFrom(effect)
				|| com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas.class.isAssignableFrom(effect)
				|| Poison.class.isAssignableFrom(effect) || Paralysis.class.isAssignableFrom(effect)
				|| Corrosion.class.isAssignableFrom(effect);
	}

	public static void arrive(Level level) {
		Party.forEach(hero -> arrive(level, hero));
	}

	private static void arrive(Level level, Hero hero) {
		if (!huntress(hero)) return;
		Colony state = Buff.affect(hero, Colony.class);
		state.active = level;
		Floor old = state.floors.get(key());
		if (old != null) {
			for (Mob mob : new ArrayList<>(level.mobs)) {
				if (mob instanceof Fungus && old.lost.contains(mob.id())) level.mobs.remove(mob);
			}
			old.parked.removeIf(fungus -> old.lost.contains(fungus.id()));
			old.lost.clear();
			for (Fungus.GnollForm fungus : new ArrayList<>(old.parked)) {
				int cell = fungus.pos;
				if (!growthCell(level, cell) || level.findMob(cell) != null) cell = availableCell(level, hero.pos);
				if (cell >= 0) {
					fungus.pos = cell;
					level.mobs.add(fungus);
					old.parked.remove(fungus);
				}
			}
		}
		HostileNPC.convert(level);
		if (old == null && hero.hasTalent(Talent.THEY_GROW_INSIDE)) {
			ArrayList<Mob> candidates = new ArrayList<>();
			for (Mob mob : level.mobs) if (infectable(mob) && !Char.hasProp(mob, Char.Property.BOSS)) candidates.add(mob);
			for (int i = 0; i < 3 && !candidates.isEmpty(); i++) {
				Mob mob = Random.element(candidates);
				candidates.remove(mob);
				infect(mob);
			}
		}
		state.snapshot(null);
		hero.updateHT(false);
		refresh();
	}

	public void snapshot(Mob excluded) {
		if (active != Dungeon.level || active == null) return;
		Floor floor = floors.computeIfAbsent(key(), k -> new Floor());
		floor.key = key();
		floor.depth = Dungeon.depth;
		floor.enemies = 0;
		ArrayList<Fungus> fungi = new ArrayList<>();
		for (Mob mob : active.mobs) {
			if (mob == excluded || !mob.isAlive()) continue;
			if (mob instanceof Fungus) fungi.add((Fungus) mob);
			else if (mob.alignment == Char.Alignment.ENEMY) floor.enemies += mob instanceof HostileNPC && ((HostileNPC) mob).immortal() ? 8 : 1;
		}
		fungi.addAll(floor.parked);
		fungi.sort(java.util.Comparator.comparingInt(Actor::id));
		floor.ids = new int[fungi.size()];
		floor.kinds = new int[fungi.size()];
		for (int i = 0; i < fungi.size(); i++) {
			floor.ids[i] = fungi.get(i).id();
			floor.kinds[i] = fungi.get(i).kind();
		}
	}

	public void turn(float time) {
		if (active != Dungeon.level || active == null) return;
		clock += time;
		while (clock >= 1) {
			clock--;
			lazyTick();
		}
	}

	private void lazyTick() {
		float sum = 0;
		float swarm = 1f - .25f * ((Hero) target).pointsInTalent(Talent.SWARM_BOOST);
		ArrayList<Floor> candidates = new ArrayList<>();
		ArrayList<Float> weights = new ArrayList<>();
		for (Floor floor : floors.values()) {
			if (floor.key.equals(key()) || floor.enemies <= 0) continue;
			int rats = 0, targets = 0;
			for (int i = 0; i < floor.ids.length; i++) {
				if (floor.lost.contains(floor.ids[i])) continue;
				if (floor.kinds[i] == 1) rats++;
				if (floor.kinds[i] != 3) targets++;
			}
			if (targets == 0) continue;
			float w = swarm * floor.enemies / (1f + .2f * rats);
			candidates.add(floor);
			weights.add(w);
			sum += w;
		}
		if (sum <= 0 || Random.Float() >= Math.min(.03f, .00024f * sum) * swarm) return;
		float roll = Random.Float() * sum;
		for (int i = 0; i < candidates.size(); i++) {
			roll -= weights.get(i);
			if (roll > 0) continue;
			Floor floor = candidates.get(i);
			ArrayList<Integer> viable = new ArrayList<>();
			for (int j = 0; j < floor.ids.length; j++)
				if (floor.kinds[j] != 3 && !floor.lost.contains(floor.ids[j])) viable.add(floor.ids[j]);
			if (!viable.isEmpty()) {
				floor.lost.add(Random.element(viable));
				((Hero) target).updateHT(false);
			}
			return;
		}
	}

	public static boolean infectable(Char ch) {
		return ch != null && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY && !(ch instanceof Fungus);
	}

	public static void infect(Char victim) {
		if (infectable(victim) && victim.buff(Spores.class) == null) Buff.affect(victim, Spores.class);
	}

	public static void mobDied(Hero hero, Mob mob) {
		Colony state = state(hero);
		if (state == null || Dungeon.level == null) return;
		if (mob instanceof Fungus) {
			if (!Dungeon.level.pit[mob.pos]) {
				SporeBag.cloud(mob.pos, 3);
				GameScene.add(Blob.seed(mob.pos, 6, ToxicGas.class));
			}
		} else if (mob.alignment == Char.Alignment.ENEMY && mob.buff(Spores.class) != null
				&& !Char.hasProp(mob, Char.Property.BOSS) && hero.isAlive()) {
			int hive = hero.pointsInTalent(Talent.HIVE_POWER);
			if (hive > 0) {
				float roll = Random.Float();
				if (roll < .05f * (hive - 1)) spawnNear(mob.pos, 2, mob);
				else if (roll < .05f * (2 * hive - 1)) spawnNear(mob.pos, 1, mob);
			}
			int kind = mob instanceof HostileNPC ? 3 : 0;
			int n = kind != 3 && hero.lvl >= 12 && Random.Float() < .10f ? 2 : 1;
			if (!(hero.hasTalent(Talent.THEY_SPRAY) && Random.Float() < .10f && Fungus.spawnBee(mob.pos))) {
				for (int i = 0; i < n; i++) spawnNear(mob.pos, kind, mob);
			}
		}
		state.snapshot(mob);
		hero.updateHT(false);
	}

	public static boolean growthCell(Level level, int cell) {
		if (level == null || !level.insideMap(cell) || !level.passable[cell] || level.pit[cell] || MetalFloor.covered(level, cell)) return false;
		int t = level.map[cell];
		return t != Terrain.ENTRANCE && t != Terrain.EXIT && t != Terrain.UNLOCKED_EXIT
				&& t != Terrain.OPEN_DOOR && t != Terrain.DOOR && Party.heroAt(cell) == null;
	}

	public static int count(Level level) {
		int n = 0;
		for (Mob mob : level.mobs) if (mob instanceof Fungus && mob.isAlive()) n++;
		return n;
	}

	public static boolean room(Level level) {
		int cells = 0;
		for (boolean passable : level.passable) if (passable) cells++;
		Colony state = state(owner());
		Floor floor = state == null ? null : state.floors.get(key());
		return count(level) + (floor == null ? 0 : floor.parked.size()) < cap(cells);
	}

	public static boolean spawnNear(int cell, int kind, Mob dying) {
		Level level = Dungeon.level;
		if (level.pit[cell] || MetalFloor.covered(level, cell)) return false;
		// Mob.die dispatches before removing its actor, so grow on a free adjacent cell first.
		if (dying == null && spawn(cell, kind, false)) return true;
		for (int p = 0; p < level.length(); p++)
			if (level.distance(cell, p) == 1 && spawn(p, kind, false)) return true;
		return false;
	}

	public static boolean spawn(int cell, int kind, boolean fragile) {
		Hero hero = owner();
		Colony state = state(hero);
		Level level = Dungeon.level;
		if (state == null || !growthCell(level, cell) || Actor.findChar(cell) != null || level.findMob(cell) != null
				|| (!fragile && !room(level))) return false;
		int rank = hero.pointsInTalent(Talent.THEY_GROW);
		if (!fragile && kind == 0 && rank > 0 && Random.Float() < (rank == 1 ? .25f : rank == 2 ? .4f : .6f)) kind = 3;
		Fungus fungus = kind == 1 ? new Fungus.RatForm() : kind == 2 ? new Fungus.GnollForm()
				: kind == 3 ? new Fungus.Large() : new Fungus();
		fungus.pos = cell;
		fungus.fragile = fragile;
		fungus.scale();
		fungus.HP = fungus.HT;
		GameScene.add(fungus);
		if ((kind == 0 || kind == 3) && hero.hasTalent(Talent.MUSHROOM_BOOST)) state.permanentGrowth++;
		state.snapshot(null);
		hero.updateHT(false);
		refresh();
		return true;
	}

	public static boolean follow(Mob mob) {
		Colony state = state(owner());
		if (state == null || !(mob instanceof Fungus.GnollForm) || !mob.isAlive()) return false;
		state.origins.put(mob.id(), key());
		return true;
	}

	private static int availableCell(Level level, int origin) {
		int best = -1, distance = Integer.MAX_VALUE;
		for (int cell = 0; cell < level.length(); cell++) {
			if (!growthCell(level, cell) || level.avoid[cell] || level.findMob(cell) != null) continue;
			int d = level.distance(origin, cell);
			if (d < distance) {
				distance = d;
				best = cell;
			}
		}
		return best;
	}

	public static boolean parkFollower(Mob mob, Level level, int pos, ArrayList<Integer> candidates) {
		Colony state = state(owner());
		if (state == null || !(mob instanceof Fungus.GnollForm)) return false;
		String origin = state.origins.remove(mob.id());
		if (origin == null) return false;
		if (room(level) && candidates.isEmpty()) {
			int extra = availableCell(level, pos);
			if (extra >= 0) candidates.add(extra);
		}
		if (room(level) && !candidates.isEmpty()) return false;
		Floor floor = state.floors.get(origin);
		if (floor != null) {
			floor.parked.add((Fungus.GnollForm) mob);
			floor.ids = java.util.Arrays.copyOf(floor.ids, floor.ids.length + 1);
			floor.kinds = java.util.Arrays.copyOf(floor.kinds, floor.kinds.length + 1);
			floor.ids[floor.ids.length - 1] = mob.id();
			floor.kinds[floor.kinds.length - 1] = 2;
		}
		return true;
	}

	public static void followersArrived(Level level) {
		Colony state = state(owner());
		if (state != null && state.active == level) {
			state.snapshot(null);
			owner().updateHT(false);
		}
	}

	public static void refresh() {
		if (Dungeon.level != null)
			for (Mob mob : Dungeon.level.mobs) if (mob instanceof Fungus) ((Fungus) mob).scale();
	}

	public static Char preferred(Mob mob) {
		if (!Party.anyHero(Colony::huntress) || Dungeon.level == null || mob.alignment != Char.Alignment.ENEMY
				|| mob.fieldOfView == null || mob.state == mob.PASSIVE || mob.state == mob.SLEEPING
				|| mob.buff(Amok.class) != null) return null;
		Char best = null;
		int distance = Integer.MAX_VALUE;
		Charm charm = mob.buff(Charm.class);
		for (Mob candidate : Dungeon.level.mobs) {
			if (!(candidate instanceof Fungus) || !candidate.isAlive() || candidate.invisible > 0
					|| !mob.fieldOfView[candidate.pos] || (charm != null && charm.object == candidate.id())) continue;
			int current = Dungeon.level.distance(mob.pos, candidate.pos);
			if (current < distance || (current == distance && best != null && candidate.id() < best.id())) {
				best = candidate;
				distance = current;
			}
		}
		return best;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		snapshot(null);
		bundle.put("floors", floors.values());
		bundle.put("clock", clock);
		bundle.put("growth", permanentGrowth);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		floors.clear();
		if (bundle.contains("floors")) for (Bundlable value : bundle.getCollection("floors")) {
			Floor floor = (Floor) value;
			floors.put(floor.key, floor);
		}
		clock = bundle.getFloat("clock");
		permanentGrowth = bundle.getInt("growth");
	}
}

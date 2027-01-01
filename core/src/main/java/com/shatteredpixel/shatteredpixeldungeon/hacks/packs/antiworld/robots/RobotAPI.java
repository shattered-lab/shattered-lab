/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RobotAPI: what a program can see and do. It gets copies of what its robot sees and numbers of cells, never a creature
 * or the floor itself, and every action is checked here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class RobotAPI implements RobotLanguage.Host {

	private interface Property {
		Object get();
	}

	private interface Method {
		Object call(List<Object> a);
	}

	//the objects in the order of the help
	public static final String[] OBJECTS = {"robot", "hero", "sensors", "modules", "combat", "support", "memory", "system"};

	private final RobotMob r;
	private final Hero owner;
	private final Level level;
	private final Map<String, Property> properties = new HashMap<>();
	private final Map<String, Method> methods = new HashMap<>();
	private int queries;
	private boolean[] paths;

	public RobotAPI(RobotMob robot){
		r = robot;
		owner = robot.summoner();
		level = Dungeon.level;
		register();
	}

	// ===== the language's side =====

	@Override
	public boolean has(String object){
		for (String s : OBJECTS) if (s.equals(object)) return true;
		return false;
	}

	@Override
	public boolean hasProperty(String object, String name){
		return properties.containsKey(object + "." + name);
	}

	@Override
	public boolean hasMethod(String object, String name){
		return methods.containsKey(object + "." + name);
	}

	@Override
	public Object property(String object, String name){
		return properties.get(object + "." + name).get();
	}

	@Override
	public Object call(String object, String name, List<Object> arguments){
		return methods.get(object + "." + name).call(arguments);
	}

	@Override
	public void print(String text){
		r.appendLog(text);
	}

	// ===== arguments =====

	//looks around cost more than steps
	private void query(){
		if (++queries > RobotRules.QUERIES) throw new RobotLanguage.Fault("sensor limit");
	}

	private static Long n(int x){
		return (long) x;
	}

	private static int integer(Object o){
		if (!(o instanceof Number)) throw new RobotLanguage.Fault("expected int");
		double v = ((Number) o).doubleValue();
		if (!(v >= Integer.MIN_VALUE && v <= Integer.MAX_VALUE) || v != Math.rint(v)) throw new RobotLanguage.Fault("expected int");
		return (int) v;
	}

	private static void args(List<?> a, int size){
		if (a.size() != size) throw new RobotLanguage.Fault("expected " + size + " arguments");
	}

	private static RobotRules.Part kind(Object o){
		String name = String.valueOf(o).toUpperCase(Locale.ENGLISH);
		for (RobotRules.Part p : RobotRules.Part.values()) if (p.name().equals(name)) return p;
		return null;
	}

	private int cell(List<Object> a, int offset){
		int x = integer(a.get(offset)), y = integer(a.get(offset + 1));
		return x < 0 || x >= level.width() || y < 0 || y >= level.height() ? -1 : x + y * level.width();
	}

	// ===== what it sees =====

	private boolean seen(int cell){
		return level != null && cell >= 0 && cell < level.length() && r.fieldOfView != null && cell < r.fieldOfView.length && r.fieldOfView[cell];
	}

	private boolean seen(Char c){
		return c != null && c.isAlive() && seen(c.pos) && (c.invisible <= 0 || c == r);
	}

	private static boolean hostile(Char c){
		return c != null && c.alignment == Char.Alignment.ENEMY && !Party.isHero(c);
	}

	private int distance(int cell){
		return level.distance(r.pos, cell);
	}

	//a copy of a creature, a cell or a module at this moment
	private static final class Snapshot implements RobotLanguage.Record {

		final Map<String, Object> fields = new HashMap<>();
		final int id;
		final boolean module;

		Snapshot(int id, boolean module){
			this.id = id;
			this.module = module;
		}

		Snapshot p(String name, Object value){
			fields.put(name, value);
			return this;
		}

		@Override
		public Object field(String name){
			if (!fields.containsKey(name)) throw new RobotLanguage.Fault("unknown property: " + name);
			return fields.get(name);
		}

		//two looks at one creature are equal, two cells are if their places are
		@Override
		public boolean equals(Object o){
			if (!(o instanceof Snapshot)) return false;
			Snapshot s = (Snapshot) o;
			return s.module == module && s.id == id && (id > 0 || s.fields.get("X").equals(fields.get("X")) && s.fields.get("Y").equals(fields.get("Y")));
		}

		@Override
		public int hashCode(){
			return id;
		}

		@Override
		public String toString(){
			return module ? "module#" + id : id > 0 ? "entity#" + id : "cell(" + fields.get("X") + "," + fields.get("Y") + ")";
		}
	}

	private Snapshot entity(Char c){
		if (!seen(c)) return null;
		return point(c.id(), c.pos)
				.p("ID", n(c.id()))
				.p("Name", c.name())
				.p("HP", n(c.HP))
				.p("MaxHP", n(c.HT))
				.p("Distance", n(distance(c.pos)))
				.p("Speed", (double) c.speed())
				.p("Boss", Char.hasProp(c, Char.Property.BOSS))
				.p("Hostile", hostile(c))
				.p("Mechanical", c instanceof RobotMob || MachineDiagnostics.generation(c) > 0)
				.p("Attackable", hostile(c));
	}

	private Snapshot point(int id, int cell){
		return new Snapshot(id, false).p("X", n(cell % level.width())).p("Y", n(cell / level.width()));
	}

	private Char target(Object o){
		if (!(o instanceof Snapshot) || ((Snapshot) o).module || ((Snapshot) o).id < 1) return null;
		Actor a = Actor.findById(((Snapshot) o).id);
		return a instanceof Char && seen((Char) a) ? (Char) a : null;
	}

	private static Snapshot module(RobotMob.Module m){
		return m == null ? null : new Snapshot(m.id, true)
				.p("ID", n(m.id))
				.p("Type", m.kind.name())
				.p("Ready", m.cooldown == 0)
				.p("Cooldown", n(m.cooldown))
				.p("Range", n(m.kind.range))
				.p("MinDamage", n(m.kind.min))
				.p("MaxDamage", n(m.kind.max));
	}

	private RobotMob.Module moduleOf(Object o){
		if (!(o instanceof Snapshot) || !((Snapshot) o).module) return null;
		for (RobotMob.Module m : r.modules) if (m.id == ((Snapshot) o).id) return m;
		return null;
	}

	private RobotMob.Module first(RobotRules.Part kind, boolean ready){
		for (RobotMob.Module m : r.modules) if (m.kind == kind && (!ready || m.cooldown == 0)) return m;
		return null;
	}

	private List<Object> modules(RobotRules.Part kind, boolean weapons){
		List<Object> out = new ArrayList<>();
		for (RobotMob.Module m : r.modules) if ((kind == null || m.kind == kind) && (!weapons || m.kind.weapon())) out.add(module(m));
		return out;
	}

	private static final int ENEMIES = 0, ALLIES = 1, ROBOTS = 2;

	//the nearest first
	private List<Object> entities(int filter){
		query();
		List<Char> found = new ArrayList<>();
		for (Char c : Actor.chars()){
			if (c == r || !seen(c)) continue;
			if (filter == ENEMIES ? hostile(c) : filter == ALLIES ? c.alignment == Char.Alignment.ALLY : c instanceof RobotMob) found.add(c);
		}
		Collections.sort(found, (a, b) -> distance(a.pos) != distance(b.pos) ? distance(a.pos) - distance(b.pos) : a.id() - b.id());
		List<Object> out = new ArrayList<>();
		for (Char c : found) out.add(entity(c));
		return out;
	}

	private Object nearest(int filter){
		List<Object> list = entities(filter);
		return list.isEmpty() ? null : list.get(0);
	}

	//its owner's place is always known to it, his state only in sight
	private int heroPos(){
		return owner != null && owner.isAlive() ? owner.pos : -1;
	}

	// ===== moving =====

	private static boolean walkable(Level level, RobotMob robot, int cell){
		return level.insideMap(cell) && RobotNavigation.canEnter(level.map[cell], level.solid[cell], level.passable[cell], level.avoid[cell], level.pit[cell], robot.flying);
	}

	static boolean validStep(RobotMob robot, int cell, boolean jump){
		Level level = Dungeon.level;
		if (!walkable(level, robot, cell) || Actor.findChar(cell) != null) return false;
		int distance = level.distance(robot.pos, cell);
		if (!jump) return distance == 1;
		//a door can be walked through, not jumped through
		if (level.solid[cell] || robot.walk != RobotRules.Part.JUMP || distance < 1 || distance > 3) return false;
		return new Ballistica(robot.pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos == cell;
	}

	private boolean[] paths(){
		query();
		if (paths == null){
			paths = new boolean[level.length()];
			for (int cell = 0; cell < paths.length; cell++) paths[cell] = seen(cell) && walkable(level, r, cell);
			for (Char c : Actor.chars()) if (c.pos >= 0 && c.pos < paths.length) paths[c.pos] = false;
			paths[r.pos] = true;
		}
		return paths.clone();
	}

	private List<Object> path(int cell){
		if (!seen(cell)) return Collections.emptyList();
		boolean[] pass = paths();
		if (!pass[cell] && Actor.findChar(cell) == null) return Collections.emptyList();
		pass[cell] = true;
		PathFinder.Path route = PathFinder.find(r.pos, cell, pass);
		List<Object> out = new ArrayList<>();
		if (route != null) for (int step : route) out.add(point(-1, step));
		return out;
	}

	private boolean move(int cell){
		if (cell < 0 || cell >= level.length() || r.acted || cell == r.pos) return false;
		int step;
		if (!seen(cell)){
			//out of sight only the owner can be found
			if (cell != heroPos()) return false;
			step = r.navigation.approach(r.pos, cell, level.width(), paths(), level.map);
		} else {
			boolean[] pass = paths();
			if (!pass[cell] && Actor.findChar(cell) == null) return false;
			pass[cell] = true; //towards a creature, never onto it
			step = PathFinder.getStep(r.pos, cell, pass);
		}
		return step >= 0 && seen(step) && walk(step, false);
	}

	private boolean walk(int cell, boolean jump){
		return seen(cell) && r.step(cell, jump);
	}

	private int escape(Char c){
		if (c == null) return -1;
		int best = -1, far = distance(c.pos);
		for (int d : PathFinder.NEIGHBOURS8){
			int cell = r.pos + d;
			if (!seen(cell) || !validStep(r, cell, false) || level.distance(cell, c.pos) <= far) continue;
			far = level.distance(cell, c.pos);
			best = cell;
		}
		return best;
	}

	// ===== weapons and tools =====

	private boolean line(int cell, boolean through){
		return seen(cell) && new Ballistica(r.pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | (through ? 0 : Ballistica.STOP_CHARS)).collisionPos == cell;
	}

	private boolean canUse(RobotMob.Module m, int cell, Char c){
		return m != null && m.kind.weapon() && m.cooldown == 0 && !r.acted && cell != r.pos && seen(cell) && distance(cell) <= m.kind.range
				&& (m.kind == RobotRules.Part.MORTAR || hostile(c)) && line(cell, m.kind == RobotRules.Part.LASER || m.kind == RobotRules.Part.MORTAR);
	}

	private boolean fire(RobotMob.Module m, int cell, Char c){
		if (!canUse(m, cell, c) || !r.consume(1f)) return false;
		m.cooldown = m.kind.cooldown;
		show(m.kind, cell);

		List<Char> victims = new ArrayList<>();
		if (m.kind == RobotRules.Part.MORTAR){
			for (Char v : Actor.chars()) if (hostile(v) && seen(v) && level.distance(cell, v.pos) <= 1) victims.add(v);
		} else if (m.kind == RobotRules.Part.LASER){
			Ballistica ray = new Ballistica(r.pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
			for (int step : ray.subPath(1, ray.dist)){
				Char v = Actor.findChar(step);
				if (hostile(v) && seen(v)) victims.add(v);
			}
		} else victims.add(c);

		for (Char v : victims){
			if (!v.isAlive() || v.isInvulnerable(r.getClass())) continue;
			boolean blunt = m.kind == RobotRules.Part.MANIPULATOR || m.kind == RobotRules.Part.MACHINEGUN;
			for (int i = m.kind == RobotRules.Part.MACHINEGUN ? 3 : 1; i > 0 && v.isAlive(); i--){
				if (!Char.hit(r, v, m.kind != RobotRules.Part.MANIPULATOR)) continue;
				int damage = Random.IntRange(m.kind.min, m.kind.max);
				if (blunt) damage = Math.max(0, damage - v.drRoll());
				v.damage(damage, r);
			}
			if (v.isAlive() && m.kind == RobotRules.Part.FLAMETHROWER) Buff.affect(v, Burning.class).reignite(v);
			if (v.isAlive() && m.kind == RobotRules.Part.FREEZER) Buff.prolong(v, Frost.class, 2f);
		}
		return true;
	}

	private void show(RobotRules.Part kind, int cell){
		if (r.sprite == null || !r.sprite.visible) return;
		r.sprite.turnTo(r.pos, cell);
		r.sprite.flash();
		if (r.sprite.parent == null) return;
		if (kind == RobotRules.Part.ELECTRODE) r.sprite.parent.add(new Lightning(r.pos, cell, null));
		else if (kind == RobotRules.Part.LASER) r.sprite.parent.add(new Beam.DeathRay(DungeonTilemap.tileCenterToWorld(r.pos), DungeonTilemap.tileCenterToWorld(cell)));
	}

	private boolean use(RobotRules.Part kind, Object target){
		Char c = target(target);
		return c != null && fire(first(kind, true), c.pos, c);
	}

	private boolean repair(Char c){
		RobotMob.Module m = first(RobotRules.Part.REPAIR, true);
		if (m == null || !(c instanceof RobotMob) || c.alignment != Char.Alignment.ALLY || distance(c.pos) > 1 || c.HP >= c.HT || !r.consume(1f)) return false;
		c.HP = Math.min(c.HT, c.HP + 10);
		m.cooldown = m.kind.cooldown;
		return true;
	}

	private boolean shield(){
		RobotMob.Module m = first(RobotRules.Part.SHIELD, true);
		if (m == null || !r.consume(1f)) return false;
		Buff.affect(r, Barrier.class).setShield(15);
		m.cooldown = m.kind.cooldown;
		return true;
	}

	private boolean remember(String key, Object value){
		if (key.length() > 64 || r.memory.size() >= 128 && !r.memory.containsKey(key)) return false;
		if (!(value instanceof String || value instanceof Number || value instanceof Boolean)) return false;
		if (value instanceof String && ((String) value).length() > RobotLanguage.MAX_TEXT) return false;
		r.memory.put(key, value);
		return true;
	}

	// ===== the names =====

	private void p(String name, Property property){
		properties.put(name, property);
	}

	private void m(String name, int arguments, Method method){
		methods.put(name, a -> {
			args(a, arguments);
			return method.call(a);
		});
	}

	private void register(){
		p("robot.ID", () -> n(r.id()));
		p("robot.HP", () -> n(r.HP));
		p("robot.MaxHP", () -> n(r.HT));
		p("robot.DR", () -> n(r.armor()));
		p("robot.Speed", () -> (double) r.speed());
		p("robot.PositionX", () -> n(r.pos % level.width()));
		p("robot.PositionY", () -> n(r.pos / level.width()));
		p("robot.MovementType", () -> r.walk.name());
		p("robot.ModuleCount", () -> n(r.modules.size()));
		p("robot.InWater", () -> level.water[r.pos]);
		p("robot.InDanger", () -> nearest(ENEMIES) != null);
		p("robot.Acted", () -> r.acted);
		m("robot.move", 2, a -> move(cell(a, 0)));
		m("robot.step", 2, a -> walk(cell(a, 0), false));
		m("robot.jump", 2, a -> walk(cell(a, 0), true));
		m("robot.follow", 1, a -> {
			Char c = target(a.get(0));
			return c != null && move(c.pos);
		});
		m("robot.retreat", 1, a -> walk(escape(target(a.get(0))), false));
		m("robot.wait", 0, a -> r.consume(1f));

		p("hero.PositionX", () -> n(heroPos() < 0 ? -1 : heroPos() % level.width()));
		p("hero.PositionY", () -> n(heroPos() < 0 ? -1 : heroPos() / level.width()));
		p("hero.HP", () -> n(seen(owner) ? owner.HP : -1));
		p("hero.MaxHP", () -> n(seen(owner) ? owner.HT : -1));
		p("hero.Distance", () -> n(heroPos() < 0 ? -1 : distance(heroPos())));
		p("hero.Visible", () -> seen(owner));
		p("hero.Alive", () -> heroPos() >= 0);
		//only this device's player has a target here
		p("hero.Target", () -> owner != null && owner == Party.local() ? entity(QuickSlotButton.lastTarget) : null);

		p("sensors.Enemies", () -> entities(ENEMIES));
		p("sensors.Allies", () -> entities(ALLIES));
		p("sensors.Robots", () -> entities(ROBOTS));
		p("sensors.NearestEnemy", () -> nearest(ENEMIES));
		p("sensors.NearestAlly", () -> nearest(ALLIES));
		p("sensors.EnemyCount", () -> n(entities(ENEMIES).size()));
		p("sensors.Range", () -> n(r.viewDistance));
		p("sensors.EscapeStep", () -> {
			int cell = escape(target(nearest(ENEMIES)));
			return cell < 0 ? null : point(-1, cell);
		});
		m("sensors.cell", 2, a -> {
			int cell = cell(a, 0);
			return !seen(cell) ? null : point(-1, cell).p("Passable", level.passable[cell]).p("Water", level.water[cell])
					.p("Solid", level.solid[cell]).p("Occupied", seen(Actor.findChar(cell)));
		});
		m("sensors.distance", 1, a -> {
			Char c = target(a.get(0));
			return n(c == null ? -1 : distance(c.pos));
		});
		m("sensors.visible", 1, a -> target(a.get(0)) != null);
		m("sensors.reachable", 2, a -> !path(cell(a, 0)).isEmpty());
		m("sensors.line", 1, a -> {
			Char c = target(a.get(0));
			return c != null && line(c.pos, false);
		});
		m("sensors.path", 2, a -> path(cell(a, 0)));

		p("modules.List", () -> modules(null, false));
		p("modules.Weapons", () -> modules(null, true));
		p("modules.Count", () -> n(r.modules.size()));
		m("modules.has", 1, a -> first(kind(a.get(0)), false) != null);
		m("modules.find", 1, a -> module(first(kind(a.get(0)), false)));
		m("modules.findAll", 1, a -> kind(a.get(0)) == null ? Collections.emptyList() : modules(kind(a.get(0)), false));
		m("modules.ready", 1, a -> module(first(kind(a.get(0)), true)));
		m("modules.get", 1, a -> {
			int id = integer(a.get(0));
			for (RobotMob.Module module : r.modules) if (module.id == id) return module(module);
			return null;
		});

		m("combat.use", 2, a -> {
			Char c = target(a.get(1));
			return c != null && fire(moduleOf(a.get(0)), c.pos, c);
		});
		m("combat.useAt", 3, a -> {
			int cell = cell(a, 1);
			return seen(cell) && fire(moduleOf(a.get(0)), cell, Actor.findChar(cell));
		});
		m("combat.canUse", 2, a -> {
			Char c = target(a.get(1));
			return c != null && canUse(moduleOf(a.get(0)), c.pos, c);
		});
		m("combat.canUseAt", 3, a -> {
			int cell = cell(a, 1);
			return seen(cell) && canUse(moduleOf(a.get(0)), cell, Actor.findChar(cell));
		});
		m("combat.strike", 1, a -> use(RobotRules.Part.MANIPULATOR, a.get(0)));
		m("combat.lightning", 1, a -> use(RobotRules.Part.ELECTRODE, a.get(0)));
		m("combat.laser", 1, a -> use(RobotRules.Part.LASER, a.get(0)));
		m("combat.burst", 1, a -> use(RobotRules.Part.MACHINEGUN, a.get(0)));
		m("combat.flame", 1, a -> use(RobotRules.Part.FLAMETHROWER, a.get(0)));
		m("combat.freeze", 1, a -> use(RobotRules.Part.FREEZER, a.get(0)));
		m("combat.mortar", 2, a -> {
			int cell = cell(a, 0);
			return seen(cell) && fire(first(RobotRules.Part.MORTAR, true), cell, Actor.findChar(cell));
		});

		methods.put("support.repair", a -> {
			if (a.isEmpty()) return repair(r);
			args(a, 1);
			return repair(target(a.get(0)));
		});
		m("support.shield", 0, a -> shield());

		m("memory.set", 2, a -> remember(String.valueOf(a.get(0)), a.get(1)));
		m("memory.get", 1, a -> r.memory.get(String.valueOf(a.get(0))));
		m("memory.has", 1, a -> r.memory.containsKey(String.valueOf(a.get(0))));
		m("memory.remove", 1, a -> r.memory.remove(String.valueOf(a.get(0))) != null);
		m("memory.clear", 0, a -> {
			r.memory.clear();
			return true;
		});

		p("system.Version", () -> "1.0");
		p("system.Turn", () -> r.turn);
		p("system.Depth", () -> n(Dungeon.depth));
		p("system.Branch", () -> n(Dungeon.branch));
		m("system.log", 1, a -> {
			r.appendLog(RobotLanguage.text(a.get(0)));
			return true;
		});
		m("system.stop", 0, a -> {
			r.running = false;
			return r.consume(1f);
		});
	}
}

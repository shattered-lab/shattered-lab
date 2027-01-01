/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RobotMob: an ally without a will of its own. Each turn its program runs once; one action takes the turn.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DM100Sprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RobotMob extends Mob {

	public RobotRules.Part walk = RobotRules.Part.WALK;
	public final List<Module> modules = new ArrayList<>();
	public String source = "", log = "";
	public boolean running;
	public long turn;

	final RobotNavigation navigation = new RobotNavigation();
	final Map<String, Object> memory = new LinkedHashMap<>();
	boolean acted;
	private int nextModule = 1;
	private float elapsed = 1f;

	//the program as it runs, made anew after a load
	private RobotLanguage.Program program;
	private Level floor;
	//who has just chosen to trade places
	private Hero swapFor;

	{
		spriteClass = DM100Sprite.class;
		HP = HT = RobotRules.HP;
		defenseSkill = 12;
		EXP = 0;
		maxLvl = 0;
		lootChance = 0;
		alignment = Alignment.ALLY;
		intelligentAlly = true;
		state = PASSIVE;
		properties.add(Property.INORGANIC);
	}

	public static final class Module {

		public final int id;
		public final RobotRules.Part kind;
		public int cooldown;

		Module(int id, RobotRules.Part kind){
			this.id = id;
			this.kind = kind;
		}
	}

	//Mob.holdAllies: robots take the stairs with the party from anywhere on the floor
	public static boolean follows(Mob mob){
		return mob instanceof RobotMob && mob.isAlive() && mob.alignment == Alignment.ALLY;
	}

	// ===== equipment =====

	public void install(RobotRules.Part kind){
		if (kind.module() && modules.size() < RobotRules.MAX_MODULES) modules.add(new Module(nextModule++, kind));
	}

	public void removeModule(int id){
		for (Module m : modules){
			if (m.id != id) continue;
			modules.remove(m);
			refreshParts();
			drop(m.kind);
			return;
		}
	}

	private void drop(RobotRules.Part kind){
		Heap heap = Dungeon.level.drop(new RobotPart(kind), pos);
		if (heap.sprite != null) heap.sprite.drop();
	}

	int count(RobotRules.Part kind){
		int n = 0;
		for (Module m : modules) if (m.kind == kind) n++;
		return n;
	}

	public void refreshParts(){
		int max = RobotRules.HP + 20 * count(RobotRules.Part.HULL);
		if (HP > 0) HP = Math.max(1, Math.min(max, HP + max - HT));
		HT = max;
		viewDistance = RobotRules.SENSOR_RANGE + 2 * count(RobotRules.Part.RADAR);
		flying = walk == RobotRules.Part.FLY;
	}

	int armor(){
		return RobotRules.DR + 3 * count(RobotRules.Part.ARMOR);
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.IntRange(0, armor());
	}

	@Override
	public int attackSkill(Char target){
		return 20;
	}

	@Override
	public float speed(){
		return super.speed() * (1f + .15f * count(RobotRules.Part.ACCELERATOR))
				* (walk == RobotRules.Part.SWIM && Dungeon.level != null && Dungeon.level.water[pos] ? 2f : 1f);
	}

	// ===== its turn =====

	@Override
	protected boolean act(){
		//not Mob.act: its hunting would be a mind the robot doesn't have
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) fieldOfView = new boolean[Dungeon.level.length()];
		Dungeon.level.updateFieldOfView(this, fieldOfView);
		if (floor != Dungeon.level){
			if (floor != null) arrived();
			floor = Dungeon.level;
		}
		turn++;
		for (Module m : modules) if (m.cooldown > 0) m.cooldown--;
		acted = false;
		elapsed = 1f;
		if (running && paralysed <= 0 && !source.trim().isEmpty()){
			try {
				Hero owner = summoner();
				if (owner != null && owner.isAlive()) navigation.remember(owner.pos);
				RobotAPI api = new RobotAPI(this);
				if (program == null) program = RobotLanguage.compile(source, api);
				program.run(api, RobotRules.STEPS);
			} catch (RobotLanguage.Fault e){
				appendLog("[ERROR] " + e.getMessage());
				running = false;
			}
		}
		spend(elapsed);
		return true;
	}

	//on another floor the old places mean nothing
	private void arrived(){
		state = PASSIVE;
		target = -1;
		path = null;
		clearEnemy();
		navigation.restore(null);
	}

	boolean consume(float time){
		if (acted || paralysed > 0 || !isAlive()) return false;
		acted = true;
		elapsed = Math.max(.05f, time);
		return true;
	}

	boolean step(int to, boolean jump){
		if (acted || rooted || !isAlive() || !RobotAPI.validStep(this, to, jump)) return false;
		int from = pos;
		float cost = 1f / speed();
		move(to, !jump);
		if (pos == from) return false;
		acted = true;
		elapsed = Math.max(.05f, cost);
		if (isAlive() && sprite != null) moveSprite(from, pos);
		return true;
	}

	//compiles and starts a program. With an error in it the old one goes on
	public boolean setProgram(String text){
		try {
			program = RobotLanguage.compile(text, new RobotAPI(this));
			source = text;
			running = true;
			appendLog("[OK]");
			return true;
		} catch (RobotLanguage.Fault e){
			appendLog("[ERROR] " + e.getMessage());
			return false;
		}
	}

	public void appendLog(String text){
		log += (log.isEmpty() ? "" : "\n") + text;
		if (log.length() > RobotRules.MAX_LOG) log = log.substring(log.length() - RobotRules.MAX_LOG);
	}

	// ===== the player =====

	@Override
	public String info(){
		return super.info() + "\n\n_" + Messages.get(this, Party.isCoop() ? "menu_coop" : DeviceCompat.isDesktop() ? "menu_mouse" : "menu_touch") + "_";
	}

	//a tap trades places like with any ally. With partners in the game it asks first, as there is no second tap then
	@Override
	public boolean interact(Char c){
		if (!(c instanceof Hero)) return super.interact(c);
		final Hero hero = (Hero) c;
		if (RobotTaps.wantsMenu(this)){
			WndRobotTerminal.open(this, hero);
			return true;
		}
		if (!Party.isCoop() || swapFor == hero){
			swapFor = null;
			return super.interact(c);
		}
		Game.runOnRenderThread(() -> GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()), description(),
				Messages.get(RobotMob.class, "menu"), Messages.get(RobotMob.class, "swap")){
			@Override
			protected void onSelect(int index){
				if (!WndRobotTerminal.valid(RobotMob.this, hero)) return;
				if (index == 0) WndRobotTerminal.open(RobotMob.this, hero);
				else if (hero.ready){
					swapFor = hero;
					if (hero.handle(pos)) hero.next();
				}
			}
		}));
		return true;
	}

	@Override
	public void die(Object cause){
		if (Dungeon.level != null && !Dungeon.level.pit[pos]){
			recover(RobotRules.Part.BODY);
			recover(walk);
			recover(RobotRules.Part.BATTERY);
			for (Module m : modules) recover(m.kind);
		}
		super.die(cause);
	}

	private void recover(RobotRules.Part kind){
		if (Random.Float() < RobotRules.RECOVERY) drop(kind);
	}

	// ===== saves =====

	private static final String WALK = "robot_walk", SOURCE = "robot_source", RUNNING = "robot_running", LOG = "robot_log", TURN = "robot_turn",
			NEXT = "robot_next_module", TRAIL = "robot_owner_trail", KINDS = "robot_modules", IDS = "robot_module_ids",
			COOLDOWNS = "robot_cooldowns", MEMORY = "robot_memory", MEMORY_KEYS = "robot_memory_keys";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(WALK, walk);
		bundle.put(SOURCE, source);
		bundle.put(RUNNING, running);
		bundle.put(LOG, log);
		bundle.put(TURN, turn);
		bundle.put(NEXT, nextModule);
		bundle.put(TRAIL, navigation.snapshot());
		String[] kinds = new String[modules.size()];
		int[] ids = new int[kinds.length], cooldowns = new int[kinds.length];
		for (int i = 0; i < kinds.length; i++){
			kinds[i] = modules.get(i).kind.name();
			ids[i] = modules.get(i).id;
			cooldowns[i] = modules.get(i).cooldown;
		}
		bundle.put(KINDS, kinds);
		bundle.put(IDS, ids);
		bundle.put(COOLDOWNS, cooldowns);
		//a value is saved as text with its type in front
		String[] keys = new String[memory.size()], values = new String[keys.length];
		int n = 0;
		for (Map.Entry<String, Object> e : memory.entrySet()){
			Object v = e.getValue();
			keys[n] = e.getKey();
			values[n++] = (v instanceof Boolean ? "b" : v instanceof Long ? "i" : v instanceof Number ? "f" : "s") + v;
		}
		bundle.put(MEMORY_KEYS, keys);
		bundle.put(MEMORY, values);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		walk = bundle.getEnum(WALK, RobotRules.Part.class);
		if (!walk.walking()) walk = RobotRules.Part.WALK;
		source = bundle.getString(SOURCE);
		running = bundle.getBoolean(RUNNING);
		log = bundle.getString(LOG);
		turn = bundle.getLong(TURN);
		nextModule = Math.max(1, bundle.getInt(NEXT));
		navigation.restore(bundle.getIntArray(TRAIL));
		program = null;
		modules.clear();
		String[] kinds = bundle.getStringArray(KINDS);
		int[] ids = bundle.getIntArray(IDS), cooldowns = bundle.getIntArray(COOLDOWNS);
		for (int i = 0; kinds != null && i < kinds.length; i++){
			Module m = new Module(ids[i], RobotRules.Part.valueOf(kinds[i]));
			m.cooldown = cooldowns[i];
			modules.add(m);
			nextModule = Math.max(nextModule, m.id + 1);
		}
		int hp = HP;
		refreshParts();
		HP = Math.min(hp, HT);
		memory.clear();
		String[] keys = bundle.getStringArray(MEMORY_KEYS), values = bundle.getStringArray(MEMORY);
		for (int i = 0; keys != null && values != null && i < keys.length; i++){
			String v = values[i].substring(1);
			switch (values[i].charAt(0)){
				case 'b': memory.put(keys[i], Boolean.parseBoolean(v)); break;
				case 'i': memory.put(keys[i], Long.parseLong(v)); break;
				case 'f': memory.put(keys[i], Double.parseDouble(v)); break;
				default:  memory.put(keys[i], v);
			}
		}
	}
}

/*
 * Shattered Lab, content pack "Experienced: arena".
 * ArenaLevel: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 *
 * A round arena with a walled shop in the middle. Monsters of every region come in waves, faster and
 * stronger the longer the hero stays; each one drops gold, an item and a consumable. The shop sells lucky
 * bags and quality bags that never run out. The pedestal in the shop leads back to the Library.
 *
 * Differences from the fork: the shop wares are regular shop heaps that come back a turn after they are
 * bought (the fork has a special heap type that clones its item); reward gold goes straight to the purse
 * without counting as collected gold, so it scores nothing; the pedestal is a way back to the Library.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.arena;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot.BiggerGambleBag;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot.DeterminationShield;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot.GambleBag;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot.QualityBag;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfAquaticRejuvenation;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Patch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class ArenaLevel extends Level {

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	public static final String TILES = "sprites/packs/experienced_arena/tiles_arena.png";
	public static final String WATER = "sprites/packs/experienced_arena/water_arena.png";
	public static final String MUSIC = "music/packs/experienced_arena/arena.ogg";

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(MUSIC, true);
	}

	@Override
	public String tilesTex() {
		return TILES;
	}

	@Override
	public String waterTex() {
		return WATER;
	}

	private static final int WIDTH = 32;
	private static final int HEIGHT = 32;

	private static final int ROOM_LEFT		= WIDTH / 2 - 3;
	private static final int ROOM_RIGHT		= WIDTH / 2 + 1;
	private static final int ROOM_TOP		= HEIGHT / 2 - 2;
	private static final int ROOM_BOTTOM	= HEIGHT / 2 + 2;

	//the shop's wares: cell and kind (index in WARES) of each
	private static final Class<?>[] WARES = {GambleBag.class, BiggerGambleBag.class, QualityBag.class};
	private int[] shopCells = new int[0];
	private int[] shopKinds = new int[0];

	//turns until the next monster, and spawns owed by overloaded monsters that died (their distance limits)
	private float spawnWait;
	private ArrayList<Integer> pending = new ArrayList<>();

	@Override
	protected boolean build() {

		setSize(WIDTH, HEIGHT);

		Rect space = new Rect();
		space.set(
				Random.IntRange(2, 6),
				Random.IntRange(2, 6),
				Random.IntRange(width - 6, width - 2),
				Random.IntRange(height - 6, height - 2)
		);
		Painter.fillEllipse(this, space, Terrain.EMPTY);

		//the fork's old exit mark over the arena
		map[space.left + space.width() / 2 + (space.top - 1) * width()] = Terrain.WALL_DECO;

		Painter.fill(this, ROOM_LEFT - 1, ROOM_TOP - 1,
				ROOM_RIGHT - ROOM_LEFT + 3, ROOM_BOTTOM - ROOM_TOP + 3, Terrain.WALL);
		Painter.fill(this, ROOM_LEFT, ROOM_TOP + 1,
				ROOM_RIGHT - ROOM_LEFT + 1, ROOM_BOTTOM - ROOM_TOP, Terrain.EMPTY);
		Painter.fill(this, ROOM_LEFT, ROOM_TOP,
				ROOM_RIGHT - ROOM_LEFT + 1, 1, Terrain.EMPTY_DECO);

		int arenaDoor = Random.Int(ROOM_LEFT, ROOM_RIGHT) + (ROOM_BOTTOM + 1) * width();
		map[arenaDoor] = Terrain.DOOR;

		//the way in and out: back to the Library
		int entrance = Random.Int(ROOM_LEFT + 1, ROOM_RIGHT - 1) +
				Random.Int(ROOM_TOP + 1, ROOM_BOTTOM - 1) * width();
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE,
				0, 0, LevelTransition.Type.BRANCH_EXIT));
		map[entrance] = Terrain.PEDESTAL;

		//6 of each bag, around the shop's walls from the door
		ArrayList<Integer> cells = new ArrayList<>();
		ArrayList<Integer> kinds = new ArrayList<>();
		Point p = new Point(cellToPoint(arenaDoor));
		p.y--;
		for (int i = 0; i < 18; i++){
			if (p.x == ROOM_LEFT && p.y != ROOM_TOP){
				p.y--;
			} else if (p.y == ROOM_TOP && p.x != ROOM_RIGHT){
				p.x++;
			} else if (p.x == ROOM_RIGHT && p.y != ROOM_BOTTOM){
				p.y++;
			} else {
				p.x--;
			}
			int cell = pointToCell(p);
			if (cells.contains(cell) || cell == entrance){
				do {
					cell = pointToCell(new Point(Random.IntRange(ROOM_LEFT, ROOM_RIGHT),
							Random.IntRange(ROOM_TOP, ROOM_BOTTOM)));
				} while (cells.contains(cell) || cell == entrance);
			}
			cells.add(cell);
			kinds.add(i / 6);
		}
		shopCells = new int[cells.size()];
		shopKinds = new int[kinds.size()];
		for (int i = 0; i < shopCells.length; i++){
			shopCells[i] = cells.get(i);
			shopKinds[i] = kinds.get(i);
		}

		boolean[] patch = Patch.generate(width, height, 0.30f, 6, true);
		for (int i = 0; i < length(); i++){
			if (map[i] == Terrain.EMPTY && patch[i]){
				map[i] = Terrain.WATER;
			}
		}

		for (int i = 0; i < length(); i++){
			if (map[i] == Terrain.EMPTY && Random.Int(6) == 0 && !isShopCell(i)){
				map[i] = Terrain.INACTIVE_TRAP;
				Trap t = new SummoningTrap().reveal();
				t.active = false;
				setTrap(t, i);
			}
		}

		for (int i = width() + 1; i < length() - width(); i++){
			if (map[i] == Terrain.EMPTY){
				int n = 0;
				if (map[i + 1] == Terrain.WALL) n++;
				if (map[i - 1] == Terrain.WALL) n++;
				if (map[i + width()] == Terrain.WALL) n++;
				if (map[i - width()] == Terrain.WALL) n++;
				if (Random.Int(8) <= n){
					map[i] = Terrain.EMPTY_DECO;
				}
			}
		}

		for (int i = 0; i < length() - width(); i++){
			if (map[i] == Terrain.WALL
					&& DungeonTileSheet.floorTile(map[i + width()])
					&& Random.Int(3) == 0){
				map[i] = Terrain.WALL_DECO;
			}
		}

		return true;
	}

	@Override
	protected void createMobs() {
	}

	//the fork drops a dead hero's remains here; the game's remains never match a pack branch, so none
	@Override
	protected void createItems() {
		restockShop();
		spawnWait = -1; //the first monster comes a respawn time after the hero first arrives
	}

	private boolean isShopCell(int cell){
		for (int c : shopCells) if (c == cell) return true;
		return false;
	}

	//wares that were bought come back
	private void restockShop(){
		for (int i = 0; i < shopCells.length; i++){
			int cell = shopCells[i];
			if (heaps.get(cell) != null || Actor.findChar(cell) != null) continue;
			int kind = shopKinds[i];
			Item ware = kind >= 0 && kind < WARES.length ? (Item) Reflection.newInstance(WARES[kind]) : null;
			if (ware == null) continue;
			Heap h = super.drop(ware, cell);
			h.type = Heap.Type.FOR_SALE;
			if (Dungeon.level == this && h.sprite != null) h.sprite.view(h);
		}
	}

	//as the fork's arena shop: things dropped onto the wares roll aside
	@Override
	public Heap drop(Item item, int cell) {
		Heap here = heaps.get(cell);
		if (item != null && here != null && here.type == Heap.Type.FOR_SALE && isShopCell(cell)){
			ArrayList<Integer> free = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8){
				int c = cell + n;
				if (!insideMap(c) || !(passable[c] || avoid[c]) || pit[c]) continue;
				Heap h = heaps.get(c);
				if (h == null || h.type == Heap.Type.HEAP) free.add(c);
			}
			if (!free.isEmpty()) return super.drop(item, Random.element(free));
		}
		return super.drop(item, cell);
	}

	// ===== waves =====

	//on the hero while in the arena: how many monsters came, which makes the next ones faster and stronger
	public static class ArenaCounter extends CounterBuff {
		{
			revivePersists = true;
		}

		@Override
		public boolean act() {
			if (!(Dungeon.level instanceof ArenaLevel)) detach();
			spend(TICK);
			return true;
		}
	}

	//on arena monsters: they drop the arena's rewards
	public static class ArenaBuff extends Buff {
	}

	//the arena's clock, once a turn: restock, owed spawns, the next wave monster
	public static class Waves extends Actor {
		{
			actPriority = BUFF_PRIO;
		}

		@Override
		protected boolean act() {
			if (Dungeon.level instanceof ArenaLevel) ((ArenaLevel) Dungeon.level).tick();
			spend(TICK);
			return true;
		}
	}

	@Override
	public Actor addRespawner() {
		if (Party.keeper() != null && Party.anyone().isAlive()) Buff.affect(Party.keeper(), ArenaCounter.class);
		if (spawnWait < 0) spawnWait = respawnCooldown();
		Waves w = new Waves();
		Actor.addDelayed(w, 1f);
		return w;
	}

	void tick(){
		if (Party.heroes.isEmpty() || Party.standing().isEmpty()) return;

		restockShop();

		while (!pending.isEmpty()){
			spawnMob(pending.remove(0));
		}

		spawnWait -= 1f;
		if (spawnWait <= 0){
			spawnWait += spawnWave();
		}
	}

	//the fork's ArenaRespawner.act: one monster, and the turns to the next one
	private float spawnWave(){
		Hero hero = Party.anyone();
		float count = 0;
		for (Mob mob : mobs.toArray(new Mob[0])){
			if (mob.alignment == Char.Alignment.ENEMY && !mob.properties().contains(Char.Property.MINIBOSS)){
				count += mob.spawningWeight();
			}
		}

		ArenaCounter counter = Party.keeper().buff(ArenaCounter.class);
		float timerBasis = 6.5f;

		if (count < 100){
			Mob mob = createMob();
			mob.state = mob.WANDERING;
			mob.pos = randomRespawnCell(mob);
			if (mob.pos != -1 && distance(hero.pos, mob.pos) >= 4){
				GameScene.add(mob);
				mob.beckon(hero.pos);
				Buff.affect(mob, ArenaBuff.class);
				if (counter != null){
					counter.countUp(1);
					int power = (int) counter.count();
					timerBasis = 6.5f + power / 40f;
					if (power >= 5){
						Buff.affect(mob, Stamina.class, power * 3);
						mob.aggro(hero);
					}
					if (power >= 10){
						Buff.affect(mob, ElixirOfAquaticRejuvenation.AquaHealing.class).set(power * 5);
					}
					if (power >= 13){
						Buff.affect(mob, ArenaOverload.class, ArenaOverload.DURATION);
					}
					if (power >= 20){
						Buff.affect(mob, DeterminationShield.class).set(power * 4);
					}
				}
			}
		}
		return respawnCooldown() / timerBasis;
	}

	//an enemy died here (ArenaBranch.onEnemyDeath, from Mob.die after its own loot)
	void onEnemyDeath(Mob mob){
		if (mob.buff(ArenaBuff.class) != null){
			Hero hero = Dungeon.hero();
			Gold gold = (Gold) new Gold().random();
			int amount = Math.round(gold.quantity() * 0.65f);
			if (amount > 0){
				Dungeon.gold += amount;
				if (hero.sprite != null){
					hero.sprite.showStatusWithIcon(CharSprite.NEUTRAL, Integer.toString(amount), FloatingText.GOLD);
				}
				Sample.INSTANCE.play(Assets.Sounds.GOLD, 1, 1, Random.Float(0.9f, 1.1f));
			}
			dropReward(Generator.random(), mob.pos);
			dropReward(RingOfWealth.genConsumableDrop(-5), mob.pos);
		}
		//the death of an overloaded monster brings two more (the fork spawns them at once)
		if (mob.buff(ArenaOverload.class) != null){
			pending.add(6);
			pending.add(12);
		}
	}

	private void dropReward(Item item, int cell){
		if (item == null || cell < 0) return;
		Heap h = drop(item, cell);
		if (h != null && h.sprite != null) h.sprite.drop();
	}

	// ===== the way back =====

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE){
			Branches.toLibrary(Branches.byId(ArenaBranch.ID));
			return true;
		}
		return super.activateTransition(hero, transition);
	}

	@Override
	public String tileName(int tile) {
		switch (tile){
			case Terrain.PEDESTAL:
				return Messages.get(ArenaLevel.class, "portal_name");
			case Terrain.GRASS:
				return Messages.get(CityLevel.class, "grass_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(CityLevel.class, "high_grass_name");
			case Terrain.WATER:
				return Messages.get(CityLevel.class, "water_name");
			default:
				return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile){
			case Terrain.PEDESTAL:
				return Messages.get(ArenaLevel.class, "portal_desc");
			case Terrain.ENTRANCE:
				return Messages.get(CityLevel.class, "entrance_desc");
			case Terrain.EXIT:
				return Messages.get(CityLevel.class, "exit_desc");
			case Terrain.HIGH_GRASS:
				return Messages.get(CityLevel.class, "high_grass_desc");
			case Terrain.WALL_DECO:
				return Messages.get(CityLevel.class, "wall_deco_desc");
			case Terrain.BOOKSHELF:
				return Messages.get(CityLevel.class, "bookshelf_desc");
			default:
				return super.tileDesc(tile);
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CityLevel.addCityVisuals(this, visuals);
		LevelTransition back = getTransition(LevelTransition.Type.REGULAR_ENTRANCE);
		if (back != null){
			Branches.gate(visuals, back.cell(), width(), Messages.get(ArenaLevel.class, "sign_back"), 0xFFCC66);
		}
		return visuals;
	}

	// ===== saving =====

	private static final String SHOP_CELLS = "shop_cells";
	private static final String SHOP_KINDS = "shop_kinds";
	private static final String SPAWN_WAIT = "spawn_wait";
	private static final String PENDING = "pending";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SHOP_CELLS, shopCells);
		bundle.put(SHOP_KINDS, shopKinds);
		bundle.put(SPAWN_WAIT, spawnWait);
		int[] p = new int[pending.size()];
		for (int i = 0; i < p.length; i++) p[i] = pending.get(i);
		bundle.put(PENDING, p);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		shopCells = bundle.getIntArray(SHOP_CELLS);
		shopKinds = bundle.getIntArray(SHOP_KINDS);
		if (shopCells == null || shopKinds == null || shopCells.length != shopKinds.length){
			shopCells = new int[0];
			shopKinds = new int[0];
		}
		spawnWait = bundle.getFloat(SPAWN_WAIT);
		pending = new ArrayList<>();
		int[] p = bundle.getIntArray(PENDING);
		if (p != null) for (int i : p) pending.add(i);
	}
}

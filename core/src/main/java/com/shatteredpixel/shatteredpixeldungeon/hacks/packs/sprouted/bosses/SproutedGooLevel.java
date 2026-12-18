/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later),
 * a fork of Shattered Pixel Dungeon 0.2.4c (levels/SewerBossLevel.java and RatKingPainter.java).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.PoisonGoo;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.WornKey;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.Builder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.LoopBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.RatKingRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss.SewerBossEntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SproutedGooLevel extends SewerLevel {

	public static final int ROOM = 1;
	public static final int LOOP_ROOMS = 4;
	private boolean finished;

	@Override
	protected ArrayList<Room> initRooms(){
		ArrayList<Room> result = new ArrayList<>();
		result.add(roomEntrance = new Arrival());
		for (int i = 0; i < LOOP_ROOMS; i++){
			EmptyRoom room = new EmptyRoom();
			room.setSizeCat(0, 0);
			result.add(room);
		}
		result.add(new TreasureRoom());
		return result;
	}

	@Override
	protected Builder builder(){
		return new LoopBuilder()
				.setLoopShape(2, Random.Float(0f, 0.65f), Random.Float(0f, 0.50f))
				.setPathLength(1f, new float[]{1})
				.setTunnelLength(new float[]{0, 1}, new float[]{1})
				.setExtraConnectionChance(0f);
	}

	@Override
	protected Painter painter(){
		return new RegularPainter(){
			@Override
			public boolean paint(Level level, ArrayList<Room> rooms){
				TenguDenLevel.tunnels(rooms);
				if (!super.paint(level, rooms)) return false;
				//Room order is shuffled; a later neighbor may repaint the arrival room's shared top wall.
				if (Dungeon.branch == 0) ((Arrival) roomEntrance).placeExit(level);
				return true;
			}

			@Override
			protected void decorate(Level level, ArrayList<Room> rooms){
			}
		}.setWater(0.50f, 5).setGrass(0.40f, 4);
	}

	@Override
	protected int standardRooms(boolean forceMax){ return LOOP_ROOMS; }

	@Override
	protected int specialRooms(boolean forceMax){ return 0; }

	@Override
	protected void createMobs(){
		ArrayList<Room> candidates = new ArrayList<>();
		for (Room room : rooms) if (room instanceof EmptyRoom) candidates.add(room);
		Random.shuffle(candidates);
		for (Room room : candidates){
			ArrayList<Integer> cells = new ArrayList<>();
			for (Point point : room.getPoints()){
				int cell = pointToCell(point);
				if (!passable[cell] || findMob(cell) != null) continue;
				boolean open = true;
				for (int offset : PathFinder.NEIGHBOURS4){
					int neighbor = cell + offset;
					if (!insideMap(neighbor) || !passable[neighbor] || findMob(neighbor) != null){
						open = false;
						break;
					}
				}
				if (open) cells.add(cell);
			}
			if (!cells.isEmpty()){
				SproutedGoo goo = new SproutedGoo();
				goo.pos = Random.element(cells);
				mobs.add(goo);
				return;
			}
		}
		//A standard empty room always offers a walkable tile. Keep a boss even if a rule changes its floor.
		for (Room room : candidates){
			for (Point point : room.getPoints()){
				int cell = pointToCell(point);
				if (passable[cell] && findMob(cell) == null){
					SproutedGoo goo = new SproutedGoo();
					goo.pos = cell;
					mobs.add(goo);
					return;
				}
			}
		}
	}

	@Override
	protected void createItems(){
		Random.pushGenerator(Random.Long());
		try {
			ArrayList<Item> remains = Bones.get();
			if (remains == null) return;
			for (Point point : roomEntrance.getPoints()){
				int cell = pointToCell(point);
				if (map[cell] != Terrain.EMPTY) continue;
				for (Item item : remains) drop(item, cell).setHauntedIfCursed().type = Heap.Type.REMAINS;
				return;
			}
		} finally {
			Random.popGenerator();
		}
	}

	@Override
	public int mobLimit(){ return 0; }

	@Override
	public Actor addRespawner(){ return null; }

	@Override
	public int randomRespawnCell(Char ch){ return -1; }

	@Override
	public String tileName(int tile){
		if (tile == Terrain.WATER) return Messages.get(SewerLevel.class, "water_name");
		return super.tileName(tile);
	}

	@Override
	public String tileDesc(int tile){
		if (tile == Terrain.EMPTY_DECO) return Messages.get(SewerLevel.class, "empty_deco_desc");
		return super.tileDesc(tile);
	}

	@Override
	public void playLevelMusic(){
		if (locked) Music.INSTANCE.play(Assets.Music.SEWERS_BOSS, true);
		else super.playLevelMusic();
	}

	@Override
	public void seal(){
		if (locked || finished) return;
		super.seal();
		Level.set(entrance(), Terrain.WATER, this);
		GameScene.updateMap(entrance());
		Game.runOnRenderThread(() -> { if (Dungeon.level == this) playLevelMusic(); });
	}

	@Override
	public void unseal(){
		if (!locked) return;
		super.unseal();
		Level.set(entrance(), Terrain.ENTRANCE, this);
		GameScene.updateMap(entrance());
		Game.runOnRenderThread(() -> { if (Dungeon.level == this) playLevelMusic(); });
	}

	public boolean finished(){ return finished; }

	public static boolean poisonGooCanSplit(){
		if (!(Dungeon.level instanceof SproutedGooLevel)) return true;
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof SproutedGoo && mob.alignment == Char.Alignment.ENEMY && mob.isAlive()) return true;
		}
		return false;
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition){
		if (Dungeon.branch == BossArenas.ID){
			if (locked) return false;
			Branches.toLibrary(Branches.byId(BossArenas.ID));
			return true;
		}
		if (transition.type == LevelTransition.Type.REGULAR_EXIT && !finished) return false;
		return super.activateTransition(hero, transition);
	}

	//The hook runs before Mob.die removes the dying actor. Keep the floor sealed until the last goo dies.
	public static void onGooDeath(Mob dying){
		if (!(Dungeon.level instanceof SproutedGooLevel)
				|| !(dying instanceof SproutedGoo || dying instanceof PoisonGoo)) return;
		SproutedGooLevel level = (SproutedGooLevel) Dungeon.level;
		if (level.finished) return;
		boolean last = true;
		for (Mob mob : level.mobs){
			if (mob != dying && mob.alignment == Char.Alignment.ENEMY && (mob instanceof SproutedGoo || mob instanceof PoisonGoo)){
				last = false;
				break;
			}
		}
		if (dying instanceof PoisonGoo){
			level.drop(new Gold(last ? Random.Int(900, 2000) : Random.Int(100, 200)), dying.pos).sprite.drop();
		}
		if (!last) return;
		level.finished = true;
		level.unseal();
		if (Dungeon.branch == 0){
			level.drop(new WornKey(Dungeon.depth), dying.pos).sprite.drop();
			Badges.validateBossSlain();
		}
		GameScene.bossSlain();
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put("sprouted_goo_finished", finished);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		finished = bundle.getBoolean("sprouted_goo_finished");
		//Repair earlier floors that saved a transition over a repainted wall, without relocking a used key.
		for (LevelTransition transition : transitions){
			if (transition.type != LevelTransition.Type.REGULAR_EXIT) continue;
			int cell = transition.cell();
			if (map[cell] != Terrain.LOCKED_EXIT && map[cell] != Terrain.UNLOCKED_EXIT && map[cell] != Terrain.EXIT){
				Level.set(cell, Terrain.LOCKED_EXIT, this);
			}
		}
	}

	public static class Arrival extends SewerBossEntranceRoom {

		@Override
		public boolean canConnect(Point point){
			return point.y != top && super.canConnect(point);
		}

		@Override
		public boolean canMerge(Level level, Room room, Point point, int terrain){ return false; }

		@Override
		public void paint(Level level){
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY);
			for (Room.Door door : connected.values()) door.set(Room.Door.Type.REGULAR);

			int center = (left + right) / 2;
			for (int x = left + 1; x < right; x++){
				if (x == center) continue;
				Painter.set(level, x, top, Terrain.WALL_DECO);
				Painter.set(level, x, top + 1, Terrain.WATER);
			}
			int arrival = level.pointToCell(random(2));
			Painter.set(level, arrival, Terrain.ENTRANCE);
			level.transitions.add(new LevelTransition(level, arrival, LevelTransition.Type.REGULAR_ENTRANCE));
		}

		private void placeExit(Level level){
			int exit = level.pointToCell(new Point((left + right) / 2, top));
			Painter.set(level, exit, Terrain.LOCKED_EXIT);
			level.transitions.add(new LevelTransition(level, exit, LevelTransition.Type.REGULAR_EXIT));
		}
	}

	public static class TreasureRoom extends RatKingRoom {

		@Override
		public void paint(Level level){
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY_SP);
			Room.Door door = entrance();
			door.set(Room.Door.Type.HIDDEN);
			ArrayList<Integer> chests = new ArrayList<>();
			for (int y = top + 1; y < bottom; y++){
				for (int x = left + 1; x < right; x++){
					boolean border = x == left + 1 || x == right - 1 || y == top + 1 || y == bottom - 1;
					if (border && Math.abs(x - door.x) + Math.abs(y - door.y) != 1){
						int cell = level.pointToCell(new Point(x, y));
						Heap chest = level.drop(prize(), cell);
						if (level.heaps.get(cell) == chest){
							chest.type = Heap.Type.CHEST;
							chests.add(cell);
						}
					}
				}
			}
			if (!chests.isEmpty()){
				int cell = Random.element(chests);
				Heap heap = level.heaps.get(cell);
				level.heaps.remove(cell);
				Mimic mimic = new Mimic();
				mimic.items = new ArrayList<>(heap.items);
				mimic.setLevel(Dungeon.scalingDepth());
				mimic.pos = cell;
				level.mobs.add(mimic);
			}
			DenRatKing king = new DenRatKing();
			king.pos = level.pointToCell(random(2));
			level.mobs.add(king);
		}

		private static Item prize(){
			switch (Random.Int(10)){
				case 0:
					Item weapon = Generator.random(Generator.Category.WEAPON);
					return weapon instanceof MissileWeapon ? weapon.quantity(1) : weapon.degrade(Random.Int(3));
				case 1:
					return Generator.random(Generator.Category.ARMOR).degrade(Random.Int(3));
				default:
					return new Gold(Random.IntRange(1, 5));
			}
		}
	}
}

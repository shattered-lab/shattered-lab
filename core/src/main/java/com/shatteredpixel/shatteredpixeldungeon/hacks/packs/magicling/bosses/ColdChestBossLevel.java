// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.CoopLevels;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.util.ArrayList;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;
import static com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.ColdChestBossLevel.State.*;

public class ColdChestBossLevel extends Level {
	public State pro;

	public State pro() { return pro; }

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(locked ? Assets.Music.PRISON_BOSS : Assets.Music.PRISON_1, true);
	}

	public void playBossMusic() { Music.INSTANCE.play(Assets.Music.PRISON_BOSS, true); }

	private static final String PRO = "pro";

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		pro = bundle.getEnum(PRO, State.class);
	}

	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PRO, pro);
	}

	public enum State { GO_START, START, MAZE_START, VSBOSS_START, VSLINK_START, VSYOU_START, WIN }

	private static final int WIDTH = 35;
	private final int HEIGHT = 35;

	@Override
	public int randomRespawnCell(Char ch) {
		int pos = WIDTH * 19 + 17;
		int cell;
		do {
			cell = pos + PathFinder.NEIGHBOURS8[Random.Int(8)];
		} while (!passable[cell] || (ch != null && Char.hasProp(ch, Char.Property.LARGE) && !openSpace[cell])
		    || Actor.findChar(cell) != null);
		return cell;
	}

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);
		pro = GO_START;
		setMapStart();

		return true;
	}
	private static final short W = Terrain.WALL;

	private static final short X = Terrain.WALL;
	private static final short A = Terrain.CHASM;

	private static final short M = Terrain.WELL;
	private static final short E = Terrain.CHASM;
	private static final short J = Terrain.ENTRANCE;
	private static final short O = Terrain.WATER;
	private static final short P = Terrain.EMPTY_SP;
	private static final short B = Terrain.EMPTY_SP;
	private static final short K = Terrain.EMPTY;
	private static final short L = Terrain.EMPTY;
	private static final short D = Terrain.DOOR;
	private static final short T = Terrain.PEDESTAL;
	private static final short S = Terrain.STATUE;

	public static int[] FourCrystal = new int[] {651, 787, 643, 507};

	private static final int[] WorldRoomShort = {
		W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,
		W,E,E,E,W,W,W,W,W,E,E,E,E,E,E,E,W,W,W,E,E,E,E,E,E,E,W,W,W,W,W,E,E,E,W,
		W,E,E,E,O,O,O,O,O,E,E,E,E,E,E,E,W,J,W,E,E,E,E,E,E,E,O,O,O,O,O,E,E,E,W,
		W,E,E,E,P,P,P,P,P,E,E,E,E,E,E,E,W,O,W,E,E,E,E,E,E,E,P,P,P,P,P,E,E,E,W,
		W,E,E,E,P,E,E,E,P,E,E,E,E,E,E,E,W,K,W,E,E,E,E,E,E,E,P,E,E,E,P,E,E,E,W,
		W,E,P,E,P,E,M,E,P,E,P,E,P,E,P,E,W,P,W,E,P,E,P,E,P,E,P,E,M,E,P,E,P,E,W,
		W,E,E,E,P,E,E,E,P,E,E,E,E,E,E,E,W,P,W,E,E,E,E,E,E,E,P,E,E,E,P,E,E,E,W,
		W,E,E,E,P,P,P,P,P,E,E,E,E,E,E,E,W,P,W,E,E,E,E,E,E,E,P,P,P,P,P,E,E,E,W,
		W,E,E,E,E,E,P,E,E,E,E,E,E,E,E,E,W,K,W,E,E,E,E,E,E,E,E,E,P,E,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,P,W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,E,E,E,P,E,W,W,W,W,E,E,E,E,W,P,W,E,E,E,E,W,W,W,W,E,P,E,E,E,E,E,W,
		W,E,E,E,E,E,E,E,W,K,K,W,W,W,W,W,W,D,W,W,W,W,W,W,K,K,W,E,E,E,E,E,E,E,W,
		W,E,E,E,E,E,P,E,W,K,K,K,K,K,K,K,W,K,W,K,K,K,K,K,K,K,W,E,P,E,E,E,E,E,W,
		W,E,E,E,E,E,E,E,W,K,K,K,K,K,K,K,W,O,W,K,K,K,K,K,K,K,W,E,E,E,E,E,E,E,W,
		W,W,W,W,W,W,W,W,W,K,K,K,K,K,K,K,O,O,O,K,K,K,K,K,K,K,W,W,W,W,W,W,W,W,W,
		W,B,B,B,B,B,B,B,W,K,K,K,K,K,K,O,O,O,O,O,K,K,K,K,K,K,W,B,B,B,B,B,B,B,W,
		W,B,K,K,K,K,K,B,W,K,K,K,K,K,O,O,O,K,O,O,O,K,K,K,K,K,W,B,K,K,K,K,K,B,W,
		W,B,K,B,B,B,K,B,W,K,K,K,K,K,O,O,K,K,K,O,O,K,K,K,K,K,W,B,K,B,B,B,K,B,W,
		W,B,B,B,T,B,B,B,W,K,K,K,K,O,O,K,O,O,O,K,O,O,K,K,K,K,W,B,B,B,T,B,B,B,W,
		W,B,K,B,B,B,K,B,D,P,P,K,K,O,K,K,O,K,O,K,K,O,K,K,P,P,D,B,K,B,B,B,K,B,W,
		W,B,K,K,K,K,K,B,W,K,K,K,K,O,O,K,O,O,O,K,O,O,K,K,K,K,W,B,K,K,K,K,K,B,W,
		W,B,K,K,K,K,K,B,W,K,K,K,K,K,O,O,K,K,K,O,O,K,K,K,K,K,W,B,K,K,K,K,K,B,W,
		W,B,B,B,B,B,B,B,W,K,K,K,K,K,O,O,O,K,O,O,O,K,K,K,K,K,W,B,B,B,B,B,B,B,W,
		W,W,W,W,W,W,W,W,W,K,K,K,K,K,K,O,O,O,O,O,K,K,K,K,K,K,W,W,W,W,W,W,W,W,W,
		W,E,E,W,T,W,E,E,W,K,K,K,K,K,K,K,O,O,O,K,K,K,K,K,K,K,W,E,W,T,W,E,E,E,W,
		W,E,E,W,K,W,E,E,W,K,K,W,W,W,K,K,K,O,K,K,K,W,W,W,K,K,W,E,W,K,W,E,E,E,W,
		W,E,E,W,K,W,E,E,W,K,K,W,E,W,K,K,K,K,K,K,K,W,E,W,K,K,W,E,W,K,W,E,E,E,W,
		W,E,E,W,K,W,E,E,W,W,W,W,E,W,K,K,K,P,K,K,K,W,E,W,W,W,W,E,W,K,W,E,E,E,W,
		W,E,E,W,K,W,E,E,E,E,E,E,E,W,K,K,K,K,K,K,K,W,E,E,E,E,E,E,W,K,W,E,E,E,W,
		W,E,E,W,K,W,E,E,E,E,E,E,E,W,K,K,K,P,K,K,K,W,E,E,E,E,E,E,W,K,W,E,E,E,W,
		W,E,E,W,K,W,W,W,W,W,W,W,W,W,K,K,W,W,W,K,K,W,W,W,W,W,W,W,W,K,W,E,E,E,W,
		W,E,E,W,K,K,K,K,K,K,K,K,K,D,K,P,W,E,W,P,K,D,K,K,K,K,K,K,K,K,W,E,E,E,W,
		W,E,E,W,W,W,W,W,W,W,W,W,W,W,K,K,W,W,W,K,K,W,W,W,W,W,W,W,W,W,W,E,E,E,W,
		W,E,E,E,E,E,E,E,E,E,E,E,E,W,K,K,K,P,K,K,K,W,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,
	};

	private static final int[] EndMap = {
		W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,
		W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,K,O,K,W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,W,W,W,W,W,W,W,W,W,E,E,E,W,K,O,K,W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,W,B,B,B,B,B,B,B,W,E,E,E,W,K,O,K,W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,W,B,K,K,K,K,K,B,W,E,E,E,W,K,O,K,W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,W,B,K,B,B,B,K,B,W,E,E,E,W,K,O,K,W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,W,B,B,B,T,B,B,B,W,E,E,E,W,K,O,K,W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,W,B,K,B,B,B,K,B,W,E,E,E,W,K,O,K,W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,W,B,K,K,K,K,K,B,W,E,W,W,W,K,O,K,W,W,W,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,W,B,B,B,B,B,B,B,W,E,W,S,K,K,K,K,K,S,W,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,W,W,W,W,B,W,W,W,W,E,W,K,O,K,O,K,O,K,W,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,E,E,E,W,B,W,W,W,W,W,W,K,O,K,O,K,O,K,W,W,W,W,W,E,E,E,E,E,E,E,E,W,
		W,E,E,E,E,E,W,B,W,W,S,K,K,K,K,O,K,O,K,O,K,K,K,K,S,W,E,E,E,E,E,E,E,E,W,
		W,E,E,E,E,E,W,B,W,W,K,O,O,O,O,O,K,O,K,O,O,O,O,O,K,W,E,E,E,E,E,E,E,E,W,
		W,E,E,E,E,E,W,B,W,W,K,O,K,S,K,K,K,T,K,K,K,S,K,O,K,W,E,E,E,E,E,E,E,E,W,
		W,W,W,W,W,W,W,D,W,W,K,K,K,K,B,B,B,B,B,B,B,K,K,K,K,W,W,W,W,W,W,W,W,W,W,
		W,K,K,K,K,K,K,K,K,S,K,K,K,K,B,K,K,K,K,K,B,K,K,K,K,S,K,K,K,K,K,K,K,K,W,
		W,O,O,O,K,K,O,K,O,K,O,K,O,K,B,K,B,B,B,K,B,K,O,O,O,K,K,K,K,K,K,O,O,O,W,
		W,O,K,O,O,O,O,O,O,K,K,K,O,T,B,B,B,K,B,B,B,T,O,K,K,K,O,O,O,O,O,O,K,O,W,
		W,O,O,O,K,K,K,K,K,K,O,O,O,K,B,K,B,B,B,K,B,K,O,K,O,K,O,K,O,K,K,O,O,O,W,
		W,K,K,K,K,K,K,K,K,S,K,K,K,K,B,K,K,K,K,K,B,K,K,K,K,S,K,K,K,K,K,K,K,K,W,
		W,W,W,W,W,W,W,W,W,W,K,O,K,K,B,B,B,B,B,B,B,K,K,K,K,W,W,D,W,W,W,W,W,W,W,
		W,E,E,E,E,E,E,E,E,W,K,O,K,S,K,K,K,T,K,K,K,S,K,O,K,W,W,B,W,E,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,W,K,O,O,O,O,O,K,O,K,O,O,O,O,O,K,W,W,B,W,E,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,W,S,K,K,K,K,O,K,O,K,O,K,K,K,K,S,W,W,B,W,E,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,W,W,W,W,W,K,O,K,O,K,O,K,W,W,W,W,W,W,B,W,E,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,E,E,E,E,W,K,O,K,O,K,O,K,W,E,E,E,E,W,B,W,E,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,E,E,E,E,W,S,K,K,K,K,K,S,W,E,E,E,W,W,D,W,W,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,E,E,E,E,W,W,W,K,O,K,W,W,W,E,E,E,W,K,K,K,W,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,K,O,K,W,E,E,E,E,E,W,K,T,K,W,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,K,O,K,W,E,E,E,E,E,W,K,K,K,W,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,K,O,K,W,E,E,E,E,E,W,W,W,W,W,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,K,O,K,W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,K,O,K,W,E,E,E,E,E,E,E,E,E,E,E,E,E,E,W,
		W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,W,
	};

	private void setMapStart() {
		int entrance = 87;

		LevelTransition enter = new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE);
		transitions.add(enter);

		LevelTransition exit = new LevelTransition(this, 0, LevelTransition.Type.REGULAR_EXIT);
		transitions.add(exit);

		map = WorldRoomShort.clone();
	}

	public void setMapEnd() {
		transitions.clear();
		int entrance = 52;
		int exit = 647;
		LevelTransition enter = new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE);
		transitions.add(enter);

		LevelTransition exit2 = new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT);
		transitions.add(exit2);

		int doorPos = 647;
		Mob.holdAllies(this, doorPos);
		Mob.restoreAllies(this, Party.leader().pos, doorPos);
	}

	@Override
	public void occupyCell(Char ch) {
		super.occupyCell(ch);
		if (!Party.isHero(ch))
			return;
		if (ch.pos == LDBossDoor && pro == GO_START)
			progress();
		if (pro == MAZE_START)
			resumeFight();
		if (pro != START)
			return;
		int from = ch.pos;
		int to = from == 844 ? 111 : from == 869 ? 133 : from == 181 || from == 203 ? 682 : -1;
		if (to != -1 && heaps.get(from) == null && Actor.findChar(to) == null)
			ScrollOfTeleportation.appear(ch, to);
		if (ch.pos == 682)
			Buff.detach(ch, Levitation.class);
		else if (ch.pos == 111 || ch.pos == 133)
			Buff.affect(ch, Levitation.class, 1e30f);
	}

	public void progress() {
		if (pro != GO_START)
			return;
		pro = START;
		Buff.detach(Party.keeper(), MazeTreasure.Score.class);
		drop(new MazeTreasure.Moon(), new int[] {634, 660, 308, 286}[Random.NormalIntRange(0, 3)]);
		seal();
		playBossMusic();
		DiamondKnight knight = new DiamondKnight();
		knight.state = knight.WANDERING;
		knight.pos = 682;
		GameScene.add(knight);
		for (int cell : new int[] {HOME, MDX, getBossDoor}) {
			set(cell, cell == getBossDoor ? Terrain.LOCKED_DOOR : Terrain.EMPTY);
			GameScene.updateMap(cell);
		}
		for (Hero h : Party.heroes) {
			for (com.shatteredpixel.shatteredpixeldungeon.items.Ankh a :
			    h.belongings.getAllItems(com.shatteredpixel.shatteredpixeldungeon.items.Ankh.class)) {
				int cell = Actor.findChar(MDX) == null ? MDX : randomRespawnCell(null);
				GameScene.add(Mimic.spawnAt(cell, CrystalMimic.class, a.detachAll(h.belongings.backpack)));
			}
		}
		Dungeon.observe();
	}

	void openMaze(DiamondKnight knight) {
		pro = MAZE_START;
		// A crystal mimic may still be guarding a hero's ankh here.
		Char occupant=Actor.findChar(MDX);
		if(occupant!=null && occupant!=knight) ScrollOfTeleportation.appear(occupant,randomRespawnCell(occupant));
		ScrollOfTeleportation.appear(knight, MDX);
		CoopLevels.moveAll(STARTPOS);
		for (Hero h : Party.heroes) Buff.detach(h, Levitation.class);
		TPDoor door = new TPDoor();
		door.pos = 682;
		GameScene.add(door);
		Dungeon.generatedLevels.remove(Integer.valueOf(MiniChestMazeLevel.Gate.ID * 1000 + Dungeon.depth));
	}

	public void resumeFight() {
		if (pro != MAZE_START || !Dungeon.levelHasBeenGenerated(Dungeon.depth, MiniChestMazeLevel.Gate.ID))
			return;
		pro = VSBOSS_START;
		ArrayList<Item> items = new ArrayList<>();
		for (Heap heap : heaps.valueList()) {
			items.addAll(heap.items);
			heap.destroy();
		}
		for (Mob mob : mobs.toArray(new Mob[0])) {
			if (mob instanceof TPDoor) {
				mob.destroy();
				mob.sprite.killAndErase();
			}
			if (mob instanceof DiamondKnight) {
				((DiamondKnight) mob).phase = 2;
				mob.HP = 300;
				mob.pos = 647;
				mob.sprite.place(647);
			}
		}
		map = EndMap.clone();
		buildFlagMaps();
		cleanWalls();
		java.util.Arrays.fill(visited, false);
		java.util.Arrays.fill(mapped, false);
		setMapEnd();
		GameScene.resetMap();
		CoopLevels.moveAll(962);
		for (Item item : items)
			if (!item.collect())
				drop(item, 962);
		drop(
		    Random.Float() < .5f ? new MazeTreasure.Seal() : new MazeTreasure.Heart(), Random.Int(2) == 0 ? 217 : 1042);
		for (int cell : FourCrystal) {
			DCrystal crystal = new DCrystal();
			crystal.pos = cell;
			GameScene.add(crystal);
		}
		Dungeon.observe();
	}

	protected void createMobs() {}
	//keep track of removed items as the level is changed. Dump them back into the level at the end.

	private static final int getBossDoor = WIDTH * 11 + 17;
	private static final int LDBossDoor = WIDTH * 12 + 17;

	public static final int MDX = 1102;
	public static final int STARTPOS = 787;
	private static final int HOME = 87;

	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
		ArrayList<Item> bonesItems = Bones.get();
		if (bonesItems != null) {
			for (Item i : bonesItems) {
				drop(i, WIDTH * 19 + 17).setHauntedIfCursed().type = Heap.Type.REMAINS;
			}
		}
		Random.popGenerator();
	}

	public String tilesTex() { return "sprites/packs/magicling_bosses/tiles_coldchest.png"; }

	public String waterTex() { return Assets.Environment.WATER_PRISON; }
}

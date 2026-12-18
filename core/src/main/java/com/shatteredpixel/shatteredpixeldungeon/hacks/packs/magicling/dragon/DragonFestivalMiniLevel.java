/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.MiningLevelPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MineEntrance;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MineGiantRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MineLargeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.watabou.utils.Random;
import java.util.ArrayList;

public class DragonFestivalMiniLevel extends CavesLevel {
	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
		ArrayList<Item> bonesItems = Bones.get();
		if (bonesItems != null) {
			int cell = randomDropCell();
			if (cell != -1){
				if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
					map[cell] = Terrain.GRASS;
					losBlocking[cell] = false;
				}
				for (Item i : bonesItems) {
					drop(i, cell).setHauntedIfCursed().type = Heap.Type.REMAINS;
				}
			}
		}
		Random.popGenerator();

		int cell = randomDropCell();
		if (cell != -1){
			if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
				map[cell] = Terrain.GRASS;
				losBlocking[cell] = false;
			}
			drop( Generator.randomUsingDefaults(Generator.Category.FOOD), cell );
		}
		if (Blacksmith.Quest.Type() == Blacksmith.Quest.GNOLL){

			cell = randomDropCell();
			if (cell != -1){
				if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
					map[cell] = Terrain.GRASS;
					losBlocking[cell] = false;
				}
				drop( Generator.randomUsingDefaults(Generator.Category.FOOD), cell );
			}
		}

		if (Dungeon.isChallenged(Challenges.DARKNESS)){
			cell = randomDropCell();
			if (cell != -1){
				if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
					map[cell] = Terrain.GRASS;
					losBlocking[cell] = false;
				}
				drop( new Torch(), cell );
			}
		}
	}
	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();

		initRooms.add(roomEntrance = new MineEntrance());
		if (Dungeon.depth < 14) initRooms.add(roomExit = new ExitRoom());

		StandardRoom s;
		s = new NukeRoom();
		s.setSizeCat();
		initRooms.add(s);

		int rooms = 3;
		for (int i = 0; i < rooms; i++){
			s = new MineLargeRoom();
			s.setSizeCat();
			initRooms.add(s);
		}

		int trooms = 2;
		for (int i = 0; i < trooms; i++){
			s = new MineGiantRoom();
			s.setSizeCat();
			initRooms.add(s);
		}

		SpecialRoom s1;
		s1 = new BigFishBossRoom();
		initRooms.add(s1);

		return initRooms;
	}

	@Override
	protected boolean build(){
		if (!super.build()) return false;
		for (LevelTransition t : transitions){
			if (t.type == LevelTransition.Type.BRANCH_ENTRANCE && Dungeon.depth>11){
				t.type = LevelTransition.Type.REGULAR_ENTRANCE;
				t.destDepth = Dungeon.depth-1;
				t.destBranch = FestivalBranch.ID;
				t.destType = LevelTransition.Type.REGULAR_EXIT;
			}
		}
		return true;
	}

	@Override
	public boolean activateTransition(Hero h, LevelTransition t){
		if (t.type == LevelTransition.Type.BRANCH_ENTRANCE){
			if (!locked) Branches.toLibrary(Branches.byId(FestivalBranch.ID));
			return !locked;
		}
		return super.activateTransition(h,t);
	}

	@Override
	protected Painter painter() {
		return new MiningLevelPainter()
				.setGold(Random.NormalIntRange(42, 46))
				.setWater(0.4f, 0)
				.setGrass(0.6f, 1);
	}

	public String tilesTex(){ return MagicLingDragon.DIR+"tiles_cold_mine.png"; }
}

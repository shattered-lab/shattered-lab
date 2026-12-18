// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.PirahaKing;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PhantomPiranha;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.BigFishBossRoom;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.DragonFestivalMiniLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.NukeRoom;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.PiraLand;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.RiceRat;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MineGiantRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MineLargeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Boss Rush adapter for DragonFestivalMiniLevel (PirahaKing): uses standard entrance/exit rooms
//and spawns the fork's depth-21 festival mob pool (PiraLand, RiceRat, PhantomPiranha).
public class RushFestivalLevel extends DragonFestivalMiniLevel {

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();

		initRooms.add(roomEntrance = EntranceRoom.createEntrance());
		initRooms.add(roomExit = ExitRoom.createExit());

		StandardRoom s = new NukeRoom();
		s.setSizeCat();
		initRooms.add(s);

		for (int i = 0; i < 3; i++) {
			s = new MineLargeRoom();
			s.setSizeCat();
			initRooms.add(s);
		}

		for (int i = 0; i < 2; i++) {
			s = new MineGiantRoom();
			s.setSizeCat();
			initRooms.add(s);
		}

		initRooms.add(new BigFishBossRoom());
		return initRooms;
	}

	@Override
	public int mobLimit() {
		return 0;
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createMobs() {
		//Fork MobSpawner.getBossRushMobPool(21): PiraLand x2, RiceRat x2, PhantomPiranha x2
		placeLandMob(new PiraLand());
		placeLandMob(new PiraLand());
		placeLandMob(new RiceRat());
		placeLandMob(new RiceRat());
		placeWaterMob(new PhantomPiranha());
		placeWaterMob(new PhantomPiranha());
	}

	private void placeLandMob(Mob mob) {
		for (int i = 0; i < 30; i++) {
			int cell = randomRespawnCell(mob);
			if (cell != -1 && cell != entrance() && !water[cell]) {
				mob.pos = cell;
				mobs.add(mob);
				return;
			}
		}
	}

	private void placeWaterMob(Mob mob) {
		ArrayList<Integer> waterCells = new ArrayList<>();
		for (int i = 0; i < length; i++) {
			if (water[i] && passable[i] && i != entrance() && findMob(i) == null) {
				waterCells.add(i);
			}
		}
		if (!waterCells.isEmpty()) {
			mob.pos = Random.element(waterCells);
			mobs.add(mob);
		}
	}

	//the way down opens only after the Piranha King dies, like every other rush arena
	public boolean kingAlive() {
		for (Mob m : mobs) {
			if (m instanceof PirahaKing && m.isAlive()) return true;
		}
		return false;
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (transition != null && transition.type == LevelTransition.Type.REGULAR_EXIT && kingAlive()) {
			GLog.w(Messages.get(RushFestivalLevel.class, "king_alive"));
			return false;
		}
		return RushArenas.activate(this, transition);
	}
}

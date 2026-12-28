/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.AquariumRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SuspiciousChestRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BlazingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WeakeningTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;
import java.util.ArrayList;

public class DragonCaveLevel extends RegularLevel {
	@Override
	protected int standardRooms(boolean forceMax) {
		if (forceMax) return 6;

		return 4+ Random.chances(new float[]{1, 3, 1});
	}
	@Override
	public void playLevelMusic(){
		Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST,CavesLevel.CAVES_TRACK_CHANCES,false);
	}

	@Override
	protected void createItems() {
		drop(Generator.random(Generator.Category.FOOD),  randomDestination(Dungeon.hero()));
		drop(Generator.random(Generator.Category.STONE), randomDestination(Dungeon.hero()));
		drop(Generator.random(Generator.Category.SCROLL),randomDestination(Dungeon.hero()));
		drop(Generator.random(Generator.Category.SCROLL),randomDestination(Dungeon.hero()));
		drop(Generator.random(Generator.Category.POTION),randomDestination(Dungeon.hero()));
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		if (forceMax) return 2;

		return 1+Random.chances(new float[]{1, 4});
	}
	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();

		initRooms.add( roomEntrance = new CaveEntranceRoom());
		initRooms.add( roomExit	 = new CaveExitRoom() );

		int standards = standardRooms(false);
		for (int i = 0; i < standards; i++) {
			//These rooms spawn enemies during painting, bypassing the caves' empty createMobs.
			StandardRoom s;
			do {
				s = StandardRoom.createRoom();
			} while (s instanceof AquariumRoom || s instanceof SuspiciousChestRoom);

			s.setSizeCat(1, 1);
			initRooms.add(s);
		}

		int rooms = Random.NormalIntRange(1, 2);
		for (int i = 0; i < rooms; i++){
			initRooms.add(new RIPSwordRoom());
		}
		return initRooms;
	}

	protected int nTraps() {
		return 24;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		HallsLevel.addHallsVisuals( this, visuals );
		return visuals;
	}

	@Override
	protected void createMobs() {
	}

	public Actor addRespawner() {
		DragonBranch.arrived();
		return null;
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class[]{
				FrostTrap.class, StormTrap.class, WeakeningTrap.class, BlazingTrap.class,
		DisintegrationTrap.class};
	}

	@Override
	protected Painter painter() {
		return new CavesPainter()
				.setWater(feeling == Feeling.WATER ? 0.85f : 0.30f, 5)
				.setGrass(feeling == Feeling.GRASS ? 0.80f : 0.20f, 4)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected float[] trapChances() {
		return new float[]{
			   7, 2, 3, 6, 9};
	}

	@Override
	public String tilesTex() {
		return MagicLingDragon.DIR+"tiles_fire.png";
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition){
		if (transition.destBranch == 0 && DragonBranch.leave(this)) return true;
		return super.activateTransition(hero,transition);
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.STATUE:case Terrain.STATUE_SP:
				return Messages.get(DragonCaveLevel.class, "statue_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(DragonCaveLevel.class, "statue_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_HALLS;
	}

}

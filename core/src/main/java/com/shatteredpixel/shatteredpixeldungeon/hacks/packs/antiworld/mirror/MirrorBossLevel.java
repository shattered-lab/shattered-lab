/*
 * Shattered Lab, content pack "Antiworld: Mirror".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * MirrorBossLevel: floor 25 of the Mirror, You's floor. An empty maze over a chasm: the entrance, 24 empty
 * rooms and a 13 to 15 cells wide room where the exit would be, with You waiting in its middle. There are no
 * other monsters and no items. Falling into the chasm puts the hero back at the stairs up (there is no floor
 * below), and an item that falls in lands there too. The music follows the fight: the Mirror's theme, You's
 * first phase, silence through the pause, its second phase.
 * Changes from the fork: the room's stairs down are removed as in the fork, and come back once You is beaten,
 * leading to the Antiworld door (the fork offered to end the run there instead).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class MirrorBossLevel extends MirrorLevel implements Branches.LocalFall {

	//You's room, in place of the exit room
	public static class ArenaRoom extends ExitRoom {
		@Override
		public int minWidth(){
			return Mirror.ARENA_MIN;
		}

		@Override
		public int minHeight(){
			return Mirror.ARENA_MIN;
		}

		@Override
		public int maxWidth(){
			return Mirror.ARENA_MAX;
		}

		@Override
		public int maxHeight(){
			return Mirror.ARENA_MAX;
		}
	}

	//where You starts (the room's middle) and where the stairs down were
	private int bossCell = -1, exitCell = -1;
	//You is dead: the way out is open (and You never comes back on this floor)
	private boolean beaten;

	public int bossCell(){
		return bossCell;
	}

	public int exitCell(){
		return exitCell;
	}

	public boolean beaten(){
		return beaten;
	}

	public Room arena(){
		return roomExit;
	}

	@Override
	protected ArrayList<Room> initRooms(){
		ArrayList<Room> rooms = new ArrayList<>();
		rooms.add( roomEntrance = new EntranceRoom() );
		rooms.add( roomExit = new ArenaRoom() );
		for (int i = 0; i < Mirror.BOSS_FLOOR_ROOMS; i++) rooms.add( new EmptyRoom() );
		return rooms;
	}

	@Override
	protected boolean build(){
		if (!super.build()) return false;
		LevelTransition exit = exitTransition();
		if (exit == null) return false;
		bossCell = pointToCell( roomExit.center() );
		exitCell = exit.cell();
		map[exitCell] = Terrain.EMPTY;
		transitions.remove( exit );
		return true;
	}

	//the stairs down, or null (getTransition(type) falls back to the stairs up)
	public LevelTransition exitTransition(){
		for (LevelTransition t : transitions) if (t.type == LevelTransition.Type.REGULAR_EXIT) return t;
		return null;
	}

	public YouBoss you(){
		for (Mob m : mobs) if (m instanceof YouBoss) return (YouBoss) m;
		return null;
	}

	//You.die
	public void bossDefeated(){
		beaten = true;
		unseal();
		if (exitCell >= 0 && exitTransition() == null){
			Level.set( exitCell, Terrain.EXIT, this );
			transitions.add( new LevelTransition( this, exitCell, LevelTransition.Type.REGULAR_EXIT ) );
			if (Dungeon.level == this) GameScene.updateMap( exitCell );
		}
	}

	@Override
	public void playLevelMusic(){
		YouBoss you = you();
		if (you != null && you.intermission()){
			Music.INSTANCE.stop();
			return;
		}
		int phase = you == null ? 0 : you.musicPhase();
		Mirror.playMusic( phase == 2 ? Mirror.MUSIC_YOU_2 : phase == 1 ? Mirror.MUSIC_YOU_1 : Mirror.MUSIC_ROOM );
	}

	@Override
	public void seal(){
		if (locked) return;
		super.seal();
		Game.runOnRenderThread( this::playLevelMusic );
	}

	@Override
	public void unseal(){
		if (!locked) return;
		super.unseal();
		Game.runOnRenderThread( this::playLevelMusic );
	}

	//the way out, once You is beaten, leads to the Antiworld door
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ){
		if (transition.type == LevelTransition.Type.REGULAR_EXIT){
			if (locked || !beaten) return false;
			Branches.toLibrary( Branches.byId( AntiworldDoor.ID ) );
			return true;
		}
		return super.activateTransition( hero, transition );
	}

	@Override
	protected void createMobs(){
		//a reset of the floor (a resurrection) never brings back a beaten You
		if (beaten) return;
		YouBoss you = new YouBoss();
		you.pos = bossCell;
		mobs.add( you );
	}

	@Override
	protected void createItems(){
		itemsToSpawn.clear();
	}

	@Override
	public Mob createMob(){
		return null;
	}

	@Override
	public int mobLimit(){
		return 0;
	}

	@Override
	public boolean spawnMob( int disLimit ){
		return false;
	}

	@Override
	public Actor addRespawner(){
		return null;
	}

	@Override
	public int fallCell( boolean fallIntoPit ){
		return entrance();
	}

	//an item that falls into the chasm lands by the stairs up, as the hero does
	@Override
	public Heap drop( Item item, int cell ){
		if (Dungeon.level == this && cell >= 0 && cell < length() && pit[cell]) cell = entrance();
		return super.drop( item, cell );
	}

	private static final String BOSS_CELL = "boss_cell";
	private static final String EXIT_CELL = "exit_cell";
	private static final String BEATEN = "you_beaten";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( BOSS_CELL, bossCell );
		bundle.put( EXIT_CELL, exitCell );
		bundle.put( BEATEN, beaten );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		bossCell = bundle.getInt( BOSS_CELL );
		exitCell = bundle.contains( EXIT_CELL ) ? bundle.getInt( EXIT_CELL ) : -1;
		beaten = bundle.getBoolean( BEATEN );
	}
}

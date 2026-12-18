/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/ThiefCatchLevel.java): boss arenas room 19, under the Thief King's lair, where a fall through its
 * floor lands. A small cave level of murky water and grass: the stairs up lead back to the lair, and one
 * shadow bandit waits in a room. It has no row in the arenas menu.
 * Port notes:
 * - the fork's maze (the old sewer boss generator: an entrance room and a loop of four rooms) is built by the
 *   4.0.2 loop builder from an entrance room and five standard rooms;
 * - the fork placed the bandit only while a flag of another level (Dungeon.tengudenkilled) was false, a copy
 *   and paste slip: the bandit is always there;
 * - items as the fork's RegularLevel placed them: three, then each more with a 30% chance, in heaps, chests,
 *   skeletons and mimics, and the remains of a hero who died here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.AquariumRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.MinefieldRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SuspiciousChestRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WornDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ThiefCatchLevel extends RegularLevel {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CAVES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> rooms = new ArrayList<>();
		rooms.add( roomEntrance = new EntranceRoom() );
		for (int i = 0; i < 5; i++) {
			StandardRoom s;
			do {
				s = StandardRoom.createRoom();
			} while (s instanceof AquariumRoom || s instanceof SuspiciousChestRoom || s instanceof MinefieldRoom);
			rooms.add( s );
		}
		return rooms;
	}

	@Override
	protected Painter painter() {
		return new CavesPainter()
				.setWater( 0.5f, 5 )
				.setGrass( 0.40f, 4 )
				.setTraps( 0, new Class<?>[]{WornDartTrap.class}, new float[]{1} );
	}

	@Override
	protected int nTraps() {
		return 0;
	}

	//the shadow bandit, in a room other than the entrance
	@Override
	protected void createMobs() {
		ArrayList<Room> standard = new ArrayList<>();
		for (Room r : rooms) {
			if (r instanceof StandardRoom && r != roomEntrance) standard.add( r );
		}
		if (standard.isEmpty()) return;
		Mob mob = new BanditKing();
		for (int tries = 0; tries < 100; tries++) {
			Room room = Random.element( standard );
			int cell = pointToCell( room.random() );
			if (passable[cell] && !solid[cell] && !pit[cell] && findMob( cell ) == null) {
				mob.pos = cell;
				mobs.add( mob );
				return;
			}
		}
	}

	//the fork's RegularLevel.createItems()
	@Override
	protected void createItems() {
		int nItems = 3;
		while (Random.Float() < 0.3f) {
			nItems++;
		}

		for (int i = 0; i < nItems; i++) {
			Heap.Type type;
			switch (Random.Int( 20 )) {
				case 0:
					type = Heap.Type.SKELETON;
					break;
				case 1: case 2: case 3: case 4:
					type = Heap.Type.CHEST;
					break;
				case 5:
					type = null;
					break;
				default:
					type = Heap.Type.HEAP;
			}
			Item item = Generator.random();
			int cell = randomDropCell();
			if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
				map[cell] = Terrain.GRASS;
				losBlocking[cell] = false;
			}
			if (type == null) {
				if (findMob( cell ) == null) {
					mobs.add( Mimic.spawnAt( cell, item ) );
					continue;
				}
				type = Heap.Type.CHEST;
			}
			drop( item, cell ).type = type;
		}

		Random.pushGenerator( Random.Long() );
		ArrayList<Item> bones = Bones.get();
		if (bones != null) {
			int cell = randomDropCell();
			if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
				map[cell] = Terrain.GRASS;
				losBlocking[cell] = false;
			}
			for (Item item : bones) {
				drop( item, cell ).setHauntedIfCursed().type = Heap.Type.REMAINS;
			}
		}
		Random.popGenerator();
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
	public void playLevelMusic() {
		Music.INSTANCE.playTracks( CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false );
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		SewerLevel.addSewerVisuals( this, visuals );
		return visuals;
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.WATER) return Messages.get( SewerLevel.class, "water_name" );
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.EMPTY_DECO) return Messages.get( SewerLevel.class, "empty_deco_desc" );
		return super.tileDesc( tile );
	}
}

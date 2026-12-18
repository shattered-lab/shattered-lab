// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.shadow;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.DemonSpawnerRoom;

import java.util.ArrayList;

/** Antiworld: native Halls geometry, loot, torches, traps, spawner accounting and verified vanilla music. */
public class ShadowZoneLevel extends HallsLevel {

	public static final String DIR = "environment/packs/antiworld_regions/shadow/";
	{
		viewDistance = ShadowRules.darkView(viewDistance);
		color1 = 0x211c32;
		color2 = 0x777099;
	}

	@Override public String tilesTex(){ return DIR + "tiles_shadow_zone.png"; }
	@Override public String waterTex(){ return DIR + "water_shadow_zone.png"; }
	@Override public Mob createMob(){ return ShadowMobs.variant(super.createMob()); }

	@Override
	protected ArrayList<Room> initRooms(){
		ArrayList<Room> rooms = super.initRooms();
		for (int i = 0; i < rooms.size(); i++){
			if (rooms.get(i).getClass() == DemonSpawnerRoom.class) rooms.set(i, new ShadowSpawnerRoom());
		}
		return rooms;
	}
}

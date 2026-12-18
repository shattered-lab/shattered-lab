// SPDX-License-Identifier: GPL-3.0-or-later
// From Antiworld Pixel Dungeon: native Metropolis layouts/Imp quest and replacement roster.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.watabou.noosa.audio.Music;

public class ServerRoomLevel extends CityLevel {
	public static final String TILES = "environment/packs/antiworld_regions/server/tiles_server_room.png";

	// The fork tracks have no verified recoverable source; keep native Metropolis music.
	@Override public void playLevelMusic() {
		Music.INSTANCE.playTracks(CITY_TRACK_LIST, CITY_TRACK_CHANCES, false);
	}
	@Override public String tilesTex() { return TILES; }
	@Override public Mob createMob() { return ServerMobs.variant(super.createMob()); }
}

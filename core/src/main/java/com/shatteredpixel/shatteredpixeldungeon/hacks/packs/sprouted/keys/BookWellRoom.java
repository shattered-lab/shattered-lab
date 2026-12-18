/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/painters/MagicWellPainter.java): the Chasm's magic wells, behind an open door. Each holds water of
 * awareness, of health or of transmutation (Warped's well water).
 * Port note: the fork gave the run's first well past a set depth water of transmutation (Dungeon.transmutation);
 * the main dungeon's wells are vanilla here, so each Chasm well picks one of the three.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfAwareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.WaterOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class BookWellRoom extends SpecialRoom {

	private static final Class<?>[] WATERS = { WaterOfAwareness.class, WaterOfHealth.class, WaterOfTransmutation.class };

	@SuppressWarnings("unchecked")
	@Override
	public void paint( Level level ) {

		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );

		Point c = center();
		Painter.set( level, c.x, c.y, Terrain.WELL );

		Class<? extends WellWater> waterClass = (Class<? extends WellWater>) Random.element( WATERS );
		WellWater.seed( c.x + level.width() * c.y, 1, waterClass, level );

		entrance().set( Door.Type.REGULAR );
	}
}

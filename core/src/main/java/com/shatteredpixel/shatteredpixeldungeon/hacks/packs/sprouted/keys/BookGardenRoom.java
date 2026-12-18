/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/painters/GardenPainter.java): the Fortress's gardens. High grass round a lawn behind an open door,
 * with a sungrass or a blandfruit bush (or 1 in 5 of the rest both; with the "no food" challenge a sungrass
 * half the time), and on the Fortress three honeypots 3 times in 4 and an ankh 3 times in 4. The first garden
 * of the run also holds the ankh chain, 1 in 100 has a steel honeypot, and in May and June 1 in 100 an easter
 * egg (both from the pets pack, sprouted_pets, and only while it is on).
 * Port notes: vanilla gardens keep their locked door and key; the fork's gardens in the main dungeon are not
 * ported (the ankh chain comes with the Fortress's first garden). Plants never share a cell, and items lie on
 * free cells of the garden.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Foliage;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedClock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory.AnkhChain;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.plants.BlandfruitBush;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.watabou.utils.Random;

import java.util.Calendar;

public class BookGardenRoom extends SpecialRoom {

	//the fork's limitedDrops.ankhChain, in SproutedState.dropped
	public static final String ANKH_CHAIN = "ankh_chain";

	@Override
	public void paint( Level level ) {

		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.HIGH_GRASS );
		Painter.fill( level, this, 2, Terrain.GRASS );

		entrance().set( Door.Type.REGULAR );

		if (Dungeon.isChallenged( Challenges.NO_FOOD )) {
			if (Random.Int( 2 ) == 0) {
				level.plant( new Sungrass.Seed(), plantPos( level ) );
			}
		} else {
			int bushes = Random.Int( 3 );
			if (bushes == 0) {
				level.plant( new Sungrass.Seed(), plantPos( level ) );
			} else if (bushes == 1) {
				level.plant( new BlandfruitBush.Seed(), plantPos( level ) );
			} else if (Random.Int( 5 ) == 0) {
				level.plant( new Sungrass.Seed(), plantPos( level ) );
				level.plant( new BlandfruitBush.Seed(), plantPos( level ) );
			}
		}

		//the first garden of the run (FortressLevel marks the chain dropped once the level is built)
		SproutedState s = SproutedState.peek();
		if ((s == null || !s.dropped.contains( ANKH_CHAIN )) && !hasChain( level )) {
			put( level, new AnkhChain() );
		}

		if (Random.Int( 100 ) == 0) {
			put( level, KeyHooks.later( "pets.SteelHoneypot" ) );
		}

		int month = SproutedClock.month();
		if (Random.Int( 100 ) == 0 && (month == Calendar.MAY || month == Calendar.JUNE)) {
			put( level, KeyHooks.later( "pets.EasterEgg" ) );
		}

		//the fork's depth 32: the Fortress, the only level with these gardens
		if (Random.Float() < 0.75f) {
			put( level, new Honeypot() );
			put( level, new Honeypot() );
			put( level, new Honeypot() );
		}

		if (Random.Float() < 0.75f) {
			put( level, new Ankh() );
		}

		Foliage light = (Foliage) level.blobs.get( Foliage.class );
		if (light == null) {
			light = new Foliage();
		}
		for (int i = top + 1; i < bottom; i++) {
			for (int j = left + 1; j < right; j++) {
				light.seed( level, j + level.width() * i, 1 );
			}
		}
		level.blobs.put( Foliage.class, light );
	}

	public static boolean hasChain( Level level ) {
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap h : level.heaps.valueList()) {
			for (Item i : h.items) {
				if (i instanceof AnkhChain) return true;
			}
		}
		return false;
	}

	//a cell of the garden with no plant
	private int plantPos( Level level ) {
		int pos;
		int tries = 0;
		do {
			pos = level.pointToCell( random() );
		} while (level.plants.get( pos ) != null && tries++ < 100);
		return pos;
	}

	//an item on a cell of the garden with no item; nothing for an item of a pack that is off
	private void put( Level level, Item item ) {
		if (item == null) return;
		int pos;
		int tries = 0;
		do {
			pos = level.pointToCell( random() );
		} while (level.heaps.get( pos ) != null && tries++ < 100);
		level.drop( item, pos );
	}
}

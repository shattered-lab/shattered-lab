/*
 * Shattered Lab, content pack "Antiworld: Barber Catacombs".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack: the Barber's Catacombs, part 4 of the fork's rat route (branch 17, depths 21 to 25), below the Forge of
 * Wishes: four floors of a dark, silent, empty stone maze with barricades and cracked masonry that bombs break, and
 * on floor 25 the hall of the Barber, chained under the smiths' furnace. The way in is the way on of the Smith of
 * Indor's furnace (floor 20), which opens while this pack is on; Rat City's, the Gnome Mines' and the Forge's packs
 * must be on too. The way out after the Barber leads back to the Antiworld door. The pack has no items of its own.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.RatCityBranch;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

public class AntiworldBarber extends ContentPack {

	public static final String ID = "antiworld_barber";

	static {
		//depths 21 to 25 of the rat route
		RatCityBranch.chapter( Catacombs.FIRST, Catacombs.BOSS, ID, false,
				d -> d == Catacombs.BOSS ? new BarberBossLevel() : new CatacombLevel() );
	}

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new Image( Catacombs.SPRITES + "barber.png", 60, 0, 20, 20 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		return new ArrayList<>();
	}

	//the bestiary: the Barber
	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		return new ArrayList<>( Arrays.asList( BarberBoss.class ) );
	}
}

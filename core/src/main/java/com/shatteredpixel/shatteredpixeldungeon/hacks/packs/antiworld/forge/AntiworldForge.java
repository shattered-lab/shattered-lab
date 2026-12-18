/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack: the Forge of Wishes, part 3 of the fork's rat route (branch 17, depths 16 to 20), below the Gnome
 * Mines: four floors of golden halls round a furnace pit with the smiths, machines and elementals of Indor and the
 * forge rooms, and on floor 20 the furnace of the Smith of Indor, who floods it with molten metal. The way in is the
 * way on of the Gnome Wizard's hall (floor 15), which opens while this pack is on; Rat City's and the Gnome Mines'
 * packs must be on too. The pack has no items of its own.
 * In the fork the forge comes after the mines in place of the city.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.RatCityBranch;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

public class AntiworldForge extends ContentPack {

	public static final String ID = "antiworld_forge";

	static {
		//depths 16 to 20 of the rat route
		RatCityBranch.chapter( Forge.FIRST, Forge.BOSS, ID, false,
				d -> d == Forge.BOSS ? new ForgeBossLevel() : new ForgeLevel() );
	}

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new Image( Forge.SPRITES + "indor_boss_statue.png", 0, 0, 16, 16 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		return new ArrayList<>();
	}

	//the bestiary: the forge's monsters and the boss
	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		return new ArrayList<>( Arrays.asList(
				ForgeMobs.Smith.class,
				ForgeMobs.Machine.class,
				ForgeMobs.IndorElemental.class,
				ForgeMobs.Melting.class,
				IndorBoss.class
		) );
	}
}

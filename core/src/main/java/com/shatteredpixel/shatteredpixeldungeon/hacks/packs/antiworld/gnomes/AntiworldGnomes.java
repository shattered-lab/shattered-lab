/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack: the Gnome Mines, part 2 of the fork's rat route (branch 17, depths 11 to 15), below Rat City: four
 * floors of crystal mines with spinners, bats and three kinds of gnomes, the mine rooms, the gnome rocker's
 * quest on floor 13 (the keykeeper, the red key and the stolen guitar), and the Gnome Wizard's arena of mirrors
 * and prisms on floor 15, whose drop is the prism shard. The way in is the north door of the Multirat's arena
 * (Rat City floor 10), which opens while this pack is on; Rat City's pack must be on too.
 * In the fork the mines come after Rat City in place of the caves.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.RatCityBranch;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

public class AntiworldGnomes extends ContentPack {

	public static final String ID = "antiworld_gnomes";

	static {
		//registers item sheet slot 55 with the pack
		int ignored = GnomeSheet.PRISM_SHARD;
		//depths 11 to 15 of the rat route
		RatCityBranch.chapter( GnomeMines.FIRST, GnomeMines.BOSS, ID, false,
				d -> d == GnomeMines.BOSS ? new GnomeBossLevel() : new GnomeRegularLevel() );
	}

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new Image( GnomeSprites.DIR + "gnome_wizard.png", 0, 0, 16, 16 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//the boss's artifact stands among the other artifacts while the items pack is on (AntiworldItems)
		if (LibraryCatalog.packOn( "antiworld_items" )) out.add( new LibraryCatalog.Section( "sec_items" ).rowOf( RedKey.class, RockerGuitar.class ) );
		else out.add( new LibraryCatalog.Section( "sec_items" ).rowOf( PrismShard.class, RedKey.class, RockerGuitar.class ) );
		return out;
	}

	//the bestiary: the gnomes, the keykeeper and the boss (the spinners and bats are the game's)
	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		return new ArrayList<>( Arrays.asList(
				GnomeMobs.Scurrying.class,
				GnomeMobs.Fat.class,
				GnomeMobs.Tamer.class,
				GnomeRocker.Keykeeper.class,
				GnomeMobs.Wizard.class
		) );
	}
}

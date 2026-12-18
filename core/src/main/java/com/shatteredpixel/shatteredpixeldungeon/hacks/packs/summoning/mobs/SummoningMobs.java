/*
 * Shattered Lab, content pack "Summoning: monsters".
 * SummoningMobs: the regular monsters of Summoning Pixel Dungeon (TrashboxBobylev, GPLv3). The fork's
 * difficult-mode variants are left out. Not ported: its abyss family, special-room monsters, minions
 * and bosses.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class SummoningMobs extends ContentPack {

	@Override
	public String id(){
		return "summoning_mobs";
	}

	@Override
	public Image icon(){
		return new Image( SummoningMobSprites.DIR + "explodingmouse.png", 0, 0, 16, 15 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		return new ArrayList<>();
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( Dog.class );
		out.add( ExplodingTNT.class );
		out.add( DwarfGuardMob.class );
		//normally left by a dwarf guard
		out.add( WardingWraith.class );
		return out;
	}

	@Override
	public ArrayList<Spawn> spawns(){
		ArrayList<Spawn> out = new ArrayList<>();
		out.add( new Spawn( Dog.class, 2, 5, 0.2f ) );
		out.add( new Spawn( ExplodingTNT.class, 11, 14, 0.12f ) );
		out.add( new Spawn( DwarfGuardMob.class, 16, 19, 0.15f ) );
		return out;
	}
}

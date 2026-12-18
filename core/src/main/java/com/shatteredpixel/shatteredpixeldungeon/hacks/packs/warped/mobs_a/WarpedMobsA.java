/*
 * Shattered Lab, content pack "Warped: monsters I".
 * WarpedMobsA: monsters A-L of Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WarpedMobsA extends ContentPack {

	@Override
	public String id(){
		return "warped_mobs_a";
	}

	@Override
	public Image icon(){
		return new Image( MobsASprites.DIR + "clay_golem.png", 0, 0, 16, 16 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		return new ArrayList<>();
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( BrownBat.class );
		out.add( GreyRat.class );
		out.add( GnollArcher.class );
		out.add( FossilSkeleton.class );
		out.add( Assassin.class );
		out.add( KoboldIcemancer.class );
		out.add( BrokenRobot.class );
		out.add( ClayGolem.class );
		out.add( ColdSpirit.class );
		out.add( DwarfLich.class );
		out.add( IceDemon.class );
		out.add( ChaosMage.class );
		out.add( LostSoul.class );
		out.add( DemonGoo.class );
		//minibosses and a minion: summoned only, never spawned
		out.add( Larva.class );
		out.add( BlueWraith.class );
		out.add( GreyOni.class );
		return out;
	}

	@Override
	public ArrayList<Spawn> spawns(){
		ArrayList<Spawn> out = new ArrayList<>();
		//sewers
		out.add( new Spawn( BrownBat.class, 1, 3, 0.25f ) );
		out.add( new Spawn( GreyRat.class, 1, 3, 0.25f ) );
		out.add( new Spawn( GnollArcher.class, 2, 5, 0.2f ) );
		//prison
		out.add( new Spawn( GreyRat.class, 6, 6, 0.2f ) );
		out.add( new Spawn( FossilSkeleton.class, 7, 9, 0.25f ) );
		out.add( new Spawn( Assassin.class, 7, 9, 0.1f ) );
		//caves
		out.add( new Spawn( KoboldIcemancer.class, 11, 14, 0.15f ) );
		out.add( new Spawn( BrokenRobot.class, 12, 14, 0.1f ) );
		//caves and city
		out.add( new Spawn( ClayGolem.class, 14, 17, 0.2f ) );
		out.add( new Spawn( ColdSpirit.class, 16, 19, 0.15f ) );
		out.add( new Spawn( DwarfLich.class, 18, 19, 0.1f ) );
		//halls
		out.add( new Spawn( IceDemon.class, 21, 24, 0.15f ) );
		out.add( new Spawn( ChaosMage.class, 21, 22, 0.2f ) );
		out.add( new Spawn( LostSoul.class, 23, 24, 0.2f ) );
		out.add( new Spawn( DemonGoo.class, 23, 24, 0.1f ) );
		return out;
	}
}

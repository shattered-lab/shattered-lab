/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * MagicLingGoldMobs: the "gold" monsters of Magic Ling Pixel Dungeon (LingASDJ, GPLv3), here plain
 * monsters. The fork's RandMode and its quest kill counter are left out. Not ported: the hermit crabs and
 * the rat variants (the game already has them).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class MagicLingGoldMobs extends ContentPack {

	@Override
	public String id(){
		return "magicling_mobs_gold";
	}

	@Override
	public Image icon(){
		return new Image( GoldSprites.DIR + "royal_guard.png", 0, 0, 16, 16 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		return new ArrayList<>();
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( GnollBlind.class );
		out.add( Mayfly.class );
		out.add( GiantWorm.class );
		out.add( SlimeGreen.class );
		out.add( SlimeAzure.class );
		out.add( BoomSkull.class );
		out.add( Prisoner.class );
		out.add( GnollThrower.class );
		out.add( Drake.class );
		out.add( GoblinShaman.ShamanRegen.class );
		out.add( GoblinShaman.ShamanStrength.class );
		out.add( GoblinShaman.ShamanShield.class );
		out.add( GoblinShaman.ShamanFake.class );
		out.add( TribemanOld.class );
		out.add( GnollTwilight.class );
		out.add( Artillerist.class );
		out.add( RoyalGuard.class );
		out.add( Gorgon.class );
		out.add( DemonLord.class );
		return out;
	}

	@Override
	public ArrayList<Spawn> spawns(){
		ArrayList<Spawn> out = new ArrayList<>();
		//sewers
		out.add( new Spawn( GnollBlind.class, 1, 2, 0.3f ) );
		out.add( new Spawn( Mayfly.class, 2, 4, 0.2f ) );
		out.add( new Spawn( GiantWorm.class, 3, 4, 0.25f ) );
		out.add( new Spawn( SlimeGreen.class, 3, 3, 0.25f ) );
		out.add( new Spawn( SlimeAzure.class, 4, 4, 0.25f ) );
		//prison
		out.add( new Spawn( BoomSkull.class, 7, 8, 0.2f ) );
		out.add( new Spawn( Prisoner.class, 7, 9, 0.25f ) );
		out.add( new Spawn( GnollThrower.class, 7, 9, 0.2f ) );
		//caves
		out.add( new Spawn( Drake.class, 11, 14, 0.1f ) );
		out.add( new Spawn( GoblinShaman.ShamanRegen.class, 12, 14, 0.1f ) );
		out.add( new Spawn( GoblinShaman.ShamanStrength.class, 12, 14, 0.1f ) );
		out.add( new Spawn( GoblinShaman.ShamanShield.class, 12, 14, 0.1f ) );
		out.add( new Spawn( GoblinShaman.ShamanFake.class, 12, 14, 0.05f ) );
		out.add( new Spawn( TribemanOld.class, 13, 14, 0.15f ) );
		out.add( new Spawn( GnollTwilight.class, 13, 14, 0.1f ) );
		//city
		out.add( new Spawn( Artillerist.class, 16, 19, 0.15f ) );
		out.add( new Spawn( RoyalGuard.class, 18, 19, 0.15f ) );
		//halls
		out.add( new Spawn( Gorgon.class, 22, 23, 0.1f ) );
		out.add( new Spawn( DemonLord.class, 23, 24, 0.1f ) );
		return out;
	}
}

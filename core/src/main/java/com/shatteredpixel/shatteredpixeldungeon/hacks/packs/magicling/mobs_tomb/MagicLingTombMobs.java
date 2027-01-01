/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * MagicLingTombMobs: the tomb ("tumulus") monsters of Magic Ling Pixel Dungeon (LingASDJ, GPLv3), here as
 * ordinary monsters of the caves and the city. The fork's tomb mode (its quest book, tomb levels and rooms,
 * the death tower and the lich king) is left out. The fork's tomb floors 11-14 are our caves, its floors
 * 16-19 our city; the monsters it only used in the death tower or as summons spawn rarely in the city.
 * Its items (soul essence, soul calling crystal, talisman, bone knife) are on sheet slot 30.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MagicLingTombMobs extends ContentPack {

	@Override
	public String id(){
		return "magicling_mobs_tomb";
	}

	@Override
	public Image icon(){
		return new Image( TombSprites.DIR + "shard.png", 0, 0, 16, 16 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add( new LibraryCatalog.Section( "sec_souls" ).rowOf( SoulEssence.class, SoulCallingCrystal.class, LifeDeathTalisman.class, BoneKnife.class ) );
		return out;
	}

	@Override
	public List<Recipe> recipes(){
		return Arrays.<Recipe>asList( new SoulCallingCrystal.Recipe() );
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( GraveRat.class );
		out.add( Worm.class );
		out.add( WormWhyHuman.class );
		out.add( Wisp.class );
		out.add( ThiefSoul.class );
		out.add( NecroScout.class );
		out.add( NecroPioneer.class );
		out.add( SkeletonDemon.class );
		out.add( SmallSkeletonDemon.class );
		out.add( NecroGuard.class );
		out.add( NecroArcher.class );
		out.add( NecroAcolyte.class );
		out.add( NecroAcolyte.WispDead.class );
		out.add( HighNecromancer.class );
		out.add( NecroWarlock.class );
		out.add( NecroCavalry.class );
		out.add( Aggregatus.class );
		return out;
	}

	@Override
	public ArrayList<Spawn> spawns(){
		ArrayList<Spawn> out = new ArrayList<>();
		//caves (the fork's tomb floors 11-14)
		out.add( new Spawn( GraveRat.class, 11, 14, 0.15f ) );
		out.add( new Spawn( Worm.class, 11, 14, 0.12f ) );
		out.add( new Spawn( WormWhyHuman.class, 11, 14, 0.03f ) );
		out.add( new Spawn( Wisp.class, 11, 13, 0.12f ) );
		out.add( new Spawn( ThiefSoul.class, 11, 14, 0.1f ) );
		out.add( new Spawn( NecroScout.class, 13, 14, 0.1f ) );
		out.add( new Spawn( NecroPioneer.class, 13, 14, 0.03f ) );
		out.add( new Spawn( SkeletonDemon.class, 12, 14, 0.04f ) );
		//city (the fork's tomb floors 16-19)
		out.add( new Spawn( NecroArcher.class, 16, 19, 0.1f ) );
		out.add( new Spawn( NecroGuard.class, 16, 19, 0.1f ) );
		out.add( new Spawn( NecroAcolyte.class, 16, 19, 0.08f ) );
		//death tower monsters of the fork: rare
		out.add( new Spawn( Aggregatus.class, 17, 19, 0.03f ) );
		out.add( new Spawn( NecroWarlock.class, 17, 19, 0.03f ) );
		out.add( new Spawn( HighNecromancer.class, 18, 19, 0.03f ) );
		out.add( new Spawn( NecroCavalry.class, 18, 19, 0.02f ) );
		return out;
	}
}

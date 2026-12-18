/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * MagicLingRareMobs: the rare variants of Magic Ling Pixel Dungeon (LingASDJ, GPLv3). In the fork each one
 * may take the place of its regular monster in a floor's spawn rotation (1 in 50); here they are Spawns
 * with a parent (PackMobs). The blood fly is a regular, rare monster of the caves, and what the blood fly
 * swarm splits into. Three parents (flower slime, poison spraying flower, frost magic rat) belong to the
 * pack magicling_mobs_normal: their variants only appear when that pack is on and its monster is on the floor.
 * Not ported: DemonFodder and SpawnEvil (tied to the fork's demon spawner room).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal.ColdMagicRat;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal.FlowerSlime;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal.Katydid;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class MagicLingRareMobs extends ContentPack {

	//chance per place of the parent in a rotation: the fork's 1/50, a bit more where the parent is itself a
	//rare pack monster, less for the eye of destruction (it destroys items)
	public static final float VARIANT = 0.03f;
	public static final float VARIANT_OF_PACK_MOB = 0.04f;
	public static final float VARIANT_STRONG = 0.02f;

	@Override
	public String id(){
		return "magicling_mobs_rare";
	}

	@Override
	public Image icon(){
		return new Image( RareSprites.DIR + "rat_ice.png", 0, 0, 16, 16 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		return new ArrayList<>();
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( GiantFlowerSlime.class );
		out.add( NewBornCrab.class );
		out.add( Salamander.class );
		out.add( GuardCapital.class );
		out.add( DM111.class );
		out.add( VeryColdRat.class );
		out.add( RedSwarm.class );
		out.add( BloodsSwarm.class );
		out.add( GhoulPlus.class );
		out.add( WarlockHead.class );
		out.add( DeadEye.class );
		return out;
	}

	@Override
	public ArrayList<Spawn> spawns(){
		ArrayList<Spawn> out = new ArrayList<>();
		//sewers
		out.add( new Spawn( GiantFlowerSlime.class, FlowerSlime.class, 2, 5, VARIANT_OF_PACK_MOB ) );
		out.add( new Spawn( NewBornCrab.class, Crab.class, 3, 5, VARIANT ) );
		out.add( new Spawn( Salamander.class, Katydid.class, 3, 4, VARIANT_OF_PACK_MOB ) );
		//prison
		out.add( new Spawn( GuardCapital.class, Guard.class, 7, 9, VARIANT ) );
		out.add( new Spawn( DM111.class, DM100.class, 7, 9, VARIANT ) );
		//caves
		out.add( new Spawn( VeryColdRat.class, ColdMagicRat.class, 11, 14, VARIANT_OF_PACK_MOB ) );
		out.add( new Spawn( RedSwarm.class, 13, 15, 0.08f ) );
		out.add( new Spawn( BloodsSwarm.class, RedSwarm.class, 13, 15, VARIANT_OF_PACK_MOB ) );
		//city
		out.add( new Spawn( GhoulPlus.class, Ghoul.class, 16, 17, VARIANT ) );
		out.add( new Spawn( WarlockHead.class, Warlock.class, 18, 19, VARIANT ) );
		//halls
		out.add( new Spawn( DeadEye.class, Eye.class, 21, 24, VARIANT_STRONG ) );
		return out;
	}
}

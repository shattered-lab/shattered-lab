/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * MagicLingNormalMobs: the regular monsters of Magic Ling Pixel Dungeon (LingASDJ, GPLv3) that the game
 * lacks. The fork's quest hooks (red dragon, kill counters), challenge branches and fork potions are left out.
 * Not ported: NewBlackHost (needs the fork's curse flame blob), ShieldHuntsman (fork-only helpers).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class MagicLingNormalMobs extends ContentPack {

	@Override
	public String id(){
		return "magicling_mobs_normal";
	}

	@Override
	public Image icon(){
		return new Image( NormalSprites.DIR + "icegolem.png", 0, 0, 16, 16 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		return new ArrayList<>();
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( FlowerSlime.class );
		out.add( Katydid.class );
		out.add( ClearElemental.class );
		out.add( SlimeRed.class );
		out.add( SlimeOrange.class );
		out.add( GnollShiled.class );
		out.add( SkullShaman.class );
		out.add( ColdMagicRat.class );
		out.add( FireGhost.class );
		out.add( MolotovHuntsman.class );
		out.add( BruteBot.class );
		out.add( IceGolem.class );
		out.add( FireScorpio.class );
		out.add( IceScorpio.class );
		return out;
	}

	@Override
	public ArrayList<Spawn> spawns(){
		ArrayList<Spawn> out = new ArrayList<>();
		//sewers
		out.add( new Spawn( FlowerSlime.class, 2, 5, 0.2f ) );
		out.add( new Spawn( Katydid.class, 3, 4, 0.2f ) );
		out.add( new Spawn( ClearElemental.class, 3, 4, 0.15f ) );
		out.add( new Spawn( SlimeRed.class, 4, 4, 0.2f ) );
		out.add( new Spawn( SlimeOrange.class, 4, 4, 0.2f ) );
		//prison
		out.add( new Spawn( GnollShiled.class, 7, 9, 0.08f ) );
		out.add( new Spawn( SkullShaman.class, 8, 9, 0.08f ) );
		//caves
		out.add( new Spawn( ColdMagicRat.class, 11, 14, 0.15f ) );
		out.add( new Spawn( FireGhost.class, 12, 14, 0.15f ) );
		//city
		out.add( new Spawn( MolotovHuntsman.class, 16, 18, 0.1f ) );
		out.add( new Spawn( FireGhost.class, 16, 18, 0.1f ) );
		out.add( new Spawn( BruteBot.class, 18, 19, 0.1f ) );
		out.add( new Spawn( IceGolem.class, 18, 19, 0.1f ) );
		//halls
		out.add( new Spawn( FireScorpio.class, 21, 24, 0.08f ) );
		out.add( new Spawn( IceScorpio.class, 21, 24, 0.08f ) );
		return out;
	}
}

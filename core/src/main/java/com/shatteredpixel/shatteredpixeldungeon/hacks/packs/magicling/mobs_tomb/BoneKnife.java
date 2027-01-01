/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * BoneKnife: the knife the undead pathfinder leaves, from Magic Ling Pixel Dungeon by LingASDJ (GPLv3). Twice as
 * accurate, needs 16 strength, and lasts 5 throws, one more for each level. It makes its target bleed and limp.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.watabou.utils.Random;

public class BoneKnife extends MissileWeapon {

	{
		image = TombSheet.BONE_KNIFE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.2f;
		tier = 2;
		ACC = 2f;
	}

	@Override
	public int STRReq( int lvl ){ return 16; }

	//the fork rolls 4 to 8 at any level
	@Override
	public int min( int lvl ){ return 4; }

	@Override
	public int max( int lvl ){ return 8; }

	@Override
	public float durabilityPerUse( int level ){
		return MAX_DURABILITY / Math.max( 1, 5 + level );
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ){
		int lvl = Math.max( 0, level() );
		Buff.affect( defender, Bleeding.class ).set( Random.NormalIntRange( 8, 20 ) + Random.Int( lvl * 6 + 1 ) );
		Buff.affect( defender, Cripple.class, 4 + lvl / 2 );
		return super.proc( attacker, defender, damage );
	}
}

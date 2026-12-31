/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The picture of a shot of the Medical Officer's soldiers and buildings. MissileSprite flies it without
 * spinning, at the speed the fork gave it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundle;

public class MedicShot extends Item {

	private float speed = 1f;

	public MedicShot(){
	}

	public MedicShot( int image, float speed ){
		this.image = image;
		this.speed = speed;
	}

	//a guest in a co-op game gets the shot from a bundle
	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( "picture", image );
		bundle.put( "speed", speed );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		image = bundle.getInt( "picture" );
		speed = bundle.getFloat( "speed" );
	}

	//how much faster than a thrown item the shot flies (MissileFlight)
	public float flightSpeed(){
		return speed;
	}
}

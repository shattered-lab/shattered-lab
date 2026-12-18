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

public class MedicShot extends Item {

	private float speed = 1f;

	public MedicShot(){
	}

	public MedicShot( int image, float speed ){
		this.image = image;
		this.speed = speed;
	}

	//how much faster than a thrown item the shot flies (read by MissileSprite)
	public float flightSpeed(){
		return speed;
	}
}

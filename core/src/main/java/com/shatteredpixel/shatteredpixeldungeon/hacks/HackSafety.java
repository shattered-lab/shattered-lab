/*
 * Shattered Lab
 * Guards for values that only go wild at absurd item levels made in the workshop.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks;

public class HackSafety {

	//Artifacts, wands and weapons turn partialCharge into charges one at a time
	//(while (partialCharge >= 1) { partialCharge--; charge++; }). At absurd levels or with a huge ring
	//of energy partialCharge became huge or Infinity, and Infinity - 1 is still Infinity: the turn never
	//ended (Crashlytics, 1.2: ethereal chains, "timeout waiting for actor thread").
	//The normal game never holds more than a few, so 100 changes nothing there. NaN would stop charging for good.
	public static final float MAX_PARTIAL = 100f;

	//-Infinity (a negative charge rate times a huge ring) would stop charging for good, so cap that side too
	public static float partial( float value ){
		if (value != value) return 0f;
		return Math.max( -MAX_PARTIAL, Math.min( value, MAX_PARTIAL ) );
	}
}

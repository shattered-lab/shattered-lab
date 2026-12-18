/*
 * Shattered Lab, shared code of the Sprouted packs.
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c.
 *
 * Sprouted reads the device clock (Dungeon.getMonth, Dungeon.checkNight): Goo drops an egg in October, a
 * blue dragon hatches from one freeze in December, and so on. Months are java.util.Calendar months, 0 for
 * January. Night is 20:00 to 06:59 (Dungeon.checkNight: the key levels' night rewards). Tests set testMonth
 * and testNight instead of waiting for the right time.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted;

import java.util.Calendar;

public class SproutedClock {

	public static final int OCTOBER = Calendar.OCTOBER;
	public static final int DECEMBER = Calendar.DECEMBER;

	//-1: the device clock
	public static int testMonth = -1;

	public static int month(){
		if (testMonth >= 0) return testMonth;
		return Calendar.getInstance().get(Calendar.MONTH);
	}

	//-1: the device clock, 0: day, 1: night
	public static int testNight = -1;

	public static boolean night(){
		if (testNight >= 0) return testNight == 1;
		int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
		return hour > 19 || hour < 7;
	}
}

/*
 * Shattered Lab: buff icons of packs. A pack registers a range of icon numbers with its own two sheets (cells of 7x7
 * and 16x16 pixels in one row), so that packs made at the same time don't all have to draw into one picture.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public final class PackBuffIcons {

	private PackBuffIcons(){}

	private static final ArrayList<PackBuffIcons.Sheet> sheets = new ArrayList<>();

	private static class Sheet {
		int first, count;
		String small, large;
	}

	/** Returns first, the number of the first icon; the numbers of all packs must not overlap. */
	public static synchronized int register( int first, int count, String small, String large ){
		if (first < 1000) throw new IllegalArgumentException( "buff icons of packs start at 1000" );
		Sheet s = new Sheet();
		s.first = first;
		s.count = count;
		s.small = small;
		s.large = large;
		sheets.add( s );
		return first;
	}

	/** BuffIcon.refresh: false if the icon is one of the game's own sheets. */
	public static synchronized boolean show( Image img, int icon, boolean large ){
		if (icon < 1000 || icon == BuffIndicator.NONE) return false;
		for (Sheet s : sheets){
			if (icon < s.first || icon >= s.first + s.count) continue;
			int size = large ? 16 : 7;
			img.texture( large ? s.large : s.small );
			img.frame( (icon - s.first) * size, 0, size, size );
			return true;
		}
		return false;
	}
}

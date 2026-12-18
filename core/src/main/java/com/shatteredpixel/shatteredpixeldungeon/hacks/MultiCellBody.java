// SPDX-License-Identifier: GPL-3.0-or-later
// Adapted from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

/** One actor, one position and health pool, with additional collision cells. */
public interface MultiCellBody {

	int[] occupied(Level level);

	default boolean visible(Level level, boolean[] fov){
		if (fov == null) return false;
		for(int p:occupied(level)) if(p>=0 && p<fov.length && fov[p]) return true;
		return false;
	}
	default boolean occupies(Level level, int cell){
		if (level == null) return false;
		for(int p:occupied(level)) if(p==cell)return true;
		return false;
	}
	static boolean at(Char c, Level l, int cell){
		return c instanceof MultiCellBody && ((MultiCellBody)c).occupies(l,cell);
	}
	static boolean visible(Char c, Level l, boolean[] fov){
		return c instanceof MultiCellBody && ((MultiCellBody)c).visible(l,fov);
	}
	static void block(Char mover, Char c, Level l, boolean[] vis, boolean[] passable){
		if(c == mover || !(c instanceof MultiCellBody))return;
		MultiCellBody b=(MultiCellBody)c;
		if(b.visible(l,vis))for(int p:b.occupied(l))if(p>=0&&p<passable.length)passable[p]=false;
	}
	static boolean canReach(Char attacker, Char enemy, KindOfWeapon weapon){
		if(!(enemy instanceof MultiCellBody))return false;
		Level l=Dungeon.level;
		for(int p:((MultiCellBody)enemy).occupied(l)){
			if(l.adjacent(attacker.pos,p)||(weapon!=null&&weapon.canReach(attacker,p)))return true;
		}
		return false;
	}
	static int aim(Char from, Char to, Level l){
		if(!(to instanceof MultiCellBody))return to.pos;
		int best=to.pos,dist=l.distance(from.pos,best);
		for(int p:((MultiCellBody)to).occupied(l)){
			int d=l.distance(from.pos,p);
			if(d<dist){best=p;dist=d;}
		}
		return best;
	}
}

/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/HermitCrab.java): the hermit crabs of the Crab King's lair, Lab's shell crab (Warped's port
 * of the same crab) with the lair's part. While the lightning shell lives, a hit for more than a quarter of
 * the crab's health that is not lightning goes into the shell's charge and only 1 gets through. Each drops a
 * golden skeleton key.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.ShellCrab;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class LairHermitCrab extends ShellCrab {

	//whether a damage source is lightning: the bolts of DM-100 and its kind, and what Property.ELECTRIC resists
	public static boolean lightning( Object src ) {
		if (src == null) return false;
		if (src instanceof DM100.LightningBolt) return true;
		for (Class c : Char.Property.ELECTRIC.resistances()) {
			if (c.isInstance( src )) return true;
		}
		return false;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (dmg > HT / 4 && !lightning( src )) {
			Shell shell = Shell.find();
			if (shell != null) {
				shell.charge += dmg;
				GLog.n( Messages.get( LairHermitCrab.class, "absorb" ) );
				GLog.n( Messages.get( LairHermitCrab.class, "charge", dmg ) );
				dmg = 1;
			}
		}
		super.damage( dmg, src );
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		Dungeon.level.drop( new GoldenSkeletonKey(), pos ).sprite.drop();
	}
}

/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/OrbOfZot.java): the Orb of Zot, which the last Shadow Yog drops. ACTIVATE & THROW: where it lands it
 * springs to life as a turret (OrbOfZotMob), next to a creature it hits; thrown the plain way, or into a
 * chasm, it is only an orb. The turret gives it back when it breaks.
 * Port notes: the fork's BREAK OPEN gave a way to its town, which is not ported, so the action is gone; a turret
 * is never put on a creature's cell (the fork could, when no cell around was free); the fork's badge for the
 * first orb is not ported.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class OrbOfZot extends Item {

	public static final String AC_ACTIVATE = "ACTIVATE";

	{
		image = BossSheet.ORB_OF_ZOT;
		defaultAction = AC_ACTIVATE;
		stackable = false;
		unique = true;
	}

	//whether the throw under way is ACTIVATE & THROW (the fork's static flag)
	private static boolean activate = false;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_ACTIVATE );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_ACTIVATE )) {
			activate = true;
			action = AC_THROW;
		} else {
			activate = false;
		}
		super.execute( hero, action );
	}

	@Override
	protected void onThrow( int cell ) {
		boolean active = activate;
		activate = false;

		if (active && Actor.findChar( cell ) != null) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8) {
				int c = cell + i;
				if (Dungeon.level.passable[c] && Actor.findChar( c ) == null) candidates.add( c );
			}
			if (candidates.isEmpty()) {
				super.onThrow( cell );
				return;
			}
			int newCell = Random.element( candidates );
			if (!Dungeon.level.pit[newCell]) {
				OrbOfZotMob.spawnAt( newCell );
			} else {
				super.onThrow( newCell );
			}
		} else if (active && !Dungeon.level.pit[cell]) {
			OrbOfZotMob.spawnAt( cell );
		} else {
			super.onThrow( cell );
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}

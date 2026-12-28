/*
 * Shattered Lab, content pack "Antiworld: Barber Catacombs".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BarberMemory: how many times the player has met the Barber, over all runs (the fork's BarberMemory), kept in a
 * file of its own. Each run counts once: the first meeting in a run adds one and the run keeps its group of lines
 * (a hidden mark on the hero), so meeting him again in the same run (another try in the boss arenas) does not
 * count. A Barber summoned from the bestiary only reads the count.
 * Changes from the fork: the run's group is kept on the hero instead of the fork's run events.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;

public final class BarberMemory {

	public static final String FILE = "antiworld-barber-memory.dat";
	private static final String ENCOUNTERS = "encounters";

	private BarberMemory(){}

	//the run's group of lines, on the hero; no icon
	public static class Met extends Buff {

		public int group;

		{
			type = buffType.NEUTRAL;
			revivePersists = true;
		}

		private static final String GROUP = "group";

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle( bundle );
			bundle.put( GROUP, group );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle( bundle );
			group = bundle.getInt( GROUP );
		}
	}

	private static Met met(){
		return Party.keeper() == null ? null : Party.keeper().buff( Met.class );
	}

	private static void rememberGroup( int n ){
		if (Party.keeper() == null) return;
		Buff.affect( Party.keeper(), Met.class ).group = BarberRules.group( n );
	}

	//the meetings so far, from the file
	public static int count(){
		try {
			if (FileUtils.fileExists( FILE )) return Math.max( 0, FileUtils.bundleFromFile( FILE ).getInt( ENCOUNTERS ) );
		} catch (IOException | RuntimeException e){
			Game.reportException( e );
		}
		return 0;
	}

	//a meeting on the Barber's floor: the number of this meeting
	public static synchronized int encounter(){
		//a second meeting in the same run is not a new one
		Met m = met();
		if (m != null) return m.group == 1 ? 1 : m.group == 2 ? 2 : 6;
		int count = 0;
		try {
			if (FileUtils.fileExists( FILE )) count = FileUtils.bundleFromFile( FILE ).getInt( ENCOUNTERS );
			count = Math.max( 0, count );
			int next = count == Integer.MAX_VALUE ? count : count + 1;
			Bundle b = new Bundle();
			b.put( ENCOUNTERS, next );
			FileUtils.bundleToFile( FILE, b );
			rememberGroup( next );
			return next;
		} catch (IOException | RuntimeException e){
			Game.reportException( e );
			int next = count == Integer.MAX_VALUE ? count : Math.max( 1, count + 1 );
			rememberGroup( next );
			return next;
		}
	}

	//a Barber away from his floor (the bestiary): the meetings so far, at least one, and nothing is counted
	public static int peek(){
		Met m = met();
		if (m != null) return m.group == 1 ? 1 : m.group == 2 ? 2 : 6;
		return Math.max( 1, count() );
	}
}

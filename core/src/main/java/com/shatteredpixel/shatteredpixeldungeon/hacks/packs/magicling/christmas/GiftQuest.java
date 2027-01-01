/*
 * Shattered Lab, content pack "Magic Ling: Christmas".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * GiftQuest: how far the search for the runaway gift is. It hides on a random floor from 1 to 4 and appears there as
 * soon as the party comes, also on a floor that was visited before. Kept by the party's keeper.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class GiftQuest extends Buff {

	{ revivePersists = true; }

	private int floor;
	private boolean spawned, opened, rewarded;

	public static GiftQuest get(){
		return Party.keeper() == null ? null : Party.keeper().buff( GiftQuest.class );
	}

	public static GiftQuest start(){
		GiftQuest q = get();
		if (q != null) return q;
		q = Buff.affect( Party.keeper(), GiftQuest.class );
		q.floor = Random.IntRange( 1, 4 );
		return q;
	}

	public boolean accepted(){ return floor > 0; }
	public boolean rewarded(){ return rewarded; }
	public boolean opened(){ return opened; }
	public int floor(){ return floor; }
	void open(){ opened = true; }
	void finish(){ rewarded = true; }

	@Override
	public boolean act(){
		if (!spawned && !rewarded && Dungeon.branch == 0 && Dungeon.depth == floor) spawn( Dungeon.level );
		spend( TICK );
		return true;
	}

	private void spawn( Level l ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < l.length(); c++){
			if (l.passable[c] && !l.avoid[c] && !l.solid[c] && !l.heroFOV[c] && c != l.entrance() && c != l.exit()
					&& Actor.findChar( c ) == null && l.traps.get( c ) == null && l.plants.get( c ) == null) cells.add( c );
		}
		if (cells.isEmpty()) return;
		spawned = true;
		ChrisGift gift = new ChrisGift();
		gift.pos = Random.element( cells );
		GameScene.add( gift );
	}

	@Override public int icon(){ return BuffIndicator.NONE; }

	private static final String FLOOR = "floor", SPAWNED = "spawned", OPENED = "opened", REWARDED = "rewarded";

	@Override
	public void storeInBundle( Bundle b ){
		super.storeInBundle( b );
		b.put( FLOOR, floor );
		b.put( SPAWNED, spawned );
		b.put( OPENED, opened );
		b.put( REWARDED, rewarded );
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		super.restoreFromBundle( b );
		floor = b.getInt( FLOOR );
		spawned = b.getBoolean( SPAWNED );
		opened = b.getBoolean( OPENED );
		rewarded = b.getBoolean( REWARDED );
	}
}

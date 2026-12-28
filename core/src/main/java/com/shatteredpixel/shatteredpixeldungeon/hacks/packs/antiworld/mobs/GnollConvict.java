/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnollConvict (HardMobs.GnollConvict and LinkedMobAPI): three convicts chained together. The first of
 * the chain acts for all three: every one next to the hero attacks, otherwise the leader steps and the
 * others follow into the cells in front of them. A mortal wound does not kill a convict: the whole
 * chain gets one last berserk turn (half again as much damage), then all three die.
 * The chain is saved as an id and slots, with no references between the members.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class GnollConvict extends HardMob {

	//the chain id (the leader's actor id, 0 while alone), the place in the chain and the member in front
	public int chain, slot, previousId;
	public boolean lastTurn, finishing;
	//the chain was formed, or tried to form, once
	public boolean grouped;

	{
		spriteClass = AntiMobSprites.GnollConvict.class;
		stats( 10, 2, 5, 12, 5, 1, 2, 12 );
	}

	@Override
	public float spawningWeight(){
		return 1f / 3f;
	}

	@Override
	protected boolean act(){
		//a convict that is no longer an enemy (corrupted, enthralled) leaves the chain and acts as a normal monster
		if (alignment != Alignment.ENEMY) return super.act();

		//a convict that came alone (a respawn or a summon) brings its two chain mates
		if (!grouped){
			grouped = true;
			complete( Dungeon.level, this, true );
		}

		ArrayList<GnollConvict> group = members( this );
		if (group.isEmpty() || group.get( 0 ) != this){
			spend( TICK );
			return true;
		}

		if (lastTurn){
			//one final group action; then all members die, once, with ordinary loot
			for (GnollConvict g : group){
				if (g.paralysed == 0 && g.isAlive() && Dungeon.hero().isAlive() && Dungeon.level.adjacent( g.pos, Dungeon.hero().pos )){
					g.attack( Dungeon.hero(), 1.5f, 0, 1f );
				}
			}
			for (GnollConvict g : group){
				g.finishing = true;
				g.HP = 0;
				g.die( this );
			}
			spend( TICK );
			return true;
		}

		if (paralysed > 0){
			spend( TICK );
			return true;
		}

		boolean attack = false;
		if (Dungeon.hero().isAlive() && Dungeon.hero().invisible <= 0){
			for (GnollConvict g : group){
				if (g.paralysed == 0 && Dungeon.level.adjacent( g.pos, Dungeon.hero().pos ) && Dungeon.hero().isAlive()
						&& !g.isCharmedBy( Dungeon.hero() )){
					g.attack( Dungeon.hero() );
					attack = true;
				}
			}
		}
		if (attack){
			spend( TICK );
			return true;
		}

		//shift the ordered chain through the leader's previous cells; never stretch it across obstacles
		boolean mobile = true;
		for (GnollConvict g : group) if (g.rooted || g.paralysed > 0) mobile = false;
		int old = pos;
		int[] prev = new int[group.size()];
		for (int i = 0; i < group.size(); i++) prev[i] = group.get( i ).pos;
		if (mobile){
			if (seesHero()) getCloser( Dungeon.hero().pos );
			else return chainWander( group, prev );
		}
		if (pos != old) follow( group, prev );
		spend( TICK );
		return pos != old ? moveSprite( old, pos ) : true;
	}

	private boolean chainWander( ArrayList<GnollConvict> group, int[] prev ){
		ArrayList<Integer> choices = new ArrayList<>();
		for (int o : PathFinder.NEIGHBOURS8) if (free( Dungeon.level, pos + o, true )) choices.add( pos + o );
		if (!choices.isEmpty()) move( Random.element( choices ) );
		if (pos != prev[0]) follow( group, prev );
		spend( TICK );
		return pos != prev[0] ? moveSprite( prev[0], pos ) : true;
	}

	private static void follow( ArrayList<GnollConvict> group, int[] prev ){
		for (int i = 1; i < group.size(); i++){
			GnollConvict g = group.get( i );
			int dest = prev[i - 1];
			if (Actor.findChar( dest ) == null && Dungeon.level.passable[dest]){
				g.move( dest, false );
				if (g.sprite != null) g.sprite.place( g.pos );
			}
		}
	}

	@Override
	public void die( Object cause ){
		if (finishing || alignment != Alignment.ENEMY){
			super.die( cause );
			return;
		}
		HP = 1;
		berserk( this );
	}

	@Override
	public void rollToDropLoot(){
		if (Random.Float() < .01f) drop( Generator.randomArtifact() );
	}

	//------------------------------------------------------------ the chain (LinkedMobAPI)

	//the living members of m's chain that are still enemies, in chain order
	public static ArrayList<GnollConvict> members( GnollConvict m ){
		ArrayList<GnollConvict> out = new ArrayList<>();
		if (m.chain == 0){
			out.add( m );
			return out;
		}
		for (Mob candidate : Dungeon.level.mobs){
			if (candidate instanceof GnollConvict && ((GnollConvict) candidate).chain == m.chain
					&& candidate.isAlive() && candidate.alignment == Alignment.ENEMY){
				out.add( (GnollConvict) candidate );
			}
		}
		Collections.sort( out, new Comparator<GnollConvict>(){
			@Override
			public int compare( GnollConvict a, GnollConvict b ){
				return Integer.compare( a.slot, b.slot );
			}
		} );
		return out;
	}

	//adds the two other members on two adjoining free cells, if there are such cells. live: the level is the
	//current one (the members join the scene), otherwise it is being generated
	public static boolean complete( Level l, GnollConvict leader, boolean live ){
		if (leader.chain != 0) return true;
		for (int o : PathFinder.NEIGHBOURS8){
			int b = leader.pos + o;
			if (!free( l, b, live )) continue;
			for (int t : PathFinder.NEIGHBOURS8){
				int c = b + t;
				if (c == leader.pos || !free( l, c, live )) continue;
				leader.chain = leader.id();
				leader.slot = 0;
				leader.grouped = true;
				GnollConvict mid = new GnollConvict(), tail = new GnollConvict();
				mid.chain = tail.chain = leader.chain;
				mid.slot = 1;
				tail.slot = 2;
				mid.previousId = leader.id();
				tail.previousId = mid.id();
				mid.grouped = tail.grouped = true;
				add( l, mid, b, live );
				add( l, tail, c, live );
				return true;
			}
		}
		return false;
	}

	private static void add( Level l, Mob mob, int cell, boolean live ){
		mob.pos = cell;
		if (live) GameScene.add( mob );
		else l.mobs.add( mob );
	}

	//a mortal wound: every member gets its last turn
	public static void berserk( GnollConvict m ){
		for (GnollConvict g : members( m )){
			g.HP = Math.max( 1, g.HP );
			g.lastTurn = true;
		}
	}

	private static final String CHAIN = "chain";
	private static final String SLOT = "slot";
	private static final String PREVIOUS = "previous_id";
	private static final String LAST_TURN = "last_turn";
	private static final String GROUPED = "grouped";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( CHAIN, chain );
		bundle.put( SLOT, slot );
		bundle.put( PREVIOUS, previousId );
		bundle.put( LAST_TURN, lastTurn );
		bundle.put( GROUPED, grouped );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		chain = bundle.getInt( CHAIN );
		slot = bundle.getInt( SLOT );
		previousId = bundle.getInt( PREVIOUS );
		lastTurn = bundle.getBoolean( LAST_TURN );
		grouped = bundle.getBoolean( GROUPED );
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * TombMob: the shared base of the tomb monsters of Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 *
 * The fork marks these monsters with two new Char.Property flags, NECRO and TUMULUS. They are not added to
 * the game's enum here: the Necro interface below stands in for NECRO (the necro warlock's wicked bone uses
 * it), and TUMULUS only named the bestiary group in the fork, so it is left out.
 * The fork's DeadTower room (it weakened NECRO monsters near it) is not ported.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public abstract class TombMob extends Mob {

	//a NECRO creature of the fork
	public interface Necro {}

	public static boolean isNecro( Char ch ){
		return ch instanceof Necro;
	}

	//---- legion: some soldiers bring a comrade when they first act

	//set once the comrades came, and on a comrade itself (comrades bring no comrades)
	protected boolean legionDone = false;

	private static final String LEGION = "legion_done";

	//puts one new monster of each class on a free cell next to this one. As in the fork, they come asleep,
	//as any new monster, and take no ally or champion buff from the one that called them
	protected void callLegion( Class<? extends TombMob>... kinds ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8){
			int c = pos + n;
			if (Dungeon.level.passable[c] && Actor.findChar( c ) == null) cells.add( c );
		}
		for (Class<? extends TombMob> k : kinds){
			if (cells.isEmpty()) return;
			int c = Random.element( cells );
			cells.remove( (Integer)c );
			TombMob m = Reflection.newInstance( k );
			if (m == null) continue;
			m.legionDone = true;
			m.pos = c;
			GameScene.add( m );
			Dungeon.level.occupyCell( m );
		}
	}

	//---- minions: monsters a summoner (or a splitting bone fiend) keeps track of

	public static class Minion extends Buff {

		public int owner = -1;
		//a bound minion dies with its owner
		public boolean bound = true;

		private static final String OWNER = "owner";
		private static final String BOUND = "bound";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( OWNER, owner );
			bundle.put( BOUND, bound );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			owner = bundle.getInt( OWNER );
			bound = bundle.getBoolean( BOUND );
		}
	}

	//makes m a minion of this monster: on its side, a champion if this one is one. As in the fork, a minion
	//is an ordinary monster otherwise: experience, loot and comrades of its own
	protected void bind( Mob m, boolean bound ){
		Minion b = Buff.affect( m, Minion.class );
		b.owner = id();
		b.bound = bound;
		for (Buff a : buffs( AllyBuff.class )) Buff.affect( m, a.getClass() );
		for (Buff c : buffs( ChampionEnemy.class )) Buff.affect( m, c.getClass() );
	}

	//the live minions of this monster that are still on its side
	public ArrayList<Mob> minions(){
		ArrayList<Mob> out = new ArrayList<>();
		if (Dungeon.level == null) return out;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			Minion b = m.buff( Minion.class );
			if (b != null && b.owner == id() && m.isAlive() && m.alignment == alignment) out.add( m );
		}
		return out;
	}

	protected void killMinions(){
		for (Mob m : minions()){
			Minion b = m.buff( Minion.class );
			if (b != null && b.bound) m.die( null );
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEGION, legionDone );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		legionDone = bundle.getBoolean( LEGION );
	}
}

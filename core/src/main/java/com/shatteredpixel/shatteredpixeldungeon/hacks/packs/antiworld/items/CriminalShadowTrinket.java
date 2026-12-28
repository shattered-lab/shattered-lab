/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Criminal's shadow: while carried, an immortal shadow appears on each floor, far from the hero. It moves
 * slowly and hunts the hero and every other creature. Upgrades raise its damage.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class CriminalShadowTrinket extends AntiTrinket {

	{
		image = AntiSheet.CRIMINAL_SHADOW;
	}

	public static int carriedLevel(){
		return carried( CriminalShadowTrinket.class );
	}

	public static int minDamage( int level ){
		return 2 * (1 + Math.max( 0, Math.min( 3, level ) ));
	}

	@Override
	public String statsDesc(){
		int min = minDamage( buffedLvl() );
		return Messages.get( this, "stats_desc", min, min * 2 );
	}

	//TenguItems.onArrival / onHeroTurn: one shadow per floor while the trinket is carried, on the free
	//cell farthest from the hero; not in the Library (depth 0) and not below depth 25
	public static void check(){
		Level level = Dungeon.level;
		if (level == null || Dungeon.hero() == null || carriedLevel() < 0 || Dungeon.depth < 1 || Dungeon.depth > 25) return;
		for (Mob mob : level.mobs) if (mob instanceof CriminalShadow) return;
		int heroCell = Dungeon.hero().pos, best = -1, distance = -1;
		for (int cell = 0; cell < level.length(); cell++){
			if (cell == heroCell || !level.insideMap( cell ) || !level.passable[cell] || level.solid[cell]
					|| level.pit[cell] || level.traps.get( cell ) != null || level.heaps.get( cell ) != null
					|| level.map[cell] == Terrain.DOOR || level.map[cell] == Terrain.OPEN_DOOR
					|| com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( cell ) != null) continue;
			int d = Integer.MAX_VALUE;
			for (com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h : Party.heroes) d = Math.min( d, level.distance( h.pos, cell ) );
			if (d > distance){
				best = cell;
				distance = d;
			}
		}
		if (best >= 0){
			CriminalShadow shadow = new CriminalShadow();
			shadow.pos = best;
			GameScene.add( shadow );
		}
	}
}

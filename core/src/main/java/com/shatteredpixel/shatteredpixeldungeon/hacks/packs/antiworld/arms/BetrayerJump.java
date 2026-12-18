/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Leaping, from the extract of leaping: for 30 turns the hero moves in jumps of two cells (straight or
 * diagonal, over anything but a wall) and cannot step to a neighbouring cell. Hero.getCloser asks next()
 * for the step (a //SHD line); the route is a search over legal jumps through known cells that keeps off
 * visible hazards (fire, harmful gas, dangerous plants, lit bombs).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.GooWarn;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Noisemaker;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.RegrowthBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.WoollyBomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

import java.util.ArrayDeque;
import java.util.Arrays;

public class BetrayerJump extends FlavourBuff {

	public static final float DURATION = 30f;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	@Override
	public int icon(){
		return BuffIndicator.LEVITATION;
	}

	@Override
	public float iconFadePercent(){
		return Math.max( 0, (DURATION - visualcooldown()) / DURATION );
	}

	@Override
	public String desc(){
		return Messages.get( this, "desc", dispTurns() );
	}

	//Hero.getCloser: whether the hero leaps instead of walking
	public static boolean on( Hero h ){
		return h.buff( BetrayerJump.class ) != null && AntiworldArms.on();
	}

	//Hero.getCloser: the next jump towards the target, or -1
	public static int next( Hero h, int target ){
		HeroAction a = h.curAction;
		boolean approach = a instanceof HeroAction.Attack || a instanceof HeroAction.Interact || a instanceof HeroAction.Unlock
				|| a instanceof HeroAction.Mine || a instanceof HeroAction.Alchemy || a instanceof HeroAction.OpenChest;
		return nextJump( h, target, approach );
	}

	//a landing is two cells away in a straight or diagonal line; the middle cell must not be a wall
	public static boolean validJump( Hero hero, int from, int to ){
		Level level = Dungeon.level;
		if (!level.insideMap( to ) || !level.passable[to] || level.pit[to] || (Actor.findChar( to ) != null && Actor.findChar( to ) != hero)) return false;
		int w = level.width(), dx = to % w - from % w, dy = to / w - from / w;
		if (Math.max( Math.abs( dx ), Math.abs( dy ) ) != 2 || dx % 2 != 0 || dy % 2 != 0) return false;
		int middle = from + dx / 2 + (dy / 2) * w;
		return level.insideMap( middle ) && !level.solid[middle];
	}

	//a search over the graph of legal jumps, not a walking path stretched to two cells
	public static int nextJump( Hero hero, int goal, boolean approach ){
		Level l = Dungeon.level;
		int origin = hero.pos;
		if (goal == origin || (!approach && l.adjacent( origin, goal ))) return -1;
		if (validJump( hero, origin, goal )) return goal;
		boolean[] danger = hazards( hero );
		int[] first = new int[l.length()];
		Arrays.fill( first, -1 );
		first[origin] = origin;
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		queue.add( origin );
		while (!queue.isEmpty()){
			int p = queue.removeFirst();
			if (p != origin && (p == goal || (approach && l.adjacent( p, goal )))) return first[p];
			for (int dy = -2; dy <= 2; dy += 2){
				for (int dx = -2; dx <= 2; dx += 2){
					if (dx == 0 && dy == 0) continue;
					int x = p % l.width() + dx, y = p / l.width() + dy;
					if (x < 0 || x >= l.width() || y < 0 || y >= l.height()) continue;
					int q = x + y * l.width();
					if (first[q] != -1 || danger[q] || !validJump( hero, p, q )) continue;
					if (!(l.visited[q] || l.mapped[q] || hero.fieldOfView[q])) continue;
					first[q] = p == origin ? q : first[p];
					queue.addLast( q );
				}
			}
		}
		return -1;
	}

	//visible dangers the jumps keep off (the fork's SafePathing, for the game's own hazards)
	static boolean[] hazards( Hero hero ){
		Level level = Dungeon.level;
		boolean[] out = new boolean[level.length()];
		for (int p = 0; p < level.length(); p++){
			if (!hero.flying && sees( hero, p ) && dangerousPlant( hero, level.plants.get( p ) )) out[p] = true;
		}
		for (Blob blob : level.blobs.values()){
			if (blob.cur == null || blob.volume <= 0 || !dangerousBlob( hero, blob )) continue;
			for (int p = 0; p < blob.cur.length && p < out.length; p++){
				if (blob.cur[p] > 0 && (p == hero.pos || sees( hero, p ))) out[p] = true;
			}
		}
		for (Heap heap : level.heaps.valueList()){
			if (!sees( hero, heap.pos )) continue;
			for (Item item : heap.items){
				if (!(item instanceof Bomb)) continue;
				Bomb bomb = (Bomb) item;
				if (bomb.fuse != null && !(bomb instanceof Noisemaker) && !(bomb instanceof SmokeBomb)
						&& !(bomb instanceof RegrowthBomb) && !(bomb instanceof WoollyBomb)){
					//a conservative radius: do not count on a wall surviving the blast
					int x0 = heap.pos % level.width(), y0 = heap.pos / level.width();
					for (int dy = -2; dy <= 2; dy++){
						for (int dx = -2; dx <= 2; dx++){
							int x = x0 + dx, y = y0 + dy;
							if (x >= 0 && y >= 0 && x < level.width() && y < level.height()) out[x + y * level.width()] = true;
						}
					}
				}
			}
		}
		return out;
	}

	private static boolean sees( Hero hero, int cell ){
		return cell >= 0 && cell < hero.fieldOfView.length && hero.fieldOfView[cell];
	}

	private static boolean dangerousPlant( Hero hero, Plant plant ){
		if (plant == null) return false;
		boolean warden = hero.subClass == HeroSubClass.WARDEN;
		if (plant instanceof Firebloom) return !hero.isImmune( Fire.class ) && !hero.isImmune( Burning.class );
		if (plant instanceof Sorrowmoss) return !hero.isImmune( Poison.class );
		if (plant instanceof Rotberry) return !warden && !hero.isImmune( ToxicGas.class );
		if (plant instanceof Icecap) return !warden && coldDanger( hero );
		if (plant instanceof Stormvine) return !warden && !hero.isImmune( Vertigo.class );
		if (plant instanceof Blindweed) return !warden && (!hero.isImmune( Blindness.class ) || !hero.isImmune( Cripple.class ));
		return false;
	}

	private static boolean dangerousBlob( Hero hero, Blob blob ){
		if (blob instanceof GooWarn) return true;
		if (blob instanceof Fire || blob instanceof Inferno) return !hero.isImmune( Fire.class ) && !hero.isImmune( Burning.class );
		if (blob instanceof Freezing || blob instanceof Blizzard) return coldDanger( hero );
		if (blob instanceof Web) return !hero.flying && !hero.isImmune( Roots.class );
		if (blob instanceof PainCloud) return !hero.isImmune( blob.getClass() );
		return (blob instanceof ToxicGas || blob instanceof CorrosiveGas || blob instanceof ParalyticGas
				|| blob instanceof ConfusionGas || blob instanceof Electricity || blob instanceof StenchGas)
				&& !hero.isImmune( blob.getClass() );
	}

	private static boolean coldDanger( Hero hero ){
		return !hero.isImmune( Freezing.class ) && (!hero.isImmune( Chill.class ) || !hero.isImmune( Frost.class ));
	}
}

/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnomeOptics: the optics on the current floor (the fork's GnomeOptics). It traces beams over the level with its
 * mirrors and prisms (or with them as plain walls, for the wizard's warning), fires a beam (the rays drawn where
 * the hero can see them, damage to every creature hit, the optics themselves never hurt, the prism shard's own
 * beam never hurts its owner), and places new mirrors and prisms where they block no way: not between the two
 * creatures given, and not between them and the stairs.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;

public final class GnomeOptics {

	private GnomeOptics(){}

	public static GnomeOpticsRules.Trace trace( int origin, double angle, boolean dis, boolean optical ){
		return trace( origin, angle, dis, optical, -1 );
	}

	//oldOrigin: the shooter's cell when the shot is tried from another cell (the shooter is counted there instead)
	public static GnomeOpticsRules.Trace trace( int origin, double angle, boolean dis, boolean optical, int oldOrigin ){
		Level l = Dungeon.level;
		boolean[] walls = l.solid.clone();
		int[] kinds = new int[l.length()];
		double[] normals = new double[l.length()];
		boolean[] chars = new boolean[l.length()];
		for (Char c : Actor.chars()) if (c.isAlive() && c.pos >= 0 && c.pos < l.length()) chars[c.pos] = true;
		if (oldOrigin >= 0 && oldOrigin < chars.length){
			chars[oldOrigin] = false;
			chars[origin] = true;
		}
		for (Mob m : l.mobs){
			if (!(m instanceof GnomeMobs.Optic)) continue;
			GnomeMobs.Optic o = (GnomeMobs.Optic) m;
			if (o.pos < 0 || o.pos >= l.length()) continue;
			chars[o.pos] = false;
			if (optical){
				kinds[o.pos] = o.prism ? GnomeOpticsRules.PRISM : GnomeOpticsRules.MIRROR;
				normals[o.pos] = o.normal;
			} else {
				walls[o.pos] = true;
			}
		}
		return GnomeOpticsRules.trace( l.width(), l.height(), origin, angle, dis, walls, kinds, normals, chars );
	}

	//fires a beam; returns the damage done to enemies
	public static int fire( int origin, double angle, boolean dis, int damage, Object source ){
		GnomeOpticsRules.Trace t = trace( origin, angle, dis, true );
		int total = 0;
		for (GnomeOpticsRules.Segment s : t.segments){
			if (visibleSegment( s )){
				GameScene.effect( new GnomeEffects.Ray( DungeonTilemap.tileCenterToWorld( s.from ), DungeonTilemap.tileCenterToWorld( s.to ), dis ) );
			}
		}
		for (int p : t.hits){
			Char c = Actor.findChar( p );
			if (c == null || !c.isAlive() || c instanceof GnomeMobs.Optic) continue;
			//the shard's owner is safe from its beam; the wizard can be struck by his own
			if (source instanceof PrismShard && Party.isHero(c)) continue;
			int before = c.HP;
			c.damage( damage, source );
			if (Party.isHero(c) && !c.isAlive() && source instanceof GnomeMobs.Wizard) Dungeon.fail( source );
			if (c.alignment == Char.Alignment.ENEMY) total += Math.max( 0, before - c.HP );
		}
		return total;
	}

	private static boolean visibleSegment( GnomeOpticsRules.Segment s ){
		Level l = Dungeon.level;
		int w = l.width(), x = s.from % w, y = s.from / w, dx = s.to % w - x, dy = s.to / w - y;
		int n = Math.max( Math.abs( dx ), Math.abs( dy ) );
		for (int i = 0; i <= n; i++){
			int p = x + (n == 0 ? 0 : Math.round( dx * i / (float) n )) + (y + (n == 0 ? 0 : Math.round( dy * i / (float) n ))) * w;
			if (p >= 0 && p < l.length() && l.heroFOV[p]) return true;
		}
		return false;
	}

	//Level.getTransition(cell) reads Dungeon.level, which is not set yet while a floor is built
	public static boolean transitionAt( Level l, int p ){
		int x = p % l.width(), y = p / l.width();
		for (LevelTransition t : l.transitions){
			if (x >= t.left && x <= t.right && y >= t.top && y <= t.bottom) return true;
		}
		return false;
	}

	public static boolean canPlace( Level l, int p, int from, int to ){
		if (!l.insideMap( p ) || !l.passable[p] || l.pit[p] || l.findMob( p ) != null || transitionAt( l, p )
				|| l.heaps.get( p ) != null || l.traps.get( p ) != null) return false;
		if (l == Dungeon.level && Actor.findChar( p ) != null) return false;
		boolean[] blocked = l.solid.clone();
		for (int i = 0; i < blocked.length; i++) blocked[i] |= !l.passable[i] || l.pit[i];
		for (Mob m : l.mobs) if (m instanceof GnomeMobs.Optic && m.pos >= 0 && m.pos < blocked.length) blocked[m.pos] = true;
		boolean[] before = blocked.clone();
		blocked[p] = true;
		if (!GnomeOpticsRules.connected( l.width(), l.height(), blocked, from, to )) return false;
		for (int anchor : new int[]{ l.entrance(), l.exit() }){
			if (GnomeOpticsRules.connected( l.width(), l.height(), before, from, anchor )
					&& !GnomeOpticsRules.connected( l.width(), l.height(), blocked, from, anchor )) return false;
		}
		return true;
	}

	//lifetime 0: for good; above 0: gone after that many turns (and drawn as a ghost mirror)
	public static boolean place( Level l, int p, boolean prism, double normal, int lifetime, boolean live, int from, int to ){
		if (!canPlace( l, p, from, to )) return false;
		GnomeMobs.Optic o = new GnomeMobs.Optic();
		o.pos = p;
		o.prism = prism;
		o.normal = normal;
		o.life = lifetime;
		o.ghost = lifetime != 0;
		if (live) GameScene.add( o );
		else l.mobs.add( o );
		return true;
	}
}

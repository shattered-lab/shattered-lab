/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Pantry: small helpers shared by the pack's items.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

public class Pantry {

	//enemies on the level: the fork's mass effects hit every mob, here allies and NPCs are left alone
	public static ArrayList<Mob> hostiles(){
		ArrayList<Mob> out = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob.alignment == Char.Alignment.ENEMY && !(mob instanceof NPC) && mob.isAlive()) out.add(mob);
		}
		return out;
	}

	//enemies the hero can see
	public static ArrayList<Mob> visibleHostiles(){
		ArrayList<Mob> out = new ArrayList<>();
		for (Mob mob : hostiles()){
			if (Dungeon.level.heroFOV[mob.pos]) out.add(mob);
		}
		return out;
	}

	public static boolean boss(Mob mob){
		return mob.properties().contains(Char.Property.BOSS) || mob.properties().contains(Char.Property.MINIBOSS);
	}

	//lightning from the hero through the given enemies and on to the enemies next to them (two cells
	//apart in water), as the fork's lightning potions do. The damage is the enemy's own damage roll,
	//shared out among the chain. Returns the number of enemies hit.
	public static int lightning(Hero hero, Collection<Mob> starts, Object source, boolean sparks){
		ArrayList<Char> affected = new ArrayList<>();
		ArrayList<Lightning.Arc> arcs = new ArrayList<>();

		for (Mob mob : starts){
			if (!affected.contains(mob)){
				arcs.add(new Lightning.Arc(hero.sprite.center(), mob.sprite.center()));
				arc(mob, affected, arcs);
			}
		}

		if (sparks){
			ArrayList<Integer> cells = new ArrayList<>();
			for (int i = 10; i > 0; i--){
				int c = Random.Int(Dungeon.level.length());
				if (hero.fieldOfView[c] && !cells.contains(c)){
					cells.add(c);
				}
			}
			for (int p : cells){
				arcs.add(new Lightning.Arc(hero.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(p)));
				CellEmitter.center(p).burst(SparkParticle.FACTORY, 3);
			}
		}

		hero.sprite.parent.addToFront(new Lightning(arcs, null));
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		PixelScene.shake(2, 0.5f);

		float multiplier = 0.4f + (0.6f / Math.max(1, affected.size()));
		for (Char ch : affected){
			if (ch.isImmune(source.getClass())) continue;
			float mult = Dungeon.level.water[ch.pos] ? 1f : multiplier;
			ch.damage(Math.round(ch.damageRoll() * mult), source);
		}
		return affected.size();
	}

	private static void arc(Char ch, ArrayList<Char> affected, ArrayList<Lightning.Arc> arcs){
		affected.add(ch);
		int dist = Dungeon.level.water[ch.pos] && !ch.flying ? 2 : 1;
		PathFinder.buildDistanceMap(ch.pos, BArray.not(Dungeon.level.solid, null), dist);
		for (int i = 0; i < PathFinder.distance.length; i++){
			if (PathFinder.distance[i] < Integer.MAX_VALUE){
				Char n = Actor.findChar(i);
				if (n != null && n.alignment == Char.Alignment.ENEMY && !(n instanceof NPC) && !affected.contains(n)){
					arcs.add(new Lightning.Arc(ch.sprite.center(), n.sprite.center()));
					arc(n, affected, arcs);
				}
			}
		}
	}
}

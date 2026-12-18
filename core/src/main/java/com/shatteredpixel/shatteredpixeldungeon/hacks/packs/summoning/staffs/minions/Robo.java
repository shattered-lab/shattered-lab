/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/Robo.java, with the fork's DM-150 sprite).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalWisp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Callback;

import java.util.Arrays;
import java.util.List;

//tier 4 defense minion: a slow, heavily armored tank. It lures idle enemies near it, and pulls the shooters
//it can see to itself with its chain
public class Robo extends Minion {

	{
		spriteClass = MinionSprites.RoboSprite.class;
		stats.baseDefense = 17;
		isTanky = true;
	}

	//the fork marked shooters with Property.RANGED, which the game doesn't have: these are the game's shooters
	public static final List<Class<? extends Mob>> SHOOTERS = Arrays.asList(
			Warlock.class, Shaman.class, Eye.class, DM100.class, DM200.class, Elemental.class, Spinner.class,
			GnollTrickster.class, Scorpio.class, Tengu.class, YogFist.class, CrystalWisp.class);

	public static boolean shooter(Char ch){
		for (Class<? extends Mob> c : SHOOTERS) if (c.isInstance(ch)) return true;
		return false;
	}

	public static final float[] DELAY = {3.5f, 2.5f, 1.5f};

	@Override
	public float attackDelay(){
		return super.attackDelay() * DELAY[Math.max(0, Math.min(2, lvl()))];
	}

	@Override
	protected boolean getCloser(int target){
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob != this && mob.alignment == Alignment.ENEMY && mob.paralysed <= 0
					&& Dungeon.level.distance(pos, mob.pos) <= 3 && mob.state != mob.HUNTING){
				mob.beckon(pos);
			}
		}
		return super.getCloser(target);
	}

	@Override
	protected boolean canAttack(Char enemy){
		if (super.canAttack(enemy)) return true;
		return shooter(enemy) && !Char.hasProp(enemy, Property.IMMOVABLE) && AllyBolt.clearShot(this, enemy);
	}

	@Override
	protected boolean doAttack(Char enemy){
		if (Dungeon.level.adjacent(pos, enemy.pos)){
			return super.doAttack(enemy);
		}
		if (sprite != null && (sprite.visible || enemy.sprite.visible)){
			sprite.zap(enemy.pos);
			return false;
		}
		chain();
		spend(1f);
		return true;
	}

	public void onZapComplete(){
		chain();
		spend(1f);
		next();
	}

	//pulls the enemy to the first free cell next to it, as the game's prison guard does
	private void chain(){
		final Char e = enemy;
		if (e == null || !e.isAlive() || Char.hasProp(e, Property.IMMOVABLE)) return;

		Ballistica path = new Ballistica(pos, e.pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
		if (path.collisionPos != e.pos || path.path.size() < 2 || Dungeon.level.pit[path.path.get(1)]) return;

		int newPos = -1;
		for (int i : path.subPath(1, path.dist)){
			if (!Dungeon.level.solid[i] && Actor.findChar(i) == null
					&& (Dungeon.level.openSpace[i] || !Char.hasProp(e, Property.LARGE))){
				newPos = i;
				break;
			}
		}
		if (newPos == -1) return;

		final int to = newPos;
		if (sprite != null && (sprite.visible || e.sprite.visible)){
			Actor.add(new Pushing(e, e.pos, to, new Callback(){
				@Override
				public void call(){
					pull(e, to);
				}
			}));
		} else {
			pull(e, to);
		}
	}

	private void pull(Char e, int to){
		if (!e.isAlive() || (Actor.findChar(to) != null && Actor.findChar(to) != e)) return;
		e.pos = to;
		if (e.sprite != null){
			e.sprite.place(to);
			e.sprite.visible = Dungeon.level.heroFOV[to];
		}
		Dungeon.level.occupyCell(e);
		if (e instanceof Mob) ((Mob) e).aggro(this);
	}
}

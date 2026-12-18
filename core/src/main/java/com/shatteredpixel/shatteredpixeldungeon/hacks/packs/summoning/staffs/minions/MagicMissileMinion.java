/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/stationary/MagicMissileMinion.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

//tier 3 sentry: shoots magic bolts, over an area from rank II, and wears out a little with every shot
public class MagicMissileMinion extends StationaryMinion {

	{
		spriteClass = MinionSprites.MagicMissileSprite.class;
		stats.baseDefense = 12;

		properties.add(Property.INORGANIC);
	}

	//per rank: the bolt's blast radius (0: the target only) and the HP a shot costs the sentry
	public static final int[] RADIUS = {0, 1, 2};
	public static final int[] DECAY = {1, 3, 4};

	static int r(int lvl){
		return Math.max(0, Math.min(2, lvl));
	}

	@Override
	protected boolean canAttack(Char enemy){
		return AllyBolt.clearShot(this, enemy);
	}

	@Override
	protected boolean doAttack(Char enemy){
		if (sprite != null && (sprite.visible || enemy.sprite.visible)){
			sprite.zap(enemy.pos);
			return false;
		}
		zap();
		return true;
	}

	public void onZapComplete(){
		zap();
		next();
	}

	private void zap(){
		spend(attackDelay());
		if (enemy == null || !enemy.isAlive()) return;
		if (!hit(this, enemy, false)){
			if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
			return;
		}
		int dmg = damageRoll();
		int radius = RADIUS[r(lvl())];
		ArrayList<Char> hit = new ArrayList<>();
		if (radius > 0){
			//the fork's blast hurt everyone but the hero and the sentry; here it spares the hero's side
			PathFinder.buildDistanceMap(enemy.pos, BArray.not(Dungeon.level.solid, null), radius);
			for (int i = 0; i < PathFinder.distance.length; i++){
				if (PathFinder.distance[i] == Integer.MAX_VALUE) continue;
				if (Dungeon.level.heroFOV[i]) CellEmitter.get(i).burst(MagicMissile.MagicParticle.FACTORY, 8);
				Char ch = Actor.findChar(i);
				if (ch != null && ch != this && ch.alignment == Char.Alignment.ENEMY) hit.add(ch);
			}
		} else {
			hit.add(enemy);
		}
		for (Char ch : hit){
			if (!ch.isAlive()) continue;
			//the staff's enchantment works on the main target
			ch.damage(ch == enemy ? attackProc(ch, dmg) : dmg, this);
		}
		damage(DECAY[r(lvl())], this);
	}
}

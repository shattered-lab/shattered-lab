/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/Skele.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SkeletonSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//tier 3 defense minion: slow blows that draw the enemies nearby, and a bone blast when it falls
public class Skele extends Minion {

	{
		spriteClass = SkeletonSprite.class;
		stats.baseDefense = 5;

		properties.add(Property.UNDEAD);
		properties.add(Property.INORGANIC);
	}

	//per rank: the part of the death blast that comes as bleeding instead of at once
	public static final float[] BLEED = {0f, 0.5f, 0.95f};

	@Override
	public float attackDelay(){
		return super.attackDelay() * 2f;
	}

	@Override
	public int attackProc(Char enemy, int damage){
		//enemies within 2 steps turn on it (the fork's version also turned the hero's other allies)
		PathFinder.buildDistanceMap(pos, BArray.not(Dungeon.level.solid, null), 2);
		for (int i = 0; i < PathFinder.distance.length; i++){
			if (PathFinder.distance[i] < Integer.MAX_VALUE){
				Char ch = Actor.findChar(i);
				if (ch instanceof Mob && ch.alignment == Alignment.ENEMY && ch.isAlive()) ((Mob) ch).aggro(this);
			}
		}
		return super.attackProc(enemy, damage);
	}

	@Override
	public void die(Object cause){
		super.die(cause);

		if (cause == Chasm.class) return;

		float bleed = BLEED[Math.max(0, Math.min(2, lvl()))];
		for (int n : PathFinder.NEIGHBOURS8){
			Char ch = Actor.findChar(pos + n);
			if (ch != null && ch.isAlive() && ch.alignment == Alignment.ENEMY && !Party.isHero(ch)){
				//a bomb's blast, as the fork's Bomb.damageRoll
				int damage = Random.NormalIntRange(4 + Dungeon.scalingDepth(), 12 + 3 * Dungeon.scalingDepth());
				damage = Math.max(0, damage - ch.drRoll());
				ch.damage(Math.round(damage * (1 - bleed)), this);
				if (bleed > 0 && ch.isAlive()) Buff.affect(ch, Bleeding.class).set(damage * bleed / 2f);
			}
		}

		if (Dungeon.level.heroFOV[pos]){
			Sample.INSTANCE.play(Assets.Sounds.BONES);
		}
	}
}

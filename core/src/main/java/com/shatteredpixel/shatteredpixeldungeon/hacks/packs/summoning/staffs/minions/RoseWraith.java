/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/stationary/RoseWraith.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//tier 4 sentry: when it sees an enemy, it calls up an allied wraith (RoseSpirit) next to itself, then waits
//a few turns; each wraith costs it 1 HP. Hard to hit.
public class RoseWraith extends StationaryMinion {

	{
		spriteClass = MinionSprites.RoseWraithSprite.class;
		stats.baseDefense = 2;
		flying = true;

		properties.add(Property.UNDEAD);
	}

	//turns between two wraiths per rank, times its attack delay (rank III: every turn)
	public static final int[] TIMING = {6, 5, 0};

	@Override
	public int defenseSkill(Char enemy){
		return Math.round(stats.attackSkill(summoner()) * 2.25f);
	}

	@Override
	protected boolean canAttack(Char enemy){
		return AllyBolt.clearShot(this, enemy);
	}

	@Override
	protected boolean doAttack(Char enemy){
		if (buff(Timer.class) == null){
			int timing = TIMING[Math.max(0, Math.min(2, lvl()))];
			if (timing > 0) Buff.affect(this, Timer.class, timing * attackDelay());
			if (summonWraith() != null) damage(1, this);
		}
		spend(attackDelay());
		return true;
	}

	//a wraith on a free cell next to the rose, or null when there is none
	public RoseSpirit summonWraith(){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8){
			int c = pos + n;
			if (!Dungeon.level.solid[c] && Dungeon.level.passable[c] && Actor.findChar(c) == null) cells.add(c);
		}
		if (cells.isEmpty()) return null;

		RoseSpirit w = new RoseSpirit();
		w.setStats(stats.minDamage, stats.maxDamage, stats.attackSkill(summoner()));
		w.pos = Random.element(cells);
		w.state = w.HUNTING;
		GameScene.add(w);
		Buff.affect(w, Corruption.class);
		//it goes for what the rose saw, even an enemy the game's allies would leave alone
		if (enemy != null && enemy.isAlive()) w.aggro(enemy);
		if (w.sprite != null){
			w.sprite.alpha(0);
			w.sprite.parent.add(new AlphaTweener(w.sprite, 1, 0.5f));
			w.sprite.emitter().burst(ShadowParticle.CURSE, 5);
		}
		if (Dungeon.level.heroFOV[w.pos]) Sample.INSTANCE.play(Assets.Sounds.CURSED);
		return w;
	}

	@Override
	protected boolean act(){
		Timer t = buff(Timer.class);
		if (t != null && sprite != null && Dungeon.level.heroFOV[pos]){
			sprite.showStatus(CharSprite.DEFAULT, Integer.toString((int) t.cooldown() + 1));
		}
		return super.act();
	}

	//the wait before its next wraith
	public static class Timer extends FlavourBuff {
	}
}

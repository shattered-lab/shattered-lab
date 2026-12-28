// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's CasualApproach buff (tcpd/actors/buffs/CasualApproach.kt): each monster, the first time the hero sees it,
// is pulled next to the hero by chains (once per monster). A monster that can't be pulled now is tried again later.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Chains;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcChars;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class CasualApproach extends Buff {

	{
		//act before the hero's turn
		actPriority = HERO_PRIO + 1;
		//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	@Override
	public boolean act(){
		//the Library pauses the run's modifiers
		if (TooCruel.paused()){
			spend(TICK);
			return true;
		}
		boolean[] fov = TcChars.updateFov(target);

		ArrayList<Mob> validMobs = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs){
			if (mob != target && fov[mob.pos] && mob.alignment != Char.Alignment.ALLY && !(mob instanceof NPC)
					&& mob.buff(ApproachUsed.class) == null){
				validMobs.add(mob);
			}
		}

		Mob m = Random.element(validMobs);
		if (m != null && chain(m)) return false;

		spend(TICK);
		return true;
	}

	//true while the chains pull: the buff waits for them, they go on with the game when done
	private boolean chain(final Char enemy){
		if (Dungeon.level.adjacent(target.pos, enemy.pos) || enemy.properties().contains(Char.Property.IMMOVABLE)){
			if (enemy instanceof Mob){
				((Mob) enemy).beckon(target.pos);
			}
			Buff.affect(enemy, ApproachUsed.class);
			return false;
		}

		final int pos = target.pos;
		Ballistica chain = new Ballistica(pos, enemy.pos, Ballistica.STOP_TARGET);

		if (chain.collisionPos != enemy.pos || Dungeon.level.pit[chain.path.get(1)]){
			return false;
		}
		int newPos = -1;
		for (int i : chain.subPath(1, chain.dist)){
			if (!Dungeon.level.solid[i] && Actor.findChar(i) == null){
				newPos = i;
				break;
			}
		}

		if (newPos == -1 || target.sprite == null || enemy.sprite == null){
			return false;
		}
		final int newPosFinal = newPos;

		CharSprite sprite = target.sprite;
		new Item().throwSound();
		Sample.INSTANCE.play(Assets.Sounds.CHAINS);
		sprite.parent.add(new Chains(DungeonTilemap.raisedTileCenterToWorld(pos), enemy.sprite.destinationCenter(),
				Effects.Type.CHAIN, () -> {
					Actor.add(new Pushing(enemy, enemy.pos, newPosFinal, () -> pullEnemy(enemy, newPosFinal)));
					next();
				}));
		return true;
	}

	private void pullEnemy(Char enemy, int pullPos){
		Buff.affect(enemy, ApproachUsed.class);
		enemy.pos = pullPos;
		enemy.sprite.place(pullPos);
		Dungeon.level.occupyCell(enemy);
		if (Party.isHero(enemy)){
			Party.interruptAll();
			Dungeon.observe();
			GameScene.updateFog();
		} else if (enemy instanceof Mob){
			((Mob) enemy).beckon(target.pos);
		}
		//the fork's FullSceneUpdater.requestFog
		Dungeon.observe();
		GameScene.updateFog();
	}

	public static class ApproachUsed extends Buff {
	}
}

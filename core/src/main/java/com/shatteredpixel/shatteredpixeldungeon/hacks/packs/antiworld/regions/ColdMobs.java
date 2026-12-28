// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class ColdMobs {

	public static class FrozenSlime extends Slime {
		{ HP = HT = 30; spriteClass = ColdSprites.Slime.class; properties.add(Property.IMMOVABLE); }
		@Override protected boolean getCloser(int target) { return false; }
		@Override protected boolean getFurther(int target) { return false; }
	}

	public static class StiffGnoll extends Gnoll {
		{ baseSpeed = .5f; spriteClass = ColdSprites.Gnoll.class; }
		@Override
		public void die(Object cause) {
			super.die(cause);
			if (cause == Chasm.class) return;
			for (int offset : PathFinder.NEIGHBOURS8) {
				Char who = Actor.findChar(pos + offset);
				if (who == null || !who.isAlive()) continue;
				int harm = Math.round(Random.NormalIntRange(4, 8) * AscensionChallenge.statModifier(this));
				who.damage(Math.max(0, harm - who.drRoll() - who.drRoll()), this);
				if (Party.isHero(who) && !who.isAlive()) {
					Dungeon.fail(this);
					GLog.n(Messages.get(this, "explo_kill"));
				}
			}
			if (Dungeon.level.heroFOV[pos]) Sample.INSTANCE.play(Assets.Sounds.BONES);
		}
	}

	public abstract static class QuestEnemy extends Mob {
		{ properties.add(Property.MINIBOSS); EXP=5; maxLvl=12; defenseSkill=5; state=WANDERING; }
		int[] warned = new int[0];
		int cooldown, owner = -1;
		@Override public int attackSkill(Char target) { return 14; }

		boolean seesHero() {
			return state == HUNTING && Dungeon.hero() != null && Dungeon.hero().isAlive() && Dungeon.hero().invisible <= 0
					&& openRay(Dungeon.hero().pos);
		}

		boolean openRay(int target) {
			return new Ballistica(pos, target, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos == target;
		}

		boolean warn(int[] cells, float extra) {
			warned = cells;
			float delay = Math.max(1f, Party.cooldown()) + .01f + extra;
			for (int p : cells) GameScene.targetedCell(p, delay);
			Party.interruptAll();
			spendConstant(delay);
			return true;
		}

		boolean resolve(int min, int max) {
			if (warned.length == 0) return false;
			for (int p : warned) {
				if (!Dungeon.level.insideMap(p) || Dungeon.level.solid[p]) continue;
				if (Dungeon.level.heroFOV[p]) {
					CellEmitter.center(p).burst(SnowParticle.FACTORY, 8);
					if (this instanceof FrozenRat) {
						MovieClip fx = new MovieClip(ColdSprites.DIR + "icicle_fx.png");
						TextureFilm film = new TextureFilm(fx.texture, 16, 16);
						PointF xy = DungeonTilemap.tileToWorld(p);
						fx.x = xy.x; fx.y = xy.y;
						fx.listener = animation -> fx.killAndErase();
						fx.play(new MovieClip.Animation(12, false).frames(film, 0, 1, 2));
						GameScene.effect(fx);
					}
				}
				Char ch = Actor.findChar(p);
				if (ch != null && ch != this) {
					ch.damage(Random.NormalIntRange(min,max), this);
					if (Party.isHero(ch) && !ch.isAlive()) Dungeon.fail(this);
				}
			}
			warned = new int[0];
			cooldown = 4;
			spend(TICK);
			return true;
		}

		@Override public void die(Object cause) {
			super.die(cause);
			Actor npc = Actor.findById(owner);
			if (npc instanceof ChainedSkeleton) ((ChainedSkeleton) npc).completed(id());
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("warned",warned); b.put("cold_cd",cooldown); b.put("cold_owner",owner); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); warned=b.contains("warned")?b.getIntArray("warned"):new int[0]; cooldown=b.getInt("cold_cd"); owner=b.contains("cold_owner")?b.getInt("cold_owner"):-1; }
	}

	public static class FrozenRat extends QuestEnemy {
		{ HP=HT=38; baseSpeed=.5f; spriteClass=ColdSprites.Rat.class; }
		@Override public int damageRoll() { return Random.NormalIntRange(3,7); }
		@Override protected boolean act() {
			if (paralysed > 0) return super.act();
			if (resolve(5,9)) return true;
			if (cooldown > 0) cooldown--;
			else if (seesHero()) return warn(new int[]{Dungeon.hero().pos}, 0);
			return super.act();
		}
	}

	public static class PetrifiedTrickster extends QuestEnemy {
		private int dart;
		{ HP=HT=24; spriteClass=ColdSprites.Trickster.class; properties.add(Property.IMMOVABLE); properties.add(Property.INORGANIC); }
		@Override protected boolean getCloser(int target) { return false; }
		@Override protected boolean getFurther(int target) { return false; }
		@Override protected boolean canAttack(Char enemy) { return new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos; }
		@Override protected boolean doAttack(Char enemy) { dart = Random.Int(3); return super.doAttack(enemy); }
		@Override public int damageRoll() { return Random.NormalIntRange(1,3); }
		@Override public int attackProc(Char enemy, int damage) {
			switch (dart) {
				case 0: Buff.prolong(enemy, Chill.class, 4f); break;
				case 1: Buff.prolong(enemy, Paralysis.class, 2f); break;
				default: Buff.prolong(enemy, Vertigo.class, 4f);
			}
			return super.attackProc(enemy, damage);
		}
	}

	public static class SteelCrab extends QuestEnemy {
		{ HP=HT=32; spriteClass=ColdSprites.Crab.class; properties.add(Property.INORGANIC); }
		@Override public int damageRoll() { return Random.NormalIntRange(14,22); }
		@Override protected boolean canAttack(Char enemy) { return false; }
		@Override protected boolean act() {
			if (paralysed > 0) return super.act();
			if (resolve(14,22)) return true;
			Level l = Dungeon.level;
			if (seesHero() && l.distance(pos, Dungeon.hero().pos) <= 2) {
				int x = pos % l.width(), y = pos / l.width();
				int dx = Integer.signum(Dungeon.hero().pos % l.width() - x);
				int dy = Integer.signum(Dungeon.hero().pos / l.width() - y);
				ArrayList<Integer> cells = new ArrayList<>();
				for (int j=-2; j<=2; j++) for (int i=-2; i<=2; i++) {
					if (i*dx + j*dy <= 0 || x+i < 1 || x+i >= l.width()-1 || y+j < 1 || y+j >= l.height()-1) continue;
					int p = x+i + (y+j)*l.width();
					if (!l.solid[p] && openRay(p)) cells.add(p);
				}
				return warn(cells.stream().mapToInt(i -> i).toArray(), 2f);
			}
			return super.act();
		}
	}
}

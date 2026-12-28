/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * LostSpirit: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/LostSpirit.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.RainbowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShaftParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.HashSet;

public class LostSpirit extends AbyssalMob implements Callback {

	@SuppressWarnings("unchecked")
	private static final Class<? extends ChampionEnemy>[] CHAMPIONS = new Class[]{
			ChampionEnemy.Blazing.class,
			ChampionEnemy.Projecting.class,
			ChampionEnemy.AntiMagic.class,
			ChampionEnemy.Giant.class,
			ChampionEnemy.Blessed.class,
			ChampionEnemy.Growing.class
	};

	private int zapsToChampion = 5;
	private static final String ZAPS = "zaps_to_champion";

	@Override
	public void storeInBundle(com.watabou.utils.Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ZAPS, zapsToChampion);
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(ZAPS)) zapsToChampion = bundle.getInt(ZAPS);
	}

	{
		HP = HT = 145;
		defenseSkill = 72;
		spriteClass = AbyssSprites.LostSpiritSprite.class;

		EXP = 40;
		maxLvl = 30;

		flying = true;
		properties.add(Property.BOSS);
		properties.add(Property.DEMONIC);
		properties.add(Property.UNDEAD);

		immunities.add(Charm.class);
		immunities.add(Terror.class);
		immunities.add(Amok.class);
		immunities.add(Sleep.class);
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return new Ballistica(pos, enemy.pos, Ballistica.STOP_TARGET).collisionPos == enemy.pos;
	}

	@Override
	public int attackSkill(Char target) {
		return 70 + abyssLevel() * 3;
	}

	@Override
	public void damage(int dmg, Object src) {
		if (Dungeon.hero() != null && Dungeon.level != null) {
			int distance = Dungeon.level.distance(this.pos, Dungeon.hero().pos) - 1;
			float multiplier = Math.min(0.2f, 1f / (1.32f * (float) Math.pow(1.2f, distance)));
			dmg = Math.round(dmg * multiplier);
		}
		super.damage(dmg, src);
	}

	@Override
	protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos) && Party.isHero(enemy)) {
			if (HP <= HT / 10) {
				CellEmitter.bottom(pos).burst(ShaftParticle.FACTORY, 20);
				new SummoningTrap().set(pos).activate();
				int dest = Dungeon.level.randomRespawnCell(this);
				if (dest != -1) {
					ScrollOfTeleportation.appear(this, dest);
				}
			}
			spend(attackDelay());
			return true;
		} else {
			if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
				sprite.zap(enemy.pos);
				return false;
			} else {
				zap();
				return true;
			}
		}
	}

	public void zap() {
		spend(1f);
		Char enemy = this.enemy;
		if (enemy == null) return;

		if (hit(this, enemy, true)) {
			if (enemy instanceof Mob && enemy.alignment == Alignment.ENEMY) {
				//the fork's ChampionEnemy.rollForChampion: every 5th bolt that hits turns its target into a champion
				//(4.0.2's roll only works with the champion challenge, so the fork's counter is kept here)
				if (zapsToChampion <= 0) zapsToChampion = 5;
				zapsToChampion--;
				if (zapsToChampion <= 0) {
					Buff.affect(enemy, Random.element(CHAMPIONS));
					if (enemy.buffs(ChampionEnemy.class).isEmpty()) zapsToChampion++;
					else ((Mob) enemy).state = ((Mob) enemy).WANDERING;
				}
				if (enemy.sprite != null) {
					enemy.sprite.emitter().burst(RainbowParticle.BURST, 10);
				}
				this.enemy = null;
			}
		} else if (enemy.sprite != null) {
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
	}

	public void onZapComplete() {
		zap();
		next();
	}

	@Override
	public void call() {
		next();
	}

	@Override
	protected Char chooseEnemy() {
		boolean newEnemy = false;
		if (enemy != null && !enemy.buffs(ChampionEnemy.class).isEmpty()) {
			newEnemy = true;
		} else if (enemy == null || !enemy.isAlive() || !Actor.chars().contains(enemy) || state == WANDERING) {
			newEnemy = true;
		} else if (Party.isHero(enemy) && !Dungeon.level.adjacent(pos, enemy.pos)) {
			newEnemy = true;
		}

		if (newEnemy) {
			if (Dungeon.hero() != null && Dungeon.level.adjacent(pos, Dungeon.hero().pos)) {
				return Dungeon.hero();
			}

			HashSet<Char> enemies = new HashSet<>();
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (mob.alignment == Alignment.ENEMY
						&& fieldOfView != null && mob.pos >= 0 && mob.pos < fieldOfView.length && fieldOfView[mob.pos]
						&& mob != this
						&& mob.buffs(ChampionEnemy.class).isEmpty()) {
					enemies.add(mob);
				}
			}

			Char closest = null;
			int bestDist = Integer.MAX_VALUE;
			for (Char ch : enemies) {
				int d = Dungeon.level.distance(pos, ch.pos);
				if (d < bestDist) {
					bestDist = d;
					closest = ch;
				}
			}
			return closest;
		} else {
			return enemy;
		}
	}
}

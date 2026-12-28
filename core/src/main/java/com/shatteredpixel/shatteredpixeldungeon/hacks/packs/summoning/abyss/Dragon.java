/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * Dragon & SmallDragon: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/Dragon.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.FrostBurn;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Dragon extends AbyssalMob {

	{
		HP = HT = 320;
		defenseSkill = 45;
		spriteClass = AbyssSprites.DragonSprite.class;

		EXP = 40;
		maxLvl = 30;
		baseSpeed = 2f;

		flying = true;
		properties.add(Property.BOSS);
		properties.add(Property.FIERY);
		properties.add(Property.DEMONIC);
		properties.add(Property.UNDEAD);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(46 + abyssLevel() * 12, 90 + abyssLevel() * 25);
	}

	@Override
	public int attackSkill(Char target) {
		return 70 + abyssLevel() * 5;
	}

	@Override
	public int drRoll() {
		int n = 35 + abyssLevel() * 10;
		return super.drRoll() + Random.NormalIntRange(Math.round(0.2f * n), Math.round(0.8f * n));
	}

	public int rangedCooldown = Random.NormalIntRange(1, 3);

	@Override
	protected boolean act() {
		if (state == HUNTING) {
			rangedCooldown--;
		}

		return super.act();
	}

	@Override
	protected boolean canAttack(Char enemy) {
		if (rangedCooldown <= 0) {
			return new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
		} else {
			return super.canAttack(enemy);
		}
	}

	@Override
	protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos)) {
			return super.doAttack(enemy);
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

	@Override
	public int attackProc(Char enemy, int damage) {
		damage = super.attackProc(enemy, damage);
		meleeProc(enemy, damage);
		return damage;
	}

	public void zap() {
		spend(2f);
		Char enemy = this.enemy;
		if (enemy != null) {
			if (hit(this, enemy, true)) {
				rangedProc(enemy);
			} else if (enemy.sprite != null) {
				enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
			}
		}
		rangedCooldown = Random.NormalIntRange(3, 5);
	}

	public void onZapComplete() {
		zap();
		next();
	}

	protected void meleeProc(Char enemy, int damage) {
		if (Random.Int(2) == 0 && !Dungeon.level.water[enemy.pos]) {
			Buff.affect(enemy, FrostBurn.class).reignite(10f);
			if (enemy.sprite != null && sprite != null) {
				Splash.at(enemy.sprite.center(), sprite.blood(), 5);
			}
		}
		for (int i = 0; i < PathFinder.NEIGHBOURS8.length; i++) {
			if (pos + PathFinder.NEIGHBOURS8[i] == enemy.pos) {
				switch (i) {
					case 0:
						swipeAttack(1, 3);
						break;
					case 1:
						swipeAttack(0, 2);
						break;
					case 2:
						swipeAttack(1, 5);
						break;
					case 3:
						swipeAttack(0, 6);
						break;
					case 4:
						swipeAttack(2, 8);
						break;
					case 5:
						swipeAttack(3, 7);
						break;
					case 6:
						swipeAttack(6, 8);
						break;
					case 7:
						swipeAttack(5, 7);
						break;
				}
				return;
			}
		}
	}

	protected void swipeAttack(int adjacentDir1, int adjacentDir2) {
		int c1 = pos + PathFinder.NEIGHBOURS9[adjacentDir1];
		if (Dungeon.level.insideMap(c1)) {
			Char ch = Actor.findChar(c1);
			if (ch != null && ch.alignment != alignment) {
				bite(ch);
			}
		}
		int c2 = pos + PathFinder.NEIGHBOURS9[adjacentDir2];
		if (Dungeon.level.insideMap(c2)) {
			Char ch2 = Actor.findChar(c2);
			if (ch2 != null && ch2.alignment != alignment) {
				bite(ch2);
			}
		}
	}

	private void bite(Char enemy) {
		boolean visibleFight = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos];

		if (enemy.isInvulnerable(getClass())) {
			if (visibleFight) {
				if (enemy.sprite != null) {
					enemy.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
				}
				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1f, Random.Float(0.96f, 1.05f));
			}
		} else if (hit(this, enemy, false)) {
			int dr = AbyssBranch.armorDr(this, enemy, enemy.drRoll());
			int dmg = damageRoll();
			if (enemy.buff(TimedShrink.class) != null) dmg = (int) (dmg * 1.4f);

			int effectiveDamage = enemy.defenseProc(this, dmg);
			effectiveDamage = Math.max(effectiveDamage - dr, 0);

			if (enemy.buff(Vulnerable.class) != null) {
				effectiveDamage *= 1.33f;
			}

			if (visibleFight) {
				if (effectiveDamage > 0 || !enemy.blockSound(Random.Float(0.96f, 1.05f))) {
					hitSound(Random.Float(0.87f, 1.15f));
				}
			}

			enemy.damage(effectiveDamage, this);

			if (enemy.sprite != null && sprite != null) {
				enemy.sprite.bloodBurstA(sprite.center(), effectiveDamage);
				enemy.sprite.flash();
			}

			if (!enemy.isAlive() && visibleFight && Party.isHero(enemy)) {
				Dungeon.fail(this);
				GLog.n(Messages.capitalize(Messages.get(Char.class, "kill", name())));
			}
		} else if (visibleFight) {
			if (enemy.sprite != null) {
				enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
			}
			Sample.INSTANCE.play(Assets.Sounds.MISS);
		}
	}

	public void rangedProc(Char enemy) {
		if (!Dungeon.level.water[enemy.pos]) {
			Buff.affect(enemy, FrostBurn.class).reignite(8f);
		}

		if (enemy.sprite != null && sprite != null) {
			Splash.at(enemy.sprite.center(), sprite.blood(), 5);
		}

		ArrayList<Integer> candidates = new ArrayList<>();
		boolean[] solid = Dungeon.level.solid;

		int[] neighbours = {enemy.pos + 1, enemy.pos - 1, enemy.pos + Dungeon.level.width(), enemy.pos - Dungeon.level.width()};
		for (int n : neighbours) {
			if (Dungeon.level.insideMap(n) && !solid[n] && Actor.findChar(n) == null) {
				candidates.add(n);
			}
		}

		if (!candidates.isEmpty()) {
			SmallDragon clone = spawn();
			clone.pos = Random.element(candidates);
			clone.state = clone.HUNTING;

			Dungeon.level.occupyCell(clone);

			GameScene.add(clone);
			if (clone.sprite != null) {
				clone.sprite.jump(pos, clone.pos, new Callback() {
					@Override
					public void call() {
					}
				});
			}
		}
	}

	private SmallDragon spawn() {
		SmallDragon clone = new SmallDragon();
		if (buff(Corruption.class) != null) {
			Buff.affect(clone, Corruption.class);
		}
		return clone;
	}

	private static final String COOLDOWN = "cooldown";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(COOLDOWN, rangedCooldown);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(COOLDOWN)) {
			rangedCooldown = bundle.getInt(COOLDOWN);
		}
	}

	public static class SmallDragon extends AbyssalMob {

		{
			spriteClass = AbyssSprites.SmallDragonSprite.class;

			HP = HT = 85;
			defenseSkill = 60;
			viewDistance = Light.DISTANCE;

			EXP = 5;
			maxLvl = -2;
			flying = true;

			properties.add(Property.DEMONIC);
			properties.add(Property.FIERY);
		}

		@Override
		public int attackSkill(Char target) {
			return 55 + abyssLevel() * 3;
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(25 + abyssLevel() * 9, 48 + abyssLevel() * 16);
		}

		@Override
		public int drRoll() {
			int n = 28 + abyssLevel() * 10;
			return super.drRoll() + Random.NormalIntRange(Math.round(0.2f * n), Math.round(0.8f * n));
		}
	}
}

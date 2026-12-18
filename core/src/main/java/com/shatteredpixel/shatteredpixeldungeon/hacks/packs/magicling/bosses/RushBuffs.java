// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StormCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.HalomethaneBurning;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.HalomethaneFire;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.HashSet;

public class RushBuffs {

	//damage taken multiplier of the Easy tier blessing, called from Mutation.damageTakenFactor
	public static float damageTakenFactor(Char ch) {
		return ch != null && ch.buff(BlessBossRushLow.class) != null ? 0.8f : 1f;
	}

	//Fork: actors/buffs/ClearBleesdGoodBuff/BlessBossRushLow.java
	//Granted on Easy difficulty (tier 1): reduces all damage taken by 20% forever.
	public static class BlessBossRushLow extends Buff {

		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0xFF5370);
		}

		@Override
		public String name() {
			return Messages.get(this, "name");
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc");
		}
	}

	//Fork: ChampionEnemy.Halo (part of Boss.RollCS pool in Boss Rush)
	public static class Halo extends ChampionEnemy {

		{
			color = 0x00FFFF;
			rays = 4;
			immunities.add(HalomethaneBurning.class);
			immunities.add(Burning.class);
		}

		@Override
		public void onAttackProc(Char enemy) {
			if (enemy != null && Random.Int(10) == 1) {
				Buff.affect(enemy, HalomethaneBurning.class).reignite(enemy);
			}
		}

		@Override
		public void detach() {
			if (target != null && Dungeon.level != null && (target.flying || !Dungeon.level.pit[target.pos])) {
				for (int i : PathFinder.NEIGHBOURS9) {
					int cell = target.pos + i;
					if (Dungeon.level.insideMap(cell) && !Dungeon.level.solid[cell]) {
						GameScene.add(Blob.seed(cell, 2, HalomethaneFire.class));
					}
				}
			}
			super.detach();
		}

		@Override
		public float meleeDamageFactor() {
			return 1.15f;
		}

		@Override
		public String name() {
			return Messages.get(this, "name");
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc");
		}
	}

	//Fork: ChampionEnemy.LongSider (Boss.RollEX pool, Hard and Nightmare tiers)
	public static class LongSider extends ChampionEnemy {

		{
			color = 0xFF00FF;
		}

		@Override
		public float meleeDamageFactor() {
			return 0.9f;
		}

		@Override
		public boolean canAttackWithExtraReach(Char enemy) {
			return target.fieldOfView != null && target.fieldOfView[enemy.pos]
					&& Dungeon.level.distance(target.pos, enemy.pos) <= 2
					&& new Ballistica(target.pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
		}

		@Override
		public void onAttackProc(Char enemy) {
			if (Random.Float() <= 0.1f) {
				Buff.prolong(enemy, Vertigo.class, 4f);
			}
		}
	}

	//Fork: ChampionEnemy.Sider. Its range check also fires the acid bolts, as in the fork.
	public static class Sider extends ChampionEnemy implements Hero.Doom {

		{
			color = 0xED186E;
		}

		int scount = 0;
		private static final String SCOUNT = "counts";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(SCOUNT, scount);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			scount = bundle.getInt(SCOUNT);
		}

		@Override
		public boolean canAttackWithExtraReach(Char enemy) {
			Ballistica attack = new Ballistica(target.pos, enemy.pos, Ballistica.PROJECTILE);
			if (attack.collisionPos == enemy.pos) {
				if (scount < Random.NormalIntRange(6, 24)) {
					if (Random.Float() < 0.1f) {
						switch (Random.NormalIntRange(0, 6)) {
							case 1: default:
								GameScene.add(Blob.seed(enemy.pos, 45, ToxicGas.class));
								break;
							case 2:
								GameScene.add(Blob.seed(enemy.pos, 45, CorrosiveGas.class));
								break;
							case 3:
								GameScene.add(Blob.seed(enemy.pos, 45, ConfusionGas.class));
								break;
							case 4:
								GameScene.add(Blob.seed(enemy.pos, 45, StormCloud.class));
								break;
						}
						Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
					}
					scount++;
					//the fork draws its own zap link here; a shadow bolt shows the same shot
					if (target.sprite != null && target.sprite.parent != null && target.sprite.visible) {
						MagicMissile.boltFromChar(target.sprite.parent, MagicMissile.SHADOW, target.sprite, enemy.pos, () -> {});
					}
					int dmg = Random.NormalIntRange(target.damageRoll() / 5 + 3, target.damageRoll() / 5 + 7);
					enemy.damage(dmg, new DarkBolt());
				}
			}
			return target.fieldOfView != null && target.fieldOfView[enemy.pos]
					&& Dungeon.level.distance(target.pos, enemy.pos) <= 3;
		}

		@Override
		public void onDeath() {
			Dungeon.fail(getClass());
			GLog.n(Messages.get(Sider.class, "ondeath"));
		}

		public static class DarkBolt {}
	}

	//Fork: ChampionEnemy.Middle
	public static class Middle extends ChampionEnemy {

		{
			color = 0xFF8000;
		}

		@Override
		public float meleeDamageFactor() {
			return 1.25f;
		}

		@Override
		public float damageTakenFactor() {
			return 0.9f;
		}
	}

	//Fork: ChampionEnemy.Big
	public static class Big extends ChampionEnemy {

		{
			color = 0xE61739;
		}

		private static final float CHANCE = 0.05f;

		@Override
		public float meleeDamageFactor() {
			return 1.30f;
		}

		@Override
		public void onAttackProc(Char enemy) {
			if (Random.Float() <= CHANCE) {
				Buff.affect(enemy, Bleeding.class).set(5);
			}
		}

		@Override
		public void detach() {
			if (Random.Float() <= CHANCE && target != null && Dungeon.level != null) {
				AlarmTrap alarm = new AlarmTrap();
				alarm.pos = target.pos;
				alarm.activate();
			}
			super.detach();
		}
	}

	//Internal marker of a rush floor boss: carries the Nightmare tier Terror immunity (fork Boss initializer)
	//and remembers that the boss already rolled its champion buffs when it noticed the hero (fork Boss.notice).
	public static class RushBoosted extends Buff {

		{
			revivePersists = true;
		}

		public boolean terrorImmune = false;
		public boolean rolled = false;

		private static final String TERROR = "terror_immune";
		private static final String ROLLED = "rolled";

		@Override
		public HashSet<Class> immunities() {
			HashSet<Class> set = super.immunities();
			if (terrorImmune) {
				set.add(Terror.class);
			}
			return set;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(TERROR, terrorImmune);
			bundle.put(ROLLED, rolled);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			terrorImmune = bundle.getBoolean(TERROR);
			rolled = bundle.getBoolean(ROLLED);
		}
	}
}

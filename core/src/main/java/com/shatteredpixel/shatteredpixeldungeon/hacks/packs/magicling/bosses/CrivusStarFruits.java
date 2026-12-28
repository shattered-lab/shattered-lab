// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SuperNovaTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items.CrivusFruitsFood;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal.ClearElemental;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a.JunglePoison;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a.LifeTreeSword;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.WildEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;

public class CrivusStarFruits extends Boss implements Hero.Doom {
	private static boolean second() { return Dungeon.level instanceof ForestHardBossLevel && forest().stage2; }
	private static boolean third() { return Dungeon.level instanceof ForestHardBossLevel && forest().stage3; }
	private static ForestHardBossLevel forest() { return (ForestHardBossLevel) Dungeon.level; }

	private int heroCooldown = 0;
	private int mobCooldown = 0;

	{
		spriteClass = CrivusStarFruitsSprite.class;

		HP = HT = 280;

		defenseSkill = 14;
		state = WANDERING;
		EXP = 20;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.BOSS);
		alignment = Alignment.ENEMY;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(7, 12);
	}

	@Override
	public int drRoll() {
		return Random.Int(4);
	}

	{
		immunities.add(Paralysis.class);
		immunities.add(Amok.class);
		immunities.add(Sleep.class);
		immunities.add(CorrosiveGas.class);
		immunities.add(ConfusionGas.class);
		immunities.add(Terror.class);
		immunities.add(Dread.class);
		immunities.add(Vertigo.class);
		immunities.add(Qliphoth.DiedBlobs.class);
		immunities.add(ToxicGas.class);
	}

	@Override
	public void damage(int dmg, Object src) {
		if (!(Dungeon.level instanceof ForestHardBossLevel)) {
			super.damage(dmg, src);
			return;
		}

		LockedFloor lock = Dungeon.hero().buff(LockedFloor.class);
		if (lock != null) {
			if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))
				LockedFloor.addTimeToAll(dmg);
			else
				LockedFloor.addTimeToAll(dmg * 1.5f);
		}

		if (second()) {
			float scaleFactor = AscensionChallenge.statModifier(this);
			int scaledDmg = Math.round(dmg / scaleFactor);
			if (scaledDmg >= 5) {
				scaledDmg = 4 + (int) (Math.sqrt(8 * (scaledDmg - 4) + 1) - 1) / 2;
			}
			dmg = (int) (scaledDmg * AscensionChallenge.statModifier(this));
		}

		super.damage(dmg, src);
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		if (!(Dungeon.level instanceof ForestHardBossLevel)) {
			return super.isInvulnerable(effect);
		}
		return !second();
	}

	@Override
	public void die(Object cause) {
		if (!(Dungeon.level instanceof ForestHardBossLevel)) {
			super.die(cause);
			return;
		}
		super.die(cause);

		int pos = 577;

		SuperNovaTracker nova = Buff.append(Dungeon.hero(), SuperNovaTracker.class);
		nova.pos = pos;
		GLog.w(Messages.get(CursedWand.class, "supernova"));

		if (Dungeon.level.heroFOV[pos]) {
			Sample.INSTANCE.play(Assets.Sounds.BONES);
		}
		for (Hero h : Party.heroes) {
			Purity potionOfPurityLing = h.belongings.getItem(Purity.class);
			if (potionOfPurityLing != null) potionOfPurityLing.detachAll(h.belongings.backpack);
		}

		Dungeon.level.unseal();
		GameScene.bossSlain();
		GLog.w(Messages.get(this, "dead"));
		Dungeon.level.drop(new CrystalKey(Dungeon.depth), pos - 1).sprite.drop();
		Dungeon.level.drop(new CrystalKey(Dungeon.depth), pos + 1).sprite.drop();
		Dungeon.level.drop(new IronKey(Dungeon.depth), pos - 2).sprite.drop();
		Dungeon.level.drop(new IronKey(Dungeon.depth), pos + 2).sprite.drop();

		Badges.validateBossSlain();
		Statistics.bossScores[0] += 2000;

		//35%
		if (Random.Float() >= 0.65f)
			Dungeon.level.drop(new LifeTreeSword(), pos).sprite.drop();

		//the fork drops no gold in Boss rush (CrivusStarFruits.java:174)
		if (!BossRush.rushFloor()) {
			Dungeon.level.drop(new Gold(200), pos);
		}
		Dungeon.level.drop(Generator.randomUsingDefaults(Generator.Category.FOOD), pos);
		Dungeon.level.drop(Generator.randomUsingDefaults(Generator.Category.FOOD), pos);

		Dungeon.level.drop(new PotionOfHaste(), pos);
		Dungeon.level.drop(new ElixirOfHoneyedHealing(), pos);
		Dungeon.level.drop(new WildEnergy(), pos);

		if (MazeTreasure.swordReward("shd_crivus"))
			Dungeon.level.drop(new JunglePoison(), pos).sprite.drop();
		int blobs = Random.chances(new float[] {0, 0, 6, 3, 1});
		for (int i = 0; i < blobs; i++) {
			int ofs;
			do {
				ofs = PathFinder.NEIGHBOURS8[Random.Int(6)];
			} while (!Dungeon.level.passable[pos + ofs]);
			Dungeon.level.drop(new CrivusFruitsFood(), pos + ofs).sprite.drop(pos);
		}

		int flakes = Random.chances(new float[] {0, 0, 6, 3, 1});
		for (int i = 0; i < flakes; i++) {
			int ofs;
			do {
				ofs = PathFinder.NEIGHBOURS8[Random.Int(6)];
			} while (!Dungeon.level.passable[pos + ofs]);
			Dungeon.level.drop(new CrivusFruitsFlake(), pos + ofs).sprite.drop(pos);
		}
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob instanceof ClearElemental || mob instanceof CrivusStarFruitsLasher) {
				mob.die(cause);
			}
		}

		for (Hero h : Party.heroes) Buff.detach(h, MindVision.class);
	}

	public static class DiedDamager extends Buff {
		@Override
		public boolean act() {
			if (target.alignment != Alignment.ENEMY) {
				detach();
			}
			spend(TICK);
			return true;
		}

		@Override
		public void detach() {
			super.detach();

			if (level instanceof ForestHardBossLevel && !third()) {
				for (Mob m : level.mobs.toArray(new Mob[0])) {
					if (m instanceof CrivusStarFruits) {
						m.damage(10, this);
					}
				}
			}
		}
	}

	@Override
	protected boolean act() {
		if (!(Dungeon.level instanceof ForestHardBossLevel)) {
			return super.act();
		}
		BossHealthBar.assignBoss(this);
		String[] TXT_RANDOM = {Messages.get(CrivusStarFruits.class, "goodbye_1"),
		    Messages.get(CrivusStarFruits.class, "goodbye_2"), Messages.get(CrivusStarFruits.class, "goodbye_3"),
		    Messages.get(CrivusStarFruits.class, "goodbye_4"), Messages.get(CrivusStarFruits.class, "goodbye_5"),
		    Messages.get(CrivusStarFruits.class, "goodbye_6"), Messages.get(CrivusStarFruits.class, "goodbye_7")};

		String[] DFR_RANDOM = {Messages.get(CrivusStarFruits.class, "dead_1"),
		    Messages.get(CrivusStarFruits.class, "dead_2"), Messages.get(CrivusStarFruits.class, "dead_3")};

		if (HP >= 93 && third()) {
			if (mobCooldown <= 0) {
				for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (mob.alignment != Alignment.ENEMY) {
						MagicMissile.boltFromChar(sprite.parent, MagicMissile.FIRE, sprite, mob.pos, new Callback() {
							@Override
							public void call() {
								mob.damage(damageRoll() * 2, this);
								yell(DFR_RANDOM[Random.Int(DFR_RANDOM.length)]);
							}
						});
					}
				}
				mobCooldown = 8;
			} else {
				mobCooldown--;
			}

			if (enemy != null && Party.isHero(enemy) && heroCooldown <= 0) {
				Char hit = enemy;
				MagicMissile.boltFromChar(sprite.parent, MagicMissile.FIRE, sprite, enemy.pos,
				    () -> hit.damage(damageRoll(), new DM100.LightningBolt()));
				heroCooldown = 16;
				yell(TXT_RANDOM[Random.Int(TXT_RANDOM.length)]);
			} else {
				heroCooldown--;
			}
		}

		alerted = false;
		super.act();
		state = PASSIVE;

		GameScene.add(Blob.seed(pos, second() ? 0 : 20, ConfusionGas.class));

		if (alignment == Alignment.NEUTRAL) {
			return true;
		}
		return super.act();
	}
	@Override
	public void beckon(int cell) {
		//do nothing
	}
	protected float focusCooldown = 0;
	public int count = Random.NormalIntRange(1, 2);
	protected boolean hasRaged = false;
	private static final String NUM_CONTS = "numConts";
	private static final String HAS_RAGED = "has_raged";

	private static String FOCUS_COOLDOWN = "focus_cooldown";

	private static String Cooldown = "cooldown";
	private static String CooldownX = "cooldown_x";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("guarded", alignment == Alignment.NEUTRAL);
		bundle.put(NUM_CONTS, count);
		bundle.put(HAS_RAGED, hasRaged);
		bundle.put(FOCUS_COOLDOWN, focusCooldown);

		bundle.put(Cooldown, heroCooldown);
		bundle.put(CooldownX, mobCooldown);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		count = bundle.getInt(NUM_CONTS);

		heroCooldown = bundle.getInt(Cooldown);
		mobCooldown = bundle.getInt(CooldownX);

		hasRaged = bundle.getBoolean(HAS_RAGED);
		focusCooldown = bundle.getInt(FOCUS_COOLDOWN);
		if (state != SLEEPING)
			BossHealthBar.assignBoss(this);
		if ((HP * 2 <= HT))
			BossHealthBar.bleed(true);

		alignment = bundle.getBoolean("guarded") ? Alignment.NEUTRAL : Alignment.ENEMY;
	}
	@Override
	public synchronized boolean isAlive() {
		if (!(Dungeon.level instanceof ForestHardBossLevel)) {
			return super.isAlive();
		}
		if (super.isAlive()) {
			return true;
		} else {
			if (!hasRaged) {
				triggerEnrage();
			}
			return !buffs(Rage.class).isEmpty() || !third();
		}
	}

	protected void triggerEnrage() {
		if (!hasRaged) {
			hasRaged = true;
			Buff.affect(this, Rage.class).setShield(80);
			forest().stage3 = true;
			if (Dungeon.level.heroFOV[pos]) {
				ScrollOfTeleportation.teleportToLocation(this, 577);
				GLog.n(Messages.get(this, "died"));
			}
			spend(TICK);
		}
	}

	public static class Rage extends ShieldBuff {
		{
			type = buffType.NEUTRAL;
			announced = true;
		}

		@Override
		public boolean act() {
			absorbDamage(0);

			if (shielding() <= 0) {
				target.die(null);
			}

			spend(TICK);

			return true;
		}

		@Override
		public int icon() {
			if (target == null) {
				return BuffIndicator.HEX;
			}
			return target.HP >= 93 ? BuffIndicator.CORRUPT : BuffIndicator.HEX;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0xFF4444);
		}

		@Override
		public String toString() {
			return Messages.get(this, "name");
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc");
		}

		{
			immunities.add(Terror.class);
		}
	}

	@Override
	public int defenseProc(Char enemy, int damage) {
		GameScene.add(Blob.seed(pos, 40, Qliphoth.DiedBlobs.class));
		return super.defenseProc(enemy, damage);
	}

	public void notice() {
		if (!(Dungeon.level instanceof ForestHardBossLevel)) {
			super.notice();
			return;
		}

		GLog.n(Messages.get(this, "notice"));
		GameScene.flash(0x8000cc00);
		Camera.main.shake(1f, 3f);

		for (Char ch : Actor.chars()) {
			if (ch instanceof DriedRose.GhostHero) {
				((DriedRose.GhostHero) ch).sayBoss();
			}
		}
	}

	@Override
	public void onDeath() {
		if (hasRaged) {
			GLog.n(Messages.get(this, "ondeath"));
		}

		Dungeon.fail(getClass());
	}
}

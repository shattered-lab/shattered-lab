/*
 * Shattered Lab, content pack "Re-ARranged: Archer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * What a potion injected into the arrow bag does to an enemy an arrow hits. The fork gave every potion
 * class a potionProc and potionGlowing method; here they are kept in one place so the game's potions stay
 * untouched. Differences from the fork: the storm cloud brew uses the game's StormCloud blob, potion of
 * magical sight gives a few turns of magical sight instead of the fork's search buff, and the lightning of
 * the shocking brew is drawn with the game's own lightning effect.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StormCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.AquaBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BlizzardBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.CausticBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.InfernalBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.UnstableBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDragonsBreath;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfEarthenArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShroudingFog;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfSnapFreeze;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStamina;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStormClouds;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.HolyDart;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GeyserTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class ArrowPotions {

	public static ItemSprite.Glowing glow(Potion p) {
		if (p instanceof PotionOfExperience) return new ItemSprite.Glowing(0xFFFF00);
		if (p instanceof PotionOfFrost) return new ItemSprite.Glowing(0x00E5FF);
		if (p instanceof PotionOfHaste) return new ItemSprite.Glowing(0xFFCF32);
		if (p instanceof PotionOfHealing) return new ItemSprite.Glowing(0x00FF00);
		if (p instanceof PotionOfInvisibility) return new ItemSprite.Glowing(0x0054A6);
		if (p instanceof PotionOfLevitation) return new ItemSprite.Glowing(0xFFFFFF);
		if (p instanceof PotionOfLiquidFlame) return new ItemSprite.Glowing(0xFFAA33);
		if (p instanceof PotionOfMindVision) return new ItemSprite.Glowing(0xFFC4E5);
		if (p instanceof PotionOfParalyticGas) return new ItemSprite.Glowing(0xFFFF60);
		if (p instanceof PotionOfPurity) return new ItemSprite.Glowing(0x73AB00);
		if (p instanceof PotionOfToxicGas) return new ItemSprite.Glowing(0x50FF60);
		if (p instanceof AquaBrew) return new ItemSprite.Glowing(0x15B8D9, 1.5f);
		if (p instanceof BlizzardBrew) return new ItemSprite.Glowing(0x17C3E6, 0.3f);
		if (p instanceof CausticBrew) return new ItemSprite.Glowing(0x404040);
		if (p instanceof InfernalBrew) return new ItemSprite.Glowing(0xF38B24, 0.3f);
		if (p instanceof ShockingBrew) return new ItemSprite.Glowing(0xFFFFFF, 0.3f);
		if (p instanceof UnstableBrew) return new ItemSprite.Glowing(0x999999);
		if (p instanceof PotionOfCleansing) return new ItemSprite.Glowing(0xFF4CD2);
		if (p instanceof PotionOfCorrosiveGas) return new ItemSprite.Glowing(0xFF8800);
		if (p instanceof PotionOfDivineInspiration) return new ItemSprite.Glowing(0xFFFF00, 0.5f);
		if (p instanceof PotionOfDragonsBreath) return new ItemSprite.Glowing(0xFFAA33, 0.5f);
		if (p instanceof PotionOfEarthenArmor) return new ItemSprite.Glowing(0x998F5C);
		if (p instanceof PotionOfMagicalSight) return new ItemSprite.Glowing(0xFFC4E5, 0.5f);
		if (p instanceof PotionOfShielding) return new ItemSprite.Glowing(0x00A0FF);
		if (p instanceof PotionOfShroudingFog) return new ItemSprite.Glowing(0x000000);
		if (p instanceof PotionOfSnapFreeze) return new ItemSprite.Glowing(0xB4E6BC);
		if (p instanceof PotionOfStamina) return new ItemSprite.Glowing(0xB4E6BC);
		if (p instanceof PotionOfStormClouds) return new ItemSprite.Glowing(0x0000FF);
		return null;
	}

	//the potions an unstable brew arrow picks from (the same list and weights as the brew itself)
	private static final Class<?>[] UNSTABLE = {PotionOfHealing.class, PotionOfMindVision.class, PotionOfFrost.class,
			PotionOfLiquidFlame.class, PotionOfToxicGas.class, PotionOfHaste.class, PotionOfInvisibility.class,
			PotionOfLevitation.class, PotionOfParalyticGas.class, PotionOfPurity.class, PotionOfExperience.class};
	private static final float[] UNSTABLE_WEIGHT = {3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1};

	public static void proc(Potion p, Hero hero, Char enemy, float damage) {
		if (p instanceof PotionOfExperience) {
			if (Char.hasProp(enemy, Char.Property.UNDEAD) || Char.hasProp(enemy, Char.Property.DEMONIC)) {
				enemy.damage(Random.NormalIntRange(10 + Dungeon.scalingDepth() / 3, 20 + Dungeon.scalingDepth() / 3), new HolyDart());
				enemy.sprite.emitter().start(ShadowParticle.UP, 0.05f, 10 + p.buffedLvl());
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
			}
		} else if (p instanceof PotionOfFrost) {
			Buff.affect(enemy, Chill.class, 4f);
			if (Random.Float() < 0.2f) {
				//delayed through an actor so that the freezing isn't broken by taking damage from the arrow
				new FlavourBuff() {
					{
						actPriority = VFX_PRIO;
					}

					public boolean act() {
						Buff.affect(target, Frost.class, Math.round(Frost.DURATION));
						return super.act();
					}
				}.attachTo(enemy);
			}
		} else if (p instanceof PotionOfHaste) {
			new FlavourBuff() {
				{
					actPriority = VFX_PRIO;
				}

				public boolean act() {
					if (hero.buff(BowWeapon.BowFatigue.class) != null) {
						hero.buff(BowWeapon.BowFatigue.class).detach();
					}
					return super.act();
				}
			}.attachTo(hero);
		} else if (p instanceof PotionOfHealing) {
			if (!Dungeon.isChallenged(Challenges.NO_HEALING)) {
				Buff.affect(hero, Healing.class).setHeal(Math.round(1 + damage * 0.4f), 0, 1);
			}
		} else if (p instanceof PotionOfInvisibility) {
			Buff.prolong(enemy, Blindness.class, 2f);
		} else if (p instanceof PotionOfLevitation) {
			Buff.prolong(enemy, Vertigo.class, 3f);
		} else if (p instanceof PotionOfLiquidFlame) {
			Buff.affect(enemy, Burning.class).reignite(enemy);
			enemy.sprite.emitter().burst(FlameParticle.FACTORY, 3);
		} else if (p instanceof PotionOfMindVision) {
			Buff.append(hero, TalismanOfForesight.CharAwareness.class, 50f).charID = enemy.id();
			Dungeon.observe();
			Dungeon.hero().checkVisibleMobs();
			GameScene.updateFog();
		} else if (p instanceof PotionOfParalyticGas) {
			Buff.prolong(enemy, Paralysis.class, 2f);
		} else if (p instanceof PotionOfPurity) {
			cleanseButHunger(hero, 2f);
		} else if (p instanceof PotionOfToxicGas) {
			Buff.affect(enemy, Poison.class).set(3 + Math.round(damage * 0.2f));
		} else if (p instanceof AquaBrew) {
			cloud(enemy.pos, StormCloud.class);
		} else if (p instanceof BlizzardBrew) {
			cloud(enemy.pos, Blizzard.class);
		} else if (p instanceof InfernalBrew) {
			cloud(enemy.pos, Inferno.class);
		} else if (p instanceof CausticBrew) {
			PathFinder.buildDistanceMap(enemy.pos, BArray.not(Dungeon.level.solid, null), 2);
			for (int i = 0; i < PathFinder.distance.length; i++) {
				if (PathFinder.distance[i] < Integer.MAX_VALUE) {
					Splash.at(i, 0x000000, 5);
					Char ch = Actor.findChar(i);
					if (ch != null && ch.alignment != Char.Alignment.ALLY) {
						Buff.affect(ch, Ooze.class).set(Ooze.DURATION);
					}
				}
			}
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		} else if (p instanceof ShockingBrew) {
			if (!enemy.isImmune(Electricity.class)) {
				enemy.damage(Hero.heroDamageIntRange(Math.round(damage * 0.2f), Math.round(damage * 0.6f)), new Electricity());
			}
			thunderEffect(enemy);
		} else if (p instanceof UnstableBrew) {
			Class<?> pick = UNSTABLE[0];
			float[] weights = UNSTABLE_WEIGHT.clone();
			if (Dungeon.isChallenged(Challenges.NO_HEALING)) weights[0] = 0;
			float total = 0;
			for (float w : weights) total += w;
			float roll = Random.Float(total);
			for (int i = 0; i < weights.length; i++) {
				roll -= weights[i];
				if (roll < 0) {
					pick = UNSTABLE[i];
					break;
				}
			}
			Potion random = (Potion) Reflection.newInstance(pick);
			if (random != null) proc(random, hero, enemy, damage);
		} else if (p instanceof PotionOfCleansing) {
			Buff.prolong(hero, MagicImmune.class, 4f);
		} else if (p instanceof PotionOfCorrosiveGas) {
			Buff.affect(enemy, Corrosion.class).set(3f, 2 + Math.round(damage * 0.15f));
		} else if (p instanceof PotionOfDivineInspiration) {
			if (enemy instanceof Mob && ((Mob) enemy).EXP > 0 && ((Mob) enemy).maxLvl > hero.lvl) {
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(((Mob) enemy).EXP), FloatingText.EXPERIENCE);
				hero.earnExp(((Mob) enemy).EXP, PotionOfExperience.class);
			}
		} else if (p instanceof PotionOfDragonsBreath) {
			int burnDamage = Random.NormalIntRange(1, 3 + Dungeon.scalingDepth() / 4);
			if (burnDamage > 0) {
				enemy.damage(burnDamage, Blazing.class);
			}
			Buff.affect(enemy, Burning.class).reignite(enemy);
		} else if (p instanceof PotionOfEarthenArmor) {
			Barkskin.conditionallyAppend(hero, hero.lvl / 2, 3);
			hero.sprite.centerEmitter().burst(MagicMissile.EarthParticle.ATTRACT, 5);
		} else if (p instanceof PotionOfMagicalSight) {
			Buff.prolong(hero, MagicalSight.class, 3f);
		} else if (p instanceof PotionOfShielding) {
			if (!Dungeon.isChallenged(Challenges.NO_HEALING)) {
				Buff.affect(hero, Barrier.class).setShield(5 + hero.HT / 10);
			}
		} else if (p instanceof PotionOfShroudingFog) {
			new FlavourBuff() {
				{
					actPriority = VFX_PRIO;
				}

				public boolean act() {
					Buff.affect(hero, Invisibility.class, 1f);
					return super.act();
				}
			}.attachTo(hero);
		} else if (p instanceof PotionOfSnapFreeze) {
			new FlavourBuff() {
				{
					actPriority = VFX_PRIO;
				}

				public boolean act() {
					Buff.affect(target, Frost.class, Math.round(Frost.DURATION / 2));
					return super.act();
				}
			}.attachTo(enemy);
		} else if (p instanceof PotionOfStamina) {
			Buff.affect(hero, Stamina.class, 3f);
		} else if (p instanceof PotionOfStormClouds) {
			GeyserTrap geyser = new GeyserTrap();
			geyser.pos = enemy.pos;
			geyser.source = p;

			int heroPos = hero == null ? enemy.pos : hero.pos;
			if (heroPos != enemy.pos) {
				Ballistica aim = new Ballistica(heroPos, enemy.pos, Ballistica.STOP_TARGET);
				if (aim.path.size() > aim.dist + 1) {
					geyser.centerKnockBackDirection = aim.path.get(aim.dist + 1);
				}
			}
			geyser.activate();
		}
	}

	//a cloud of a gas on the enemy's cell and around it
	private static void cloud(int cell, Class<? extends Blob> type) {
		int centerVolume = 60;
		for (int i : PathFinder.NEIGHBOURS8) {
			if (!Dungeon.level.solid[cell + i]) {
				GameScene.add(Blob.seed(cell + i, 60, type));
			} else {
				centerVolume += 60;
			}
		}
		GameScene.add(Blob.seed(cell, centerVolume, type));
	}

	public static void thunderEffect(Char target) {
		if (target == null || target.sprite == null) return;
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		target.sprite.parent.add(new Lightning(target.pos - Dungeon.level.width(), target.pos, null));
		target.sprite.flash();
	}

	//removes bad effects but keeps hunger, and grants a short immunity to new ones
	private static void cleanseButHunger(Char ch, float duration) {
		for (Buff b : ch.buffs()) {
			if (b.type == Buff.buffType.NEGATIVE
					&& !(b instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff)
					&& !(b instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory)
					&& !(b instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger)) {
				b.detach();
			}
		}
		Buff.prolong(ch, PotionOfCleansing.Cleanse.class, duration);
	}
}

/*
 * Shattered Lab, content pack "RKPD2: Rat King".
 * Ported from Rat King Pixel Dungeon (rkpd2) by Zrp200 (GPLv3), based on Shattered Pixel Dungeon by Evan
 * Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Rat King's second armor ability, Wrath: chains a smoke-bomb blink (up to 6 tiles), a 360-degree
 * shockwave, an elemental blast from the hero's staff, and spectral blades at every visible enemy,
 * with self-contained helpers ported to SPD 4.0.2 and a save-safe Sequence buff so saving and loading
 * mid-sequence resumes cleanly.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Combo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorrosion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorruption;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfPrismaticLight;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfTransfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Shuriken;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.HashMap;
import java.util.HashSet;

public class Wrath extends ArmorAbility {

	private static final float JUMP_DELAY = 2f;
	private static final int BLINK_RANGE = 6;
	private static final Item BLADE_PROTO = new Shuriken();

	private static final HashMap<Class<? extends Wand>, Integer> BLAST_EFFECTS = new HashMap<>();
	private static final HashMap<Class<? extends Wand>, Float> BLAST_DAMAGE = new HashMap<>();
	static {
		BLAST_EFFECTS.put(WandOfMagicMissile.class,   MagicMissile.MAGIC_MISS_CONE);
		BLAST_EFFECTS.put(WandOfLightning.class,      MagicMissile.SPARK_CONE);
		BLAST_EFFECTS.put(WandOfDisintegration.class, MagicMissile.PURPLE_CONE);
		BLAST_EFFECTS.put(WandOfFireblast.class,      MagicMissile.FIRE_CONE);
		BLAST_EFFECTS.put(WandOfCorrosion.class,      MagicMissile.CORROSION_CONE);
		BLAST_EFFECTS.put(WandOfBlastWave.class,      MagicMissile.FORCE_CONE);
		BLAST_EFFECTS.put(WandOfLivingEarth.class,    MagicMissile.EARTH_CONE);
		BLAST_EFFECTS.put(WandOfFrost.class,          MagicMissile.FROST_CONE);
		BLAST_EFFECTS.put(WandOfPrismaticLight.class, MagicMissile.RAINBOW_CONE);
		BLAST_EFFECTS.put(WandOfWarding.class,        MagicMissile.WARD_CONE);
		BLAST_EFFECTS.put(WandOfTransfusion.class,    MagicMissile.BLOOD_CONE);
		BLAST_EFFECTS.put(WandOfCorruption.class,     MagicMissile.SHADOW_CONE);
		BLAST_EFFECTS.put(WandOfRegrowth.class,       MagicMissile.FOLIAGE_CONE);

		BLAST_DAMAGE.put(WandOfMagicMissile.class,     0.5f);
		BLAST_DAMAGE.put(WandOfLightning.class,        1f);
		BLAST_DAMAGE.put(WandOfDisintegration.class,   1f);
		BLAST_DAMAGE.put(WandOfFireblast.class,        1f);
		BLAST_DAMAGE.put(WandOfCorrosion.class,        0f);
		BLAST_DAMAGE.put(WandOfBlastWave.class,        0.67f);
		BLAST_DAMAGE.put(WandOfLivingEarth.class,      0.5f);
		BLAST_DAMAGE.put(WandOfFrost.class,            1f);
		BLAST_DAMAGE.put(WandOfPrismaticLight.class,   0.67f);
		BLAST_DAMAGE.put(WandOfWarding.class,          0f);
		BLAST_DAMAGE.put(WandOfTransfusion.class,      0f);
		BLAST_DAMAGE.put(WandOfCorruption.class,       0f);
		BLAST_DAMAGE.put(WandOfRegrowth.class,         0f);
	}

	{
		baseChargeUse = 70f;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(SmokeBomb.class, "prompt");
	}

	@Override
	public boolean useTargeting() {
		return false;
	}

	@Override
	public int icon() {
		return RatKingClass.ICONS + RatKingSheet.ICON_WRATH;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.AFTERSHOCK, Talent.RAT_BLAST, Talent.SMOKE_AND_MIRRORS, Talent.SEA_OF_BLADES};
	}

	public static boolean isShadowStep(Hero hero) {
		return hero != null && hero.hasTalent(Talent.SMOKE_AND_MIRRORS) && hero.invisible > 0;
	}

	@Override
	public boolean isTracked(Hero hero) {
		if (hero != null && hero.buff(HastyRetreatDelay.class) != null) return true;
		for (Char ch : Actor.chars()) {
			if (ch instanceof RatStatue) return true;
		}
		return false;
	}

	@Override
	public float chargeUse(Hero hero) {
		float chargeUse = baseChargeUse;
		if (isShadowStep(hero)) {
			//shadow step: reduced charge use by 16%/30%/41%/50%
			chargeUse *= (float) Math.pow(0.84, hero.pointsInTalent(Talent.SMOKE_AND_MIRRORS));
		}
		return chargeUse;
	}

	@Override
	public String shortDesc() {
		if (isShadowStep(Dungeon.hero())) return Messages.get(this, "desc_shadow_step");
		return super.shortDesc();
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		if (target == null) return;
		if (hero.buff(Sequence.class) != null) return;

		boolean shadowStep = isShadowStep(hero);
		boolean didBlink;

		//self-targeting skips the blink and shockwave when not shadow-stepping
		if (!shadowStep && target == hero.pos) {
			didBlink = false;
		} else {
			if (!isValidTarget(hero, target, BLINK_RANGE)) return;

			if (!shadowStep) {
				blindAdjacentMobs(hero);
				doBodyReplacement(hero);
			}
			throwSmokeBomb(hero, target);

			if (shadowStep) {
				//shadow step: instant blink at reduced charge cost, stays invisible
				armor.charge -= chargeUse(hero);
				Item.updateQuickslot();
				hero.next();
				return;
			}
			didBlink = true;
		}

		Invisibility.dispel();
		hero.busy();

		Sequence seq = Buff.affect(hero, Sequence.class);
		seq.start(armor, didBlink);
	}

	//---------------- Stage 0: Smoke Bomb helpers ----------------

	private static boolean isValidTarget(Hero hero, int target, int limit) {
		if (target != hero.pos && hero.rooted) {
			PixelScene.shake(1, 1f);
			return false;
		}

		PathFinder.buildDistanceMap(hero.pos, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null), limit);

		if (PathFinder.distance[target] == Integer.MAX_VALUE
				|| !Dungeon.level.heroFOV[target]
				|| (target != hero.pos && Actor.findChar(target) != null)) {
			GLog.w(Messages.get(SmokeBomb.class, "fov"));
			return false;
		}
		return true;
	}

	private static void blindAdjacentMobs(Hero hero) {
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (Dungeon.level.adjacent(mob.pos, hero.pos) && mob.alignment != Char.Alignment.ALLY) {
				Buff.prolong(mob, Blindness.class, Blindness.DURATION / 2f);
				if (mob.state == mob.HUNTING) mob.state = mob.WANDERING;
				if (mob.sprite != null) {
					mob.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 4);
				}
			}
		}
	}

	private static void doBodyReplacement(Hero hero) {
		if (!hero.hasTalent(Talent.SMOKE_AND_MIRRORS)) return;
		for (Char ch : Actor.chars()) {
			if (ch instanceof RatStatue) {
				ch.die(null);
			}
		}

		RatStatue statue = new RatStatue();
		statue.pos = hero.pos;
		GameScene.add(statue);
		Dungeon.level.occupyCell(statue);
	}

	private static void throwSmokeBomb(Hero hero, int target) {
		CellEmitter.get(hero.pos).burst(Speck.factory(Speck.WOOL), 10);
		ScrollOfTeleportation.appear(hero, target);
		Sample.INSTANCE.play(Assets.Sounds.PUFF);
		Dungeon.level.occupyCell(hero);
		Dungeon.observe();
		GameScene.updateFog();
	}

	private static void applyHastyRetreat(Hero hero) {
		int pts = hero.pointsInTalent(Talent.SMOKE_AND_MIRRORS);
		if (pts <= 0) return;
		//effectively 1/2/3/4 turns of haste and invisibility
		float duration = 0.67f + pts;
		Buff.affect(hero, Haste.class, duration);
		Buff.affect(hero, Invisibility.class, duration);
	}

	//picks the cardinal direction with the most room so 360-degree cones are never clipped near map borders
	private static Ballistica longestCardinalRay(Hero hero) {
		int w = Dungeon.level.width();
		int h = Dungeon.level.height();
		int x = hero.pos % w;
		int y = hero.pos / w;

		if (Math.max(x, w - x) >= Math.max(y, h - y)) {
			return new Ballistica(hero.pos, x > w / 2 ? hero.pos - 1 : hero.pos + 1, Ballistica.WONT_STOP);
		} else {
			return new Ballistica(hero.pos, y > h / 2 ? hero.pos - w : hero.pos + w, Ballistica.WONT_STOP);
		}
	}

	//probabilistic rounding (rkpd2's Random.round): 1.5 rounds to 1 or 2 with equal chance
	private static int roundRandom(float v) {
		int base = (int) Math.floor(v);
		return Random.Float() < (v - base) ? base + 1 : base;
	}

	//---------------- Stage 1: 360-degree Shockwave ----------------

	private static void doShockwave(final Hero hero, final Sequence seq) {
		hero.busy();

		int maxDist = roundRandom((2 + hero.pointsInTalent(Talent.AFTERSHOCK)) / 2f);
		Ballistica aim = longestCardinalRay(hero);
		int dist = Math.min(aim.dist, maxDist);

		final ConeAOE cone = new ConeAOE(aim, dist, 360, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);

		Callback onHit = new Callback() {
			@Override
			public void call() {
				if (seq.target != hero || !hero.isAlive()) {
					seq.abort();
					return;
				}
				int aftershock = hero.pointsInTalent(Talent.AFTERSHOCK);
				for (int cell : cone.cells) {
					Char ch = Actor.findChar(cell);
					if (ch != null && ch.alignment != hero.alignment) {
						int scalingStr = hero.STR() - 10;
						int damage = Hero.heroDamageIntRange(5 + scalingStr, 10 + 2 * scalingStr);
						float modifier = 1f + 0.15f * aftershock;
						damage = Math.round(damage * modifier);
						damage -= ch.drRoll();

						if (Random.Int(10) < 2 * aftershock) {
							boolean wasEnemy = ch.alignment == Char.Alignment.ENEMY
									|| (ch instanceof Mimic && ch.alignment == Char.Alignment.NEUTRAL);
							damage = hero.attackProc(ch, damage);
							ch.damage(damage, hero);
							if (RatKing.isSub(hero.subClass, HeroSubClass.GLADIATOR) && wasEnemy) {
								Buff.affect(hero, Combo.class).hit(ch);
							}
						} else {
							ch.damage(damage, hero);
						}

						if (ch.isAlive()) {
							if (Random.Int(5) < aftershock) {
								Buff.affect(ch, Paralysis.class, 5f);
								Buff.affect(ch, StunHold.class, 0f);
							} else {
								Buff.affect(ch, Cripple.class, 5f);
							}
						}
					}
				}
				seq.stage = Sequence.STAGE_BLAST;
				seq.advance();
			}
		};

		if (hero.sprite == null || hero.sprite.parent == null) {
			onHit.call();
			return;
		}

		for (Ballistica ray : cone.outerRays) {
			((MagicMissile) hero.sprite.parent.recycle(MagicMissile.class)).reset(
					MagicMissile.FORCE_CONE,
					hero.sprite,
					ray.path.get(ray.dist),
					null
			);
		}

		hero.sprite.zap(hero.pos);
		Sample.INSTANCE.playDelayed(Assets.Sounds.BLAST, 0.125f, 1f, 0.5f);
		PixelScene.shake(2, 0.5f);

		int timingIdx = Math.min(Math.max(1, dist * 2 / 3), cone.coreRay.path.size() - 1);
		MagicMissile.boltFromChar(
				hero.sprite.parent,
				MagicMissile.FORCE_CONE,
				hero.sprite,
				cone.coreRay.path.get(timingIdx),
				onHit
		);
	}

	//---------------- Stage 2: Elemental Blast ----------------

	@SuppressWarnings("unchecked")
	private static void doBlast(final Hero hero, final Sequence seq) {
		Class<? extends Wand> wandCls = null;
		MagesStaff staff = hero.belongings.getItem(MagesStaff.class);
		if (staff != null) {
			wandCls = staff.wandClass();
		}

		if (wandCls == null) {
			seq.didBlast = false;
			seq.stage = Sequence.STAGE_BLADES;
			seq.advance();
			return;
		}

		//content pack wand blasts like the vanilla wand it extends, else like magic missile
		while (!BLAST_EFFECTS.containsKey(wandCls)
				&& Wand.class.isAssignableFrom(wandCls.getSuperclass())
				&& wandCls.getSuperclass() != Wand.class) {
			wandCls = (Class<? extends Wand>) wandCls.getSuperclass();
		}
		if (!BLAST_EFFECTS.containsKey(wandCls)) wandCls = WandOfMagicMissile.class;

		final int ratBlast = hero.pointsInTalent(Talent.RAT_BLAST);
		final int aoeSize = 4 + ratBlast;

		int projectileProps = Ballistica.STOP_SOLID | Ballistica.STOP_TARGET;
		if (wandCls == WandOfDisintegration.class) {
			projectileProps = Ballistica.STOP_TARGET;
		} else if (wandCls == WandOfFireblast.class) {
			projectileProps = projectileProps | Ballistica.IGNORE_SOFT_SOLID;
		} else if (wandCls == WandOfWarding.class) {
			projectileProps = Ballistica.STOP_TARGET;
		}

		Ballistica aim = longestCardinalRay(hero);
		final ConeAOE aoe = new ConeAOE(aim, aoeSize, 360, projectileProps);
		final float effectMulti = 1f + 0.25f * ratBlast;
		final Class<? extends Wand> finalWandCls = wandCls;

		seq.didBlast = true;
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.5f);

		Callback onHit = new Callback() {
			@Override
			public void call() {
				if (seq.target != hero || !hero.isAlive()) {
					seq.abort();
					return;
				}
				int charsHit = 0;
				Freezing freeze = (Freezing) Dungeon.level.blobs.get(Freezing.class);
				Fire fire = (Fire) Dungeon.level.blobs.get(Fire.class);

				for (int cell : aoe.cells) {
					//cell effects
					if (finalWandCls == WandOfLightning.class) {
						if (Dungeon.level.water[cell]) {
							GameScene.add(Blob.seed(cell, 4, Electricity.class));
						}
					} else if (finalWandCls == WandOfFireblast.class) {
						if (Dungeon.level.map[cell] == Terrain.DOOR) {
							Level.set(cell, Terrain.OPEN_DOOR);
							GameScene.updateMap(cell);
						}
						if (freeze != null) {
							freeze.clear(cell);
						}
						if (Dungeon.level.flamable[cell]) {
							GameScene.add(Blob.seed(cell, 4, Fire.class));
						}
					} else if (finalWandCls == WandOfFrost.class) {
						if (fire != null) {
							fire.clear(cell);
						}
					} else if (finalWandCls == WandOfPrismaticLight.class) {
						for (int n : PathFinder.NEIGHBOURS9) {
							int c = cell + n;
							if (!Dungeon.level.insideMap(c)) continue;
							if (Dungeon.level.discoverable[c]) {
								Dungeon.level.mapped[c] = true;
							}
							int terr = Dungeon.level.map[c];
							if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {
								Dungeon.level.discover(c);
								GameScene.discoverTile(c, terr);
								ScrollOfMagicMapping.discover(c);
							}
						}
					} else if (finalWandCls == WandOfRegrowth.class) {
						int t = Dungeon.level.map[cell];
						if (Random.Float() < 0.33f * effectMulti) {
							if ((t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMBERS
									|| t == Terrain.GRASS || t == Terrain.FURROWED_GRASS)
									&& Dungeon.level.plants.get(cell) == null) {
								Level.set(cell, Terrain.HIGH_GRASS);
								GameScene.updateMap(cell);
							}
						}
					}

					//damage
					Char mob = Actor.findChar(cell);
					int damage = Math.round(Hero.heroDamageIntRange(15, 25)
							* effectMulti
							* BLAST_DAMAGE.get(finalWandCls));

					if (mob != null && damage > 0 && mob.alignment != Char.Alignment.ALLY) {
						mob.damage(damage, Reflection.newInstance(finalWandCls));
						charsHit++;
					}

					//other char effects
					if (mob != null && mob != hero) {
						if (finalWandCls == WandOfLightning.class) {
							if (mob.isAlive() && mob.alignment != Char.Alignment.ALLY) {
								Buff.affect(mob, Paralysis.class, effectMulti * Paralysis.DURATION / 2);
							}
						} else if (finalWandCls == WandOfFireblast.class) {
							if (mob.isAlive() && mob.alignment != Char.Alignment.ALLY) {
								Buff.affect(mob, Burning.class).reignite(mob);
							}
						} else if (finalWandCls == WandOfCorrosion.class) {
							if (mob.isAlive() && mob.alignment != Char.Alignment.ALLY) {
								Buff.affect(mob, Corrosion.class).set(4, Math.round(6 * effectMulti));
								charsHit++;
							}
						} else if (finalWandCls == WandOfBlastWave.class) {
							if (mob.alignment != Char.Alignment.ALLY) {
								Ballistica kbAim = new Ballistica(hero.pos, mob.pos, Ballistica.WONT_STOP);
								int knockback = aoeSize + 1 - (int) Dungeon.level.trueDistance(hero.pos, mob.pos);
								knockback = (int) (knockback * effectMulti);
								WandOfBlastWave.throwChar(mob,
										new Ballistica(mob.pos, kbAim.collisionPos, Ballistica.MAGIC_BOLT),
										knockback,
										true,
										true,
										new Wrath());
							}
						} else if (finalWandCls == WandOfFrost.class) {
							if (mob.isAlive() && mob.alignment != Char.Alignment.ALLY) {
								Buff.affect(mob, Frost.class, effectMulti * Frost.DURATION);
							}
						} else if (finalWandCls == WandOfPrismaticLight.class) {
							if (mob.isAlive() && mob.alignment != Char.Alignment.ALLY) {
								Buff.prolong(mob, Blindness.class, effectMulti * Blindness.DURATION / 2);
								charsHit++;
							}
						} else if (finalWandCls == WandOfWarding.class) {
							if (mob instanceof WandOfWarding.Ward) {
								((WandOfWarding.Ward) mob).wandHeal(0, effectMulti);
								charsHit++;
							}
						} else if (finalWandCls == WandOfTransfusion.class) {
							if (mob.alignment == Char.Alignment.ALLY || mob.buff(Charm.class) != null) {
								int healing = Math.round(10 * effectMulti);
								int shielding = (mob.HP + healing) - mob.HT;
								if (shielding > 0) {
									healing -= shielding;
									Buff.affect(mob, Barrier.class).setShield(shielding);
								} else {
									shielding = 0;
								}
								mob.HP += healing;
								if (mob.sprite != null) {
									mob.sprite.emitter().burst(Speck.factory(Speck.HEALING), 4);
									if (healing > 0) {
										mob.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(healing), FloatingText.HEALING);
									}
									if (shielding > 0) {
										mob.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shielding), FloatingText.SHIELDING);
									}
								}
							} else {
								if (!mob.properties().contains(Char.Property.UNDEAD)) {
									Charm charm = Buff.affect(mob, Charm.class, effectMulti * Charm.DURATION / 2f);
									charm.object = hero.id();
									charm.ignoreHeroAllies = true;
									if (mob.sprite != null) {
										mob.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.2f, 3);
									}
								} else {
									int undeadDmg = Math.round(Hero.heroDamageIntRange(15, 25) * effectMulti);
									mob.damage(undeadDmg, Reflection.newInstance(finalWandCls));
									if (mob.sprite != null) {
										mob.sprite.emitter().start(ShadowParticle.UP, 0.05f, 10);
									}
								}
							}
							charsHit++;
						} else if (finalWandCls == WandOfCorruption.class) {
							if (mob.isAlive() && mob.alignment != Char.Alignment.ALLY) {
								Buff.prolong(mob, Amok.class, effectMulti * 5f);
								charsHit++;
							}
						} else if (finalWandCls == WandOfRegrowth.class) {
							if (mob.alignment != Char.Alignment.ALLY) {
								Buff.prolong(mob, Roots.class, effectMulti * Roots.DURATION);
								charsHit++;
							}
						}
					}
				}

				//self-effects
				if (finalWandCls == WandOfMagicMissile.class) {
					Buff.affect(hero, Recharging.class, effectMulti * Recharging.DURATION / 2f);
					SpellSprite.show(hero, SpellSprite.CHARGE);
				} else if (finalWandCls == WandOfLivingEarth.class && charsHit > 0) {
					for (Mob m : Dungeon.level.mobs) {
						if (m instanceof WandOfLivingEarth.EarthGuardian) {
							((WandOfLivingEarth.EarthGuardian) m).setInfo(hero, 0, Math.round(effectMulti * charsHit * 5));
							if (m.sprite != null) {
								m.sprite.centerEmitter().burst(MagicMissile.EarthParticle.ATTRACT, 8 + charsHit);
							}
							break;
						}
					}
				} else if (finalWandCls == WandOfFrost.class) {
					if (hero.buff(Burning.class) != null) {
						hero.buff(Burning.class).detach();
					}
				} else if (finalWandCls == WandOfPrismaticLight.class) {
					if (Dungeon.isChallenged(Challenges.DARKNESS)) {
						Buff.prolong(hero, Light.class, effectMulti * 10f);
					} else {
						Buff.prolong(hero, Light.class, effectMulti * 50f);
					}
				}

				//Rat Blast shielding: 2.5/5/7.5/10 per char hit, max 5/6/7/8 chars (matches 4.0.2 Reactive Barrier)
				charsHit = Math.min(4 + ratBlast, charsHit);
				if (charsHit > 0 && ratBlast > 0) {
					int shielding = Math.round(charsHit * 2.5f * ratBlast);
					if (hero.sprite != null) {
						hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shielding), FloatingText.SHIELDING);
					}
					Buff.affect(hero, Barrier.class).setShield(shielding);
				}

				seq.stage = Sequence.STAGE_BLADES;
				seq.advance();
			}
		};

		if (hero.sprite == null || hero.sprite.parent == null) {
			onHit.call();
			return;
		}

		for (Ballistica ray : aoe.outerRays) {
			((MagicMissile) hero.sprite.parent.recycle(MagicMissile.class)).reset(
					BLAST_EFFECTS.get(wandCls),
					hero.sprite,
					ray.path.get(ray.dist),
					null
			);
		}

		((MagicMissile) hero.sprite.parent.recycle(MagicMissile.class)).reset(
				BLAST_EFFECTS.get(wandCls),
				hero.sprite,
				aim.path.get(Math.min(aoeSize / 2, aim.path.size() - 1)),
				onHit
		);
		hero.sprite.operate(hero.pos);
		hero.busy();
	}

	//---------------- Stage 3: Spectral Blades ----------------

	private static Char findBladeTarget(Ballistica path, Hero hero, int wallPenetration, HashSet<Char> existingTargets) {
		for (int cell : path.path) {
			Char ch = Actor.findChar(cell);
			if (ch != null) {
				if (ch == hero || existingTargets.contains(ch)
						|| ch.alignment == Char.Alignment.ALLY || ch instanceof NPC) {
					continue;
				} else {
					return ch;
				}
			}
			if (Dungeon.level.solid[cell] && --wallPenetration < 0) return null;
		}
		return null;
	}

	private static void doSpectralBlades(final Hero hero, final Sequence seq) {
		if (hero.fieldOfView == null || hero.fieldOfView.length != Dungeon.level.length()) {
			hero.fieldOfView = new boolean[Dungeon.level.length()];
			Dungeon.level.updateFieldOfView(hero, hero.fieldOfView);
		}
		final int sea = hero.pointsInTalent(Talent.SEA_OF_BLADES);
		final int wallPenetration = 2 * sea;
		final HashSet<Char> targets = new HashSet<>();

		Ballistica b = longestCardinalRay(hero);
		ConeAOE cone = new ConeAOE(b, 360);
		for (Ballistica ray : cone.rays) {
			Char toAdd = findBladeTarget(ray, hero, wallPenetration, targets);
			if (toAdd != null && toAdd.isAlive() && hero.fieldOfView[toAdd.pos]) {
				targets.add(toAdd);
			}
		}

		if (targets.isEmpty()) {
			seq.didBlades = false;
			seq.stage = Sequence.STAGE_FINISH;
			seq.advance();
			return;
		}

		seq.didBlades = true;

		//1x/1.5x/2x/2.5x/3x total effectiveness, capped at 1x per target
		final float mult = Math.min(1f, (1f + 0.5f * sea) / targets.size());
		final float accMulti = 1f + 0.25f * sea;

		if (hero.sprite == null || hero.sprite.parent == null) {
			for (Char ch : targets) {
				strikeBlade(hero, ch, mult, accMulti, sea);
			}
			seq.stage = Sequence.STAGE_FINISH;
			seq.advance();
			return;
		}

		//turn towards the average position of all enemies being targeted
		Point sum = new Point();
		for (Char ch : targets) sum.offset(Dungeon.level.cellToPoint(ch.pos));
		sum.scale(1f / targets.size());

		final HashSet<Callback> callbacks = new HashSet<>();
		hero.sprite.zap(Dungeon.level.pointToCell(sum), new Callback() {
			@Override
			public void call() {
				if (seq.target != hero || !hero.isAlive()) {
					seq.abort();
					return;
				}
				for (final Char ch : targets) {
					Callback cb = new Callback() {
						@Override
						public void call() {
							if (seq.target != hero || !hero.isAlive()) {
								callbacks.remove(this);
								return;
							}
							if (ch.isAlive()) {
								strikeBlade(hero, ch, mult, accMulti, sea);
							}
							callbacks.remove(this);
							if (callbacks.isEmpty()) {
								seq.stage = Sequence.STAGE_FINISH;
								seq.advance();
							}
						}
					};
					MissileSprite m = (MissileSprite) hero.sprite.parent.recycle(MissileSprite.class);
					m.reset(hero.sprite, ch.pos, BLADE_PROTO, cb);
					m.hardlight(0.6f, 1f, 1f);
					m.alpha(0.8f);
					callbacks.add(cb);
				}
				hero.busy();
			}
		});
		hero.busy();
	}

	private static void strikeBlade(Hero hero, Char ch, float mult, float accMulti, int sea) {
		float procMod = mult * (sea >= 4 ? 1.1f : 1f);
		SeaOfBladesTracker tracker = Buff.affect(hero, SeaOfBladesTracker.class, 0f);
		tracker.effectiveness = mult;
		tracker.bowChecked = false;
		boolean hit;
		try {
			hit = hero.attack(ch, mult, 0, accMulti);
		} finally {
			SeaOfBladesTracker active = hero.buff(SeaOfBladesTracker.class);
			if (active != null) active.detach();
		}
		if (hit && RatKing.isSub(hero.subClass, HeroSubClass.GLADIATOR)
				&& Random.Float() < procMod) {
			Buff.affect(hero, Combo.class).hit(ch);
		}
	}

	//called from RatKingClass.attackProc during a Spectral Blades hit; keeps SeaOfBladesTracker
	//attached so Weapon.proc (which runs right after Talent.onAttackProc) also scales by effectiveness
	public static int onBladeAttackProc(Hero hero, Char enemy, int dmg) {
		SeaOfBladesTracker tracker = hero.buff(SeaOfBladesTracker.class);
		if (tracker == null || tracker.bowChecked) return dmg;
		tracker.bowChecked = true;
		int sea = hero.pointsInTalent(Talent.SEA_OF_BLADES);
		if (sea > 0 && Random.Float() < Math.min(1f, 0.3f * sea) * tracker.procModifier(hero)) {
			float saved = tracker.effectiveness;
			//prevent mult from penalizing the bow enchantment a second time, while keeping +4's 1.1x boost
			tracker.effectiveness = 1f;
			try {
				SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
				if (bow != null) dmg = bow.proc(hero, enemy, dmg);
			} finally {
				tracker.effectiveness = saved;
			}
		}
		return dmg;
	}

	//called from MagesStaff.proc: scales Battlemage on-hit procs by Sea of Blades effectiveness
	//returns true with no RNG for normal attacks and all other heroes
	public static boolean allowStaffProc(Char attacker) {
		SeaOfBladesTracker tracker = attacker.buff(SeaOfBladesTracker.class);
		if (tracker == null) return true;
		return Random.Float() < tracker.procModifier(attacker);
	}

	//---------------- Trackers and sequence buffs ----------------

	//drives Wrath through its stages and resumes cleanly if saved and loaded mid-sequence
	public static class Sequence extends Buff {

		public static final int STAGE_SHOCKWAVE = 0;
		public static final int STAGE_BLAST     = 1;
		public static final int STAGE_BLADES    = 2;
		public static final int STAGE_FINISH    = 3;

		{
			//higher than StunHold (VFX_PRIO) so mid-sequence reload resumes Blast/Blades before StunHold expires
			actPriority = VFX_PRIO + 1;
		}

		public int stage;
		public boolean didBlink;
		public boolean didBlast;
		public boolean didBlades;

		private ClassArmor armorRef;
		private boolean running;

		public void start(ClassArmor armor, boolean didBlink) {
			this.armorRef = armor;
			this.didBlink = didBlink;
			this.didBlast = false;
			this.didBlades = false;
			this.stage = didBlink ? STAGE_SHOCKWAVE : STAGE_BLAST;
			advance();
		}

		@Override
		public boolean act() {
			if (!(target instanceof Hero) || !target.isAlive()) {
				detach();
				return true;
			}
			if (!running) {
				((Hero) target).busy();
				advance();
			}
			return false;
		}

		void advance() {
			if (!(target instanceof Hero) || !target.isAlive()) {
				abort();
				return;
			}
			Hero hero = (Hero) target;
			running = true;
			switch (stage) {
				case STAGE_SHOCKWAVE:
					doShockwave(hero, this);
					break;
				case STAGE_BLAST:
					doBlast(hero, this);
					break;
				case STAGE_BLADES:
					doSpectralBlades(hero, this);
					break;
				case STAGE_FINISH:
				default:
					finish(hero);
					break;
			}
		}

		void abort() {
			running = false;
			detach();
			next();
		}

		private void finish(Hero hero) {
			running = false;
			detach();

			if (hero.sprite != null) {
				hero.sprite.idle();
			}

			float delay = 0f;
			if (didBlast) delay += 1f;
			if (didBlades) delay += hero.attackDelay();
			if (didBlink) {
				delay += JUMP_DELAY;
				if (hero.hasTalent(Talent.SMOKE_AND_MIRRORS)) {
					float wait = Math.max(0f, delay - 1f);
					if (wait > 0f) {
						Buff.affect(hero, HastyRetreatDelay.class, wait);
					} else {
						applyHastyRetreat(hero);
					}
				}
			}

			if (didBlink || didBlast || didBlades) {
				ClassArmor armor = armorRef;
				if (armor == null) {
					armor = hero.belongings.getItem(ClassArmor.class);
				}
				if (armor != null) {
					ArmorAbility abil = hero.armorAbility instanceof Wrath ? hero.armorAbility : new Wrath();
					armor.charge -= abil.chargeUse(hero);
					Item.updateQuickslot();
					OmniAbility.markAbilityUsed(hero, abil);
				}
			}

			hero.spend(delay);
			hero.next();
			next();
		}

		private static final String STAGE      = "stage";
		private static final String DID_BLINK  = "did_blink";
		private static final String DID_BLAST  = "did_blast";
		private static final String DID_BLADES = "did_blades";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(STAGE, stage);
			bundle.put(DID_BLINK, didBlink);
			bundle.put(DID_BLAST, didBlast);
			bundle.put(DID_BLADES, didBlades);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			stage = bundle.getInt(STAGE);
			didBlink = bundle.getBoolean(DID_BLINK);
			didBlast = bundle.getBoolean(DID_BLAST);
			didBlades = bundle.getBoolean(DID_BLADES);
		}
	}

	//save-safe timer for Smoke and Mirrors' haste and invisibility after Wrath's multi-turn delay
	public static class HastyRetreatDelay extends FlavourBuff {
		{
			actPriority = HERO_PRIO;
		}

		@Override
		public boolean act() {
			if (target instanceof Hero && target.isAlive()) {
				applyHastyRetreat((Hero) target);
			}
			return super.act();
		}
	}

	//prevents Paralysis inflicted by Aftershock from being broken by Wrath's blast or blades
	public static class StunHold extends FlavourBuff {
		{
			actPriority = VFX_PRIO;
		}
	}

	//scales enchantment and spirit bow proc chances during a Sea of Blades hit
	public static class SeaOfBladesTracker extends FlavourBuff {
		public float effectiveness = 1f;
		public boolean bowChecked = false;

		public float procModifier(Char attacker) {
			float mod = effectiveness;
			if (attacker instanceof Hero && ((Hero) attacker).pointsInTalent(Talent.SEA_OF_BLADES) >= 4) {
				mod *= 1.1f;
			}
			return mod;
		}

		private static final String EFFECTIVENESS = "effectiveness";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(EFFECTIVENESS, effectiveness);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			effectiveness = bundle.getFloat(EFFECTIVENESS);
		}
	}

	//---------------- Rat Statue decoy (Smoke and Mirrors) ----------------

	public static class RatStatue extends NPC {

		{
			spriteClass = Sprite.class;
			defenseSkill = 0;

			properties.add(Property.INORGANIC);
			alignment = Alignment.ALLY;

			HT = 20;
			if (Dungeon.hero() != null && Dungeon.hero().hasTalent(Talent.SMOKE_AND_MIRRORS)) {
				HT *= Dungeon.hero().pointsInTalent(Talent.SMOKE_AND_MIRRORS);
			}
			HP = HT;

			immunities.add(Dread.class);
			immunities.add(Terror.class);
			immunities.add(Amok.class);
			immunities.add(Charm.class);
			immunities.add(Sleep.class);
			immunities.add(AllyBuff.class);
		}

		@Override
		public int drRoll() {
			int dr = super.drRoll();
			if (Dungeon.hero() != null) {
				int points = Dungeon.hero().pointsInTalent(Talent.SMOKE_AND_MIRRORS);
				if (points > 0) {
					dr += Random.NormalIntRange(points, points * 3);
				}
			}
			return dr;
		}

		@Override
		public void die(Object cause) {
			super.die(cause);
			if (cause != Chasm.class && sprite instanceof Sprite) {
				((Sprite) sprite).playDieFX(cause != null);
			}
		}

		public static class Sprite extends MobSprite {
			private static final Object[] NULL = {null};

			public Sprite() {
				texture(RatKingSheet.RAT_STATUE);

				TextureFilm frames = new TextureFilm(texture);

				idle = new Animation(0, true);
				idle.frames(frames, NULL);

				run = attack = zap = idle;

				die = new Animation(1, false);
				die.frames(frames, NULL);

				play(idle);
			}

			private void playDieFX(final boolean burst) {
				if (!isVisible()) {
					killAndErase();
					return;
				}

				if (burst) Sample.INSTANCE.play(Assets.Sounds.SHATTER, 1, 1.4f);

				Emitter e = emitter();
				if (e != null) {
					e.burst(new Emitter.Factory() {
						@Override
						public void emit(Emitter emitter, int index, float x, float y) {
							StoneShard shard = (StoneShard) emitter.recycle(StoneShard.class);
							if (burst) shard.resetBurst(x, y); else shard.reset(x, y);
						}
					}, 20);
				}

				killAndErase();
			}

			@Override
			public void showAlert() {
				//do nothing
			}

			@Override
			public int blood() {
				return 0xFFcdcdb7;
			}

			public static class StoneShard extends PixelParticle.Shrinking {
				public StoneShard() {
					super();
					color(0xFFcdcdb7);
					lifespan = 0.8f;
					acc.set(0, +40);
				}

				public void reset(float x, float y) {
					revive();
					this.x = x;
					this.y = y;
					left = lifespan;
					size = 4;
					speed.set(0);
				}

				public void resetBurst(float x, float y) {
					revive();
					this.x = x;
					this.y = y;
					speed.polar(Random.Float(PointF.PI2), Random.Float(16, 32));
					size = 5;
					left = 0.5f;
				}
			}
		}
	}
}

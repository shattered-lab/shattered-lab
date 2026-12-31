/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * Gun: the firearm family of Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), built on the talent-free
 * copy of the class in Warped Pixel Dungeon by GabriWar (GPLv3). Both build on Shattered Pixel Dungeon
 * (Evan Debenham) and Pixel Dungeon (Watabou).
 *
 * A gun is a melee weapon of its tier that also shoots. SHOOT fires a bullet (a throwaway missile made
 * for the shot) from the magazine; RELOAD fills the magazine from the BulletItem stacks in the pack. The
 * Duelist's ability on a gun is a quick reload. Differences from the forks:
 * - spare ammunition is a backpack stack (BulletItem), not a global counter;
 * - the Gunner's talents and subclasses (pack rearranged_gunner) act through GunTalents, called at the
 *   fork's places; for any other hero they change nothing;
 * - the bullet carries the gun's enchantment, so it procs on shots;
 * - the point-blank accuracy factor counts for adjacent targets only (see Bullet.adjacentAccFactor);
 * - the flashlight attachment blinds on shots, as its text says (the fork checked it on melee hits only);
 * - attachments don't lower stealth (that needed a hook in Hero.stealth).
 * The seven modification slots are changed with the GunSmithingTool.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSharpshooting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RunicBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.text.DecimalFormat;
import java.util.ArrayList;

public abstract class Gun extends MeleeWeapon {

	public static final String AC_SHOOT  = "SHOOT";
	public static final String AC_RELOAD = "RELOAD";

	protected int max_round;                        //magazine size
	protected int round;                            //rounds loaded
	protected float reload_time = 2f;               //turns a reload takes
	protected int shotPerShoot = 1;                 //bullets fired per shot
	protected float shootingSpeed = 1f;             //time of a shot, as a factor of the weapon's delay
	protected float shootingAccuracy = 1f;          //accuracy factor of shots
	protected float adjacentShootingAccuracy = 1f;  //accuracy factor of shots at an adjacent target
	protected boolean explode = false;              //shots burst over the 3x3 around the cell they reach
	protected boolean spread = false;               //shot damage falls by 10% per tile of distance

	public enum BarrelMod {
		NORMAL_BARREL(1, 1),
		SHORT_BARREL(1.5f, 0.5f),
		LONG_BARREL(0.75f, 1.25f);

		private final float meleeAccFactor;
		private final float rangedAccFactor;

		BarrelMod(float meleeMulti, float rangedMulti) {
			this.meleeAccFactor = meleeMulti;
			this.rangedAccFactor = rangedMulti;
		}

		public float bulletAccuracyFactor(float accuracy, boolean adjacent) {
			return accuracy * (adjacent ? meleeAccFactor : rangedAccFactor);
		}
	}

	public enum MagazineMod {
		NORMAL_MAGAZINE(1, 0),
		LARGE_MAGAZINE(1.5f, +1),
		QUICK_MAGAZINE(0.5f, -1);

		private final float magazineFactor;
		private final int reloadTimeFactor;

		MagazineMod(float magMulti, int reloadAdd) {
			this.magazineFactor = magMulti;
			this.reloadTimeFactor = reloadAdd;
		}

		public int magazineFactor(int magazine) {
			return (int)Math.floor(magazine * magazineFactor);
		}

		public float reloadTimeFactor(float time) {
			return time + reloadTimeFactor;
		}
	}

	public enum BulletMod {
		NORMAL_BULLET(1, 1),
		AP_BULLET(0, 0.8f),
		HP_BULLET(2, 1.3f);

		private final float armorMulti;
		private final float dmgMulti;

		BulletMod(float armorMulti, float dmgMulti) {
			this.armorMulti = armorMulti;
			this.dmgMulti = dmgMulti;
		}

		public float armorFactor() {
			return armorMulti;
		}

		public int damageFactor(int damage) {
			return Math.round(damage * dmgMulti);
		}
	}

	public enum WeightMod {
		NORMAL_WEIGHT,
		LIGHT_WEIGHT,
		HEAVY_WEIGHT
	}

	public enum AttachMod {
		NORMAL_ATTACH,
		LASER_ATTACH,
		FLASH_ATTACH
	}

	public enum EnchantMod {
		NORMAL_ENCHANT(1, 1),
		AMP_ENCHANT(2, 0.75f),
		SUP_ENCHANT(0.5f, 1.25f);

		private final float enchantMulti;
		private final float dmgMulti;

		EnchantMod(float enchantMulti, float dmgMulti) {
			this.enchantMulti = enchantMulti;
			this.dmgMulti = dmgMulti;
		}

		public float enchantFactor() {
			return enchantMulti;
		}

		public int damageFactor(int damage) {
			return Math.round(damage * dmgMulti);
		}
	}

	public enum InscribeMod {
		NORMAL(0),
		INSCRIBED(1);

		private final int shotBonus;

		InscribeMod(int shotBonus) {
			this.shotBonus = shotBonus;
		}

		public int shotBonus() {
			return shotBonus;
		}
	}

	//never rename or remove a value of these enums: saves store them by name
	public BarrelMod barrelMod = BarrelMod.NORMAL_BARREL;
	public MagazineMod magazineMod = MagazineMod.NORMAL_MAGAZINE;
	public BulletMod bulletMod = BulletMod.NORMAL_BULLET;
	public WeightMod weightMod = WeightMod.NORMAL_WEIGHT;
	public AttachMod attachMod = AttachMod.NORMAL_ATTACH;
	public EnchantMod enchantMod = EnchantMod.NORMAL_ENCHANT;
	public InscribeMod inscribeMod = InscribeMod.NORMAL;

	{
		defaultAction = AC_SHOOT;
		usesTargeting = true;

		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 0.8f;
	}

	private static final String ROUND        = "round";
	private static final String BARREL_MOD   = "barrelMod";
	private static final String MAGAZINE_MOD = "magazineMod";
	private static final String BULLET_MOD   = "bulletMod";
	private static final String WEIGHT_MOD   = "weightMod";
	private static final String ATTACH_MOD   = "attachMod";
	private static final String ENCHANT_MOD  = "enchantMod";
	private static final String INSCRIBE_MOD = "inscribeMod";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ROUND, round);
		bundle.put(BARREL_MOD, barrelMod);
		bundle.put(MAGAZINE_MOD, magazineMod);
		bundle.put(BULLET_MOD, bulletMod);
		bundle.put(WEIGHT_MOD, weightMod);
		bundle.put(ATTACH_MOD, attachMod);
		bundle.put(ENCHANT_MOD, enchantMod);
		bundle.put(INSCRIBE_MOD, inscribeMod);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(ROUND)) round = bundle.getInt(ROUND);
		//Bundle.getEnum reports a missing key as an error, so each one is checked first
		if (bundle.contains(BARREL_MOD))   barrelMod = bundle.getEnum(BARREL_MOD, BarrelMod.class);
		if (bundle.contains(MAGAZINE_MOD)) magazineMod = bundle.getEnum(MAGAZINE_MOD, MagazineMod.class);
		if (bundle.contains(BULLET_MOD))   bulletMod = bundle.getEnum(BULLET_MOD, BulletMod.class);
		if (bundle.contains(WEIGHT_MOD))   weightMod = bundle.getEnum(WEIGHT_MOD, WeightMod.class);
		if (bundle.contains(ATTACH_MOD))   attachMod = bundle.getEnum(ATTACH_MOD, AttachMod.class);
		if (bundle.contains(ENCHANT_MOD))  enchantMod = bundle.getEnum(ENCHANT_MOD, EnchantMod.class);
		if (bundle.contains(INSCRIBE_MOD)) inscribeMod = bundle.getEnum(INSCRIBE_MOD, InscribeMod.class);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero)) {
			actions.add(AC_SHOOT);
			actions.add(AC_RELOAD);
		}
		return actions;
	}

	//shooting stays the default for the Duelist too (MeleeWeapon makes it her ability)
	@Override
	public String defaultAction() {
		return AC_SHOOT;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_SHOOT)) {
			if (!isEquipped(hero)) {
				usesTargeting = false;
				GLog.w(Messages.get(Gun.class, "not_equipped"));
			} else if (round <= 0) {
				//an empty gun reloads instead
				execute(hero, AC_RELOAD);
			} else {
				usesTargeting = true;
				curUser = hero;
				curItem = this;
				GameScene.selectCell(shooter);
			}
		} else if (action.equals(AC_RELOAD)) {
			if (isAllLoaded()) {
				if (hero.heroClass == HeroClass.DUELIST) {
					execute(hero, AC_ABILITY);
				} else {
					GLog.w(Messages.get(Gun.class, "already_loaded"));
				}
			} else {
				reload(hero);
			}
		}
	}

	public boolean isAllLoaded() {
		return round >= maxRound();
	}

	//the Duelist's quick reload: instant and free; a full magazine takes one more on top (up to twice its size)
	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 2;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (round >= maxRound() * 2) {
			GLog.w(Messages.get(Gun.class, "overloaded"));
			return;
		}

		beforeAbilityUsed(hero, null);
		onReload();
		if (isAllLoaded()) {
			manualReload(maxRound(), true);
		} else {
			quickReload();
		}
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		hero.next();
		afterAbilityUsed(hero);
	}

	//loads as many rounds as the bullets in the pack allow; with too few, the Duelist uses her ability
	public void reload(Hero hero) {
		int cost = roundCost();
		int have = BulletItem.count(hero);
		if (have < cost) {
			if (hero.heroClass == HeroClass.DUELIST) {
				execute(hero, AC_ABILITY);
				return;
			}
			usesTargeting = false;
			GLog.w(Messages.get(Gun.class, "less_bullet"));
			return;
		}

		onReload();
		float time = reloadTime(hero);
		int rounds = Math.min(Math.max(0, maxRound() - round), have / cost);
		BulletItem.spend(hero, rounds * cost);
		manualReload(rounds, false);

		hero.busy();
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		hero.spendAndNext(time);
		GLog.i(Messages.get(Gun.class, "reload"));
	}

	//runs on every reload before the magazine changes: the Gunner's reload talents
	public void onReload() {
		GunTalents.onReload(this);
	}

	//fills the magazine and nothing else
	public void quickReload() {
		round = maxRound();
		updateQuickslot();
	}

	public void manualReload() {
		manualReload(1, false);
	}

	//loads amount rounds; overReload lets it pass the magazine size, by at most amount
	public void manualReload(int amount, boolean overReload) {
		round += amount;
		if (overReload) {
			if (round > maxRound() + amount) {
				round = maxRound() + amount;
			}
		} else if (round > maxRound()) {
			round = maxRound();
		}
		updateQuickslot();
	}

	public int shotPerShoot() {
		return shotPerShoot + inscribeMod.shotBonus();
	}

	//bullets one loaded round costs (the forks wrote this as bulletUse overrides)
	protected int roundCost() {
		return shotPerShoot();
	}

	//bullets a full reload takes
	public int bulletUse() {
		return Math.max(0, (maxRound() - round) * roundCost());
	}

	public int maxRound() {
		return magazineMod.magazineFactor(max_round) + GunTalents.maxRoundBonus(this);
	}

	public int round() {
		return round;
	}

	public void round(int value) {
		round = value;
		updateQuickslot();
	}

	public void useRound() {
		round--;
	}

	public float reloadTime(Char user) {
		return Math.max(0, GunTalents.reloadTime(user, magazineMod.reloadTimeFactor(reload_time)));
	}

	public int tier() {
		switch (weightMod) {
			case HEAVY_WEIGHT: return tier + 1;
			case LIGHT_WEIGHT: return tier - 1;
			default:           return tier;
		}
	}

	@Override
	public int STRReq(int lvl) {
		int req = STRReq(tier(), lvl);
		if (masteryPotionBonus) {
			req -= 2;
		}
		return shdStrReq > 0 ? shdStrReq : req; //the grimoire workshop's strength requirement, as MeleeWeapon
	}

	//as a club: tier+lvl to 3*(tier+1)+lvl*(tier+1), with the tier the weight modification gives
	@Override
	public int min(int lvl) {
		return tier() + lvl;
	}

	@Override
	public int max(int lvl) {
		return 3 * (tier() + 1) +
				lvl * (tier() + 1) +
				GunTalents.meleeMaxBonus(this);
	}

	public int bulletMin(int lvl) {
		return tier() + lvl + sharpshooting();
	}

	public int bulletMin() {
		return bulletMin(buffedLvl());
	}

	//each family sets its shot's damage
	protected abstract int baseBulletMax(int lvl);

	public int bulletMax(int lvl) {
		return baseBulletMax(lvl) + sharpshooting();
	}

	public int bulletMax() {
		return bulletMax(buffedLvl());
	}

	protected static int sharpshooting() {
		return Dungeon.hero() != null ? RingOfSharpshooting.levelDamageBonus(Dungeon.hero()) : 0;
	}

	protected int bulletDamage() {
		return augment.damageFactor(Random.NormalIntRange(bulletMin(), bulletMax()));
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		flash(attacker, defender);
		return super.proc(attacker, defender, damage);
	}

	//the flashlight: a 50% chance, 10% less per tile of distance, to blind the target briefly
	protected void flash(Char attacker, Char defender) {
		if (attachMod == AttachMod.FLASH_ATTACH) {
			if (Random.Int(10) > 5 + Dungeon.level.distance(attacker.pos, defender.pos) - 1) {
				Buff.prolong(defender, Blindness.class, 2f);
			}
		}
	}

	//armor-piercing and hollow-point ammunition: the armor a shot of the hero meets (Char.attack hook).
	//Leaves dr alone, and draws nothing, for every other attack
	public static int armorFactor(Char attacker, int dr) {
		if (dr > 0 && attacker instanceof Hero
				&& ((Hero) attacker).belongings.attackingWeapon() instanceof Bullet) {
			return Math.round(dr * ((Bullet) ((Hero) attacker).belongings.attackingWeapon()).whatBullet().armorFactor());
		}
		return dr;
	}

	//the modifications that are not the default, by name, for the gun's description
	public String modsText() {
		ArrayList<String> names = new ArrayList<>();
		for (Enum<?> mod : new Enum<?>[]{barrelMod, magazineMod, bulletMod, weightMod, attachMod, enchantMod, inscribeMod}) {
			if (mod.ordinal() != 0) {
				names.add(Messages.get(GunSmithingTool.WndMod.class, mod.name()));
			}
		}
		return String.join(", ", names);
	}

	@Override
	public String info() {
		String info = super.info() + "\n\n" + shotInfo();
		String mods = modsText();
		if (!mods.isEmpty()) {
			info += "\n\n" + Messages.get(Gun.class, "modded", mods);
		}
		return info;
	}

	//the shots, the magazine and the reload, for the description
	protected String shotInfo() {
		String info;
		String reload = new DecimalFormat("#.##").format(reloadTime(Dungeon.hero()));
		if (levelKnown) {
			info = Messages.get(Gun.class, "gun_desc",
					shotPerShoot(), augment.damageFactor(bulletMin(buffedLvl())), augment.damageFactor(bulletMax(buffedLvl())),
					round, maxRound(), reload, bulletUse());
		} else {
			info = Messages.get(Gun.class, "gun_typical_desc",
					shotPerShoot(), augment.damageFactor(bulletMin(0)), augment.damageFactor(bulletMax(0)),
					round, maxRound(), reload, bulletUse());
		}
		if (Dungeon.hero() != null) {
			info += " " + Messages.get(Gun.class, "spare", BulletItem.count(Dungeon.hero()));
		}
		return info;
	}

	//rounds in the magazine, shown on the item slot
	@Override
	public String status() {
		return round + "/" + maxRound();
	}

	//auto-aim follows the bullet's path, not the melee weapon's "no aim"
	@Override
	public int targetingPos(Hero user, int dst) {
		return knockBullet().targetingPos(user, dst);
	}

	//the projectile of one shot; families give it their picture
	public Bullet knockBullet() {
		return new Bullet();
	}

	public class Bullet extends DisposableMissileWeapon {

		{
			hitSound = Assets.Sounds.PUFF;
			image = GunSheet.SINGLE_BULLET;
			tier = Gun.this.tier();
			levelKnown = true;
			cursedKnown = true;
			//the shot fires the gun's enchantment, and enchantments that look at it find it here
			enchantment = Gun.this.enchantment;
		}

		public Gun gun() {
			return Gun.this;
		}

		//how much faster than a thrown item the shot flies (as MissileFlight has it)
		public float flightSpeed() {
			return 3f;
		}

		@Override
		public int min() {
			return bulletMin();
		}

		@Override
		public int min(int lvl) {
			return bulletMin(lvl);
		}

		@Override
		public int max() {
			return bulletMax();
		}

		@Override
		public int max(int lvl) {
			return bulletMax(lvl);
		}

		public BulletMod whatBullet() {
			return Gun.this.bulletMod;
		}

		public EnchantMod whatEnchant() {
			return Gun.this.enchantMod;
		}

		@Override
		public boolean isIdentified() {
			return true;
		}

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			enchantment = Gun.this.enchantment;

			damage = whatBullet().damageFactor(damage);
			damage = whatEnchant().damageFactor(damage);
			damage = GunTalents.bulletProc(attacker, defender, damage);

			if (spread) {
				int distance = Dungeon.level.distance(attacker.pos, defender.pos) - 1; //0 when adjacent
				damage = Math.round(damage * (float)Math.pow(0.9f, distance));
			}
			GunTalents.bulletHit(attacker);

			flash(attacker, defender);

			ElementalStrike.DirectedPowerTracker boost = boostMagic(attacker);
			int result = super.proc(attacker, defender, damage);
			//an enchantment that didn't look at its power leaves the boost unspent
			if (boost != null && attacker.buff(ElementalStrike.DirectedPowerTracker.class) == boost) {
				boost.detach();
			}
			return GunTalents.outlaw(attacker, defender, result);
		}

		//the magic modification multiplies the power of the gun's enchantment on this shot. The game has no
		//hook for it, but Enchantment.genericProcChanceMultiplier adds a one-shot boost kept in the Duelist's
		//DirectedPowerTracker, and spends it: that boost is set so the total comes out multiplied
		private ElementalStrike.DirectedPowerTracker boostMagic(Char attacker) {
			float factor = whatEnchant().enchantFactor();
			if (factor == 1f || enchantment == null) {
				return null;
			}
			//other one-shot boosts are spent by the same call: a shot that has one keeps its plain power
			if (attacker.buff(ElementalStrike.DirectedPowerTracker.class) != null
					|| attacker.buff(RunicBlade.RunicSlashTracker.class) != null) {
				return null;
			}
			float power = Weapon.Enchantment.genericProcChanceMultiplier(attacker);
			ElementalStrike.DirectedPowerTracker boost = Buff.affect(attacker, ElementalStrike.DirectedPowerTracker.class);
			boost.enchBoost = power * (factor - 1f);
			return boost;
		}

		@Override
		public int buffedLvl() {
			return Gun.this.buffedLvl();
		}

		@Override
		public int damageRoll(Char owner) {
			return bulletDamage();
		}

		@Override
		public boolean hasEnchant(Class<? extends Enchantment> type, Char owner) {
			return Gun.this.hasEnchant(type, owner);
		}

		@Override
		public float delayFactor(Char user) {
			return GunTalents.bulletDelay(user, Gun.this.delayFactor(user) * shootingSpeed);
		}

		@Override
		public float castDelay(Char user, int dst) {
			return GunTalents.freeShot(user) ? 0 : delayFactor(user);
		}

		//whether the shooter was unseen as he fired: a hit dispels invisibility before onShoot runs
		private boolean firedSilently = false;

		@Override
		public void cast(Hero user, int dst) {
			firedSilently = GunTalents.silent(user);
			super.cast(user, dst);
		}

		@Override
		public int throwPos(Hero user, int dst) {
			int pos = super.throwPos(user, dst);
			return GunTalents.throughWalls(user, dst) ? dst : pos;
		}

		@Override
		public float accuracyFactor(Char owner, Char target) {
			float acc = super.accuracyFactor(owner, target) * shootingAccuracy;
			if (attachMod == AttachMod.LASER_ATTACH) {
				acc *= 1.25f;
			}
			acc = GunTalents.bulletAccuracy(owner, acc);
			return barrelMod.bulletAccuracyFactor(acc, Dungeon.level.adjacent(owner.pos, target.pos));
		}

		//guns are worse point blank than at range, but not better at range than other weapons: the gun's
		//own factor for an adjacent target, 1 otherwise (thrown weapons get 0.5 and 1.5). The forks
		//returned the adjacent factor at every distance, which made a sniper rifle miss at range.
		@Override
		protected float adjacentAccFactor(Char owner, Char target) {
			return Dungeon.level.adjacent(owner.pos, target.pos) ? adjacentShootingAccuracy : 1f;
		}

		@Override
		public int STRReq(int lvl) {
			return Gun.this.STRReq();
		}

		@Override
		protected void onThrow(int cell) {
			if (explode) {
				burst(cell);
			} else {
				hit(cell);
			}
			onShoot();
		}

		//one target: each bullet of the shot is an attack on whoever stands on the cell
		protected void hit(int cell) {
			Char enemy = Actor.findChar(cell);
			if (enemy == null || enemy == curUser) {
				parent = null;
				puff(cell, 2);
				return;
			}
			for (int i = 0; i < shotPerShoot(); i++) {
				if (!enemy.isAlive()) break;
				if (!curUser.shoot(enemy, this)) {
					puff(cell, 2);
				}
			}
		}

		//an explosion over the 3x3 around the cell: burns flammable terrain, hits everyone there
		protected void burst(int cell) {
			ArrayList<Char> targets = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS9) {
				int c = cell + i;
				if (c < 0 || c >= Dungeon.level.length()) continue;
				if (Dungeon.level.heroFOV[c]) {
					CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
					CellEmitter.center(cell).burst(BlastParticle.FACTORY, 4);
				}
				if (Dungeon.level.flamable[c]) {
					Dungeon.level.destroy(c);
					GameScene.updateMap(c);
				}
				Char ch = Actor.findChar(c);
				if (ch != null && !targets.contains(ch)) {
					targets.add(ch);
				}
			}

			for (Char target : targets) {
				for (int i = 0; i < shotPerShoot(); i++) {
					if (!target.isAlive()) break;
					curUser.shoot(target, this);
				}
				if (target == curUser && !target.isAlive()) {
					Badges.validateDeathFromFriendlyMagic();
					Dungeon.fail(Gun.this.getClass());
					GLog.n(Messages.get(Gun.class, "ondeath"));
				}
			}

			Sample.INSTANCE.play(Assets.Sounds.BLAST);
		}

		protected void puff(int cell, int n) {
			CellEmitter.get(cell).burst(SmokeParticle.FACTORY, n);
			CellEmitter.center(cell).burst(BlastParticle.FACTORY, n);
		}

		//after the shot: a round is spent, and the noise draws the monsters around (talents of the Gunner
		//can save the round or the noise)
		public void onShoot() {
			GunTalents.beforeRound(curUser);
			if (GunTalents.usesRound(curUser)) {
				useRound();
			}
			GunTalents.afterRound(curUser, Gun.this);
			if (!firedSilently && !GunTalents.silent(curUser)) {
				aggro();
			}
			updateQuickslot();
		}

		private void aggro() {
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (mob.paralysed <= 0
						&& Dungeon.level.distance(curUser.pos, mob.pos) <= 4
						&& mob.state != mob.HUNTING) {
					mob.beckon(curUser.pos);
				}
			}
		}

		@Override
		public void throwSound() {
			Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH, 1, Random.Float(0.33f, 0.66f));
		}
	}

	//tapping the hero's own cell reloads, any other cell fires at it
	private final CellSelector.Listener shooter = new CellSelector.Listener() {
		@Override
		public void onSelect(Integer target) {
			if (target == null) return;
			if (target == curUser.pos) {
				execute(curUser, AC_RELOAD);
			} else {
				knockBullet().cast(curUser, target);
			}
		}

		@Override
		public String prompt() {
			return Messages.get(SpiritBow.class, "prompt");
		}
	};
}

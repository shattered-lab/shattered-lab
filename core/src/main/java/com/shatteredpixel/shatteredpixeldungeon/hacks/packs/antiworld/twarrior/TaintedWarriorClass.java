/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * The Tainted Warrior (HeroClass.TAINTED_WARRIOR): the fork's TaintedHeroAPI and TaintedRules, and its
 * code in Hero, Talent, Food, Item, the potions and the scroll of upgrade, through the PackClass hooks.
 *
 * He starts with the kettlebell, a velvet pouch and a waterskin: no armor, no food. Kettlebell hits on
 * enemies may train him: +1 strength, or an upgrade of the worn weapon, armor or ring (train). Accuracy x1.25,
 * x4 more for the first 750 turns. Potions of strength and scrolls of upgrade never appear in his run, and
 * if he finds one anyway it does nothing. He needs 15% more experience per level.
 *
 * Talent effects that the fork applies by talent points alone (any hero who has them) stay that way; the
 * game's own classes never have them, so they play as before.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tainted.TaintedClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.WarriorArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

public class TaintedWarriorClass extends TaintedClass {

	//first icon number of the class's icon sheets
	public static final int ICONS = 8000;

	public static final float STARTING_ACCURACY_TURNS = 750f;
	public static final float ACCURACY = 1.25f;
	public static final float STARTING_ACCURACY = 4f;

	private final ContentPack pack;

	public TaintedWarriorClass(ContentPack pack){
		this.pack = pack;
	}

	@Override
	public HeroClass cls(){
		return HeroClass.TAINTED_WARRIOR;
	}

	@Override
	public HeroClass base(){
		return HeroClass.WARRIOR;
	}

	@Override
	public ContentPack pack(){
		return pack;
	}

	@Override
	public int iconBase(){
		return ICONS;
	}

	@Override
	protected double expFactor(){
		return 1.15;
	}

	public static boolean warrior(Hero h){
		return h != null && h.heroClass == HeroClass.TAINTED_WARRIOR;
	}

	@Override
	public void initHero(Hero hero){
		bareKit(hero);
		(hero.belongings.weapon = new Kettlebell()).identify();
		hero.belongings.weapon.activate(hero);
		Buff.prolong(hero, TWBuffs.StartingAccuracy.class, STARTING_ACCURACY_TURNS);
	}

	@Override
	public ArmorAbility[] armorAbilities(){
		return new ArmorAbility[]{new KettlebellThrow(), new StrengthTraining(), new HeavenlyChains()};
	}

	@Override
	public ClassArmor classArmor(){
		return new WarriorArmor();
	}

	@Override
	public RemainsItem remains(){
		return new BrokenKettlebell();
	}

	@Override
	public void classTalents(int tier, ArrayList<Talent> out){
		switch (tier){
			case 1:
				Collections.addAll(out, Talent.HEAL_MEAL, Talent.COOL_HEALTH, Talent.WARRIOR_INTUITION);
				break;
			case 2:
				Collections.addAll(out, Talent.TAINTED_IRON_STOMACH, Talent.HEAVY_CRUSH, Talent.POWER_THROW, Talent.LIQUID_ARMOR);
				break;
		}
	}

	@Override
	public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out){
		switch (sub){
			case WEIGHTLIFTER:
				Collections.addAll(out, Talent.REAL_WEIGHT, Talent.COOL_WEIGHTS, Talent.ETERNAL_STRENGTH);
				break;
			case SUMO:
				Collections.addAll(out, Talent.MASS, Talent.OVERWHELMING_FORCE, Talent.STEEL_VEINS);
				break;
			default:
				break;
		}
	}

	@Override
	public int heroicEnergyIcon(){
		return ICONS + TWSheet.TALENT_HEROIC_ENERGY;
	}

	@Override
	public String spritesheet(){
		return TWSheet.HERO;
	}

	@Override
	public String avatar(){
		return TWSheet.AVATAR;
	}

	@Override
	public String talentIcons(){
		return TWSheet.TALENT_ICONS;
	}

	@Override
	public String heroIcons(){
		return TWSheet.HERO_ICONS;
	}

	@Override
	public Image icon(){
		return new Image(TWSheet.EMBLEM);
	}

	@Override
	public Image tabIcon(){
		return new ItemSprite(TWSheet.KETTLEBELL, null);
	}

	@Override
	public Image[] infoIcons(){
		return new Image[]{new ItemSprite(TWSheet.KETTLEBELL), new ItemSprite(TWSheet.GHOST_KETTLEBELL),
				new ItemSprite(TWSheet.POWER_ETERNAL)};
	}

	@Override
	public void onClassSet(Hero hero, boolean gained){
		if (!gained){
			Buff.detach(hero, TWBuffs.StartingAccuracy.class);
			Buff.detach(hero, TWBuffs.ThrowCooldown.class);
			Buff.detach(hero, TWBuffs.EatingGuard.class);
			Buff.detach(hero, HeavenlyChains.ChainAnchor.class);
		}
	}

	//---------------- rules (the fork's TaintedRules) ----------------

	//chance of a kettlebell hit to train: 40% at 10 permanent strength, x0.8 per point above, at least 5%
	public static double trainingChance(int strength){
		double extra = Math.max(0.0, (double) strength - 10);
		return Math.max(0.05, 0.40 * Math.pow(0.80, extra));
	}

	public static int health(int points){
		return points <= 0 ? 0 : points == 1 ? 5 : 15;
	}

	public static int meal(int points){
		return points <= 0 ? 0 : points == 1 ? 3 : 5;
	}

	public static int weightStrength(int points){
		return 1 + points;
	}

	public static int weightDuration(int points){
		return points >= 2 ? 400 : 300;
	}

	public static float negativeDuration(int points){
		return 1 - .2f * points;
	}

	public static float crushDamage(int points){
		return points == 1 ? 1.1f : points == 2 ? 1.05f : 1f;
	}

	//Kettlebell.proc: a hit on an enemy may give the warrior 1 strength or upgrade one worn item
	public static void train(Hero h){
		if (!warrior(h) || Random.Float() >= trainingChance(h.STR)) return;
		ArrayList<Item> choices = new ArrayList<>();
		choices.add(null);
		if (h.belongings.weapon() != null) choices.add(h.belongings.weapon());
		if (h.belongings.armor() != null) choices.add(h.belongings.armor());
		if (h.belongings.ring() != null) choices.add(h.belongings.ring());
		if (h.belongings.misc() instanceof Ring) choices.add(h.belongings.misc());
		if (UpgradeLimit.active()) choices.removeIf(item -> item != null && !UpgradeLimit.allows(item));
		Item i = choices.get(Random.Int(choices.size()));
		if (i == null){
			h.STR++;
			GLog.p(Messages.get(TaintedWarriorClass.class, "trained_strength"));
		} else {
			i.upgrade();
			GLog.p(Messages.get(TaintedWarriorClass.class, "trained_equipment"));
		}
		Item.updateQuickslot();
	}

	//outgoing damage: heavy crush, mass, real weight +3 and cool weights +3
	public static float damageFactor(Hero h){
		float f = crushDamage(h.pointsInTalent(Talent.HEAVY_CRUSH));
		f *= 1 + .1f * h.pointsInTalent(Talent.MASS);
		if (h.pointsInTalent(Talent.REAL_WEIGHT) >= 3) f *= 1 + .02f * h.STR();
		if (h.pointsInTalent(Talent.COOL_WEIGHTS) >= 3 && h.buff(TWBuffs.GhostStrength.class) != null) f *= 1.1f;
		return f;
	}

	//STEEL_VEINS shortens these
	public static boolean negativeTimed(Class c){
		return c == Blindness.class || c == Cripple.class || c == Roots.class || c == Slow.class || c == Vertigo.class
				|| c == Weakness.class || c == Vulnerable.class || c == Paralysis.class || c == Drowsy.class || c == Hex.class;
	}

	//AntiworldItems.heroMoved (Hero.move, a step while travelling): overwhelming force hits every enemy
	//next to the warrior for his strength times the talent's points
	public static void moved(Hero h, int oldPos){
		int n = h.pointsInTalent(Talent.OVERWHELMING_FORCE);
		if (n == 0 || oldPos == h.pos || Dungeon.level.distance(oldPos, h.pos) != 1) return;
		for (Char ch : new ArrayList<>(Actor.chars())){
			if (ch != h && ch.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(h.pos, ch.pos) == 1){
				ch.damage(h.STR() * n, h);
			}
		}
	}

	//---------------- hooks ----------------

	@Override
	public float accuracy(Hero hero, Char target, float accuracy){
		if (!warrior(hero)) return accuracy;
		return accuracy * ACCURACY * (hero.buff(TWBuffs.StartingAccuracy.class) != null ? STARTING_ACCURACY : 1f);
	}

	//real weight +2: up to the strength above the armor's requirement as extra defense
	@Override
	public int drRoll(Hero hero, int dr){
		Armor armor = hero.belongings.armor();
		if (armor != null && hero.pointsInTalent(Talent.REAL_WEIGHT) >= 2){
			dr += Random.IntRange(0, Math.max(0, hero.STR() - armor.STRReq()));
		}
		return dr;
	}

	@Override
	public int damageRoll(Hero hero, KindOfWeapon wep, int dmg){
		float f = damageFactor(hero);
		return f == 1f ? dmg : Math.round(dmg * f);
	}

	//heavy crush +1 and real weight +3 slow the warrior's attacks
	@Override
	public float attackSpeed(Hero hero){
		float speed = hero.pointsInTalent(Talent.HEAVY_CRUSH) == 1 ? 0.9f : 1f;
		if (hero.pointsInTalent(Talent.REAL_WEIGHT) >= 3) speed *= Math.max(.05f, 1 - .002f * hero.STR());
		return speed;
	}

	//mass and real weight +3 slow his steps
	@Override
	public float speed(Hero hero, float speed){
		int mass = hero.pointsInTalent(Talent.MASS);
		if (mass > 0) speed *= 1 - .05f * mass;
		if (hero.pointsInTalent(Talent.REAL_WEIGHT) >= 3) speed *= Math.max(.05f, 1 - .002f * hero.STR());
		return speed;
	}

	@Override
	public float resist(Hero hero, Class effect){
		int veins = hero.pointsInTalent(Talent.STEEL_VEINS);
		if (veins > 0 && FlavourBuff.class.isAssignableFrom(effect) && negativeTimed(effect)) return negativeDuration(veins);
		return 1f;
	}

	@Override
	public int strBonus(Hero hero){
		int n = 0;
		boolean kettlebell = false;
		for (Buff b : hero.buffs()){
			if (b instanceof TWBuffs.GhostStrength) n += ((TWBuffs.GhostStrength) b).amount;
			else if (b instanceof TWBuffs.WineStrength) n++;
			else if (b instanceof TWBuffs.KettlebellStrength) kettlebell = true;
		}
		if (kettlebell) n++;
		if (hero.pointsInTalent(Talent.ETERNAL_STRENGTH) >= 2 && hero.belongings.weapon() instanceof Weapon
				&& ((Weapon) hero.belongings.weapon()).STRReq() >= 18){
			n += 2;
		}
		return n;
	}

	@Override
	public int htBonus(Hero hero){
		return health(hero.pointsInTalent(Talent.COOL_HEALTH));
	}

	@Override
	public boolean itemBlocked(Hero hero, Item item){
		return warrior(hero) && (item instanceof PotionOfStrength || item instanceof ScrollOfUpgrade);
	}

	@Override
	public boolean strengthPotion(Hero hero){
		return !warrior(hero) || hero.pointsInTalent(Talent.ETERNAL_STRENGTH) >= 1;
	}

	//the scroll is used up and does nothing
	@Override
	public boolean readUpgrade(Hero hero, Scroll scroll){
		if (!warrior(hero)) return false;
		scroll.identify();
		scroll.detach(hero.belongings.backpack);
		hero.spendAndNext(1f);
		return true;
	}

	@Override
	public void onPotionDrunk(Hero hero, Potion potion, boolean mustThrow, boolean wasFull){
		boolean useful = !mustThrow && !(potion instanceof Brew);
		if (hero.subClass == HeroSubClass.WEIGHTLIFTER && useful){
			Item i = new GhostKettlebell();
			if (!i.collect()) Dungeon.level.drop(i, hero.pos);
		}
		if (hero.pointsInTalent(Talent.ETERNAL_STRENGTH) >= 3
				&& (potion instanceof PotionOfExperience || potion instanceof PotionOfDivineInspiration)){
			hero.STR++;
		}
		int n = hero.pointsInTalent(Talent.LIQUID_ARMOR);
		if ((n >= 1 && potion instanceof PotionOfHealing && wasFull) || (n >= 2 && potion instanceof PotionOfShielding)){
			Buff.affect(hero, Barrier.class).incShield(Math.round(hero.HT * .25f));
		}
	}

	//real weight: all the strength above the weapon's requirement adds to melee damage, not a random part
	@Override
	public int excessStrDamage(Hero hero, int excess){
		return hero.hasTalent(Talent.REAL_WEIGHT) ? excess : -1;
	}

	//power throw: a thrown item that reaches an enemy deals depth (+5 at +2) damage, then a cooldown
	@Override
	public void onThrown(Hero hero, Item item, Char enemy, int cell){
		int n = hero.pointsInTalent(Talent.POWER_THROW);
		if (n == 0 || enemy == null || !enemy.isAlive() || enemy.alignment != Char.Alignment.ENEMY
				|| hero.buff(TWBuffs.ThrowCooldown.class) != null) return;
		enemy.damage(Dungeon.depth + (n == 2 ? 5 : 0), hero);
		Buff.affect(hero, TWBuffs.ThrowCooldown.class, n == 1 ? 30 : 25);
	}

	@Override
	public boolean quickMeal(Hero hero){
		return hero.hasTalent(Talent.TAINTED_IRON_STOMACH);
	}

	//mystery meat eaten with iron stomach +2: the poison it gave is taken back (the fork skips it)
	private static boolean meatWatch;
	private static float poisonBefore;

	private static float poisonLeft(Poison p){
		Bundle b = new Bundle();
		p.storeInBundle(b);
		return b.getFloat("left");
	}

	@Override
	public void itemExecute(Hero hero, Item item, String action){
		if (item instanceof MysteryMeat && Food.AC_EAT.equals(action) && hero.pointsInTalent(Talent.TAINTED_IRON_STOMACH) >= 2){
			meatWatch = true;
			Poison p = hero.buff(Poison.class);
			poisonBefore = p == null ? -1 : poisonLeft(p);
		}
	}

	@Override
	public void onFoodEaten(Hero hero, float foodVal, Item food){
		int heal = meal(hero.pointsInTalent(Talent.HEAL_MEAL));
		if (heal > 0) hero.HP = Math.min(hero.HT, hero.HP + heal);

		if (meatWatch && food instanceof MysteryMeat){
			Poison p = hero.buff(Poison.class);
			if (p != null){
				if (poisonBefore < 0) p.detach();
				else p.extend(poisonBefore - poisonLeft(p));
			}
		}
		meatWatch = false;

		//iron stomach: no damage while eating; +2 eats one turn longer
		int iron = hero.pointsInTalent(Talent.TAINTED_IRON_STOMACH);
		if (iron > 0 && food instanceof Food){
			float time = hero.cooldown();
			if (iron >= 2){
				hero.spend(1f);
				time += 1f;
			}
			Buff.prolong(hero, TWBuffs.EatingGuard.class, time);
		}
	}

	@Override
	public int damageTaken(Hero hero, int dmg, Object src){
		return hero.buff(TWBuffs.EatingGuard.class) != null ? 0 : dmg;
	}

	@Override
	public void onTalentUpgraded(Hero hero, Talent talent){
		if (talent == Talent.COOL_HEALTH) hero.updateHT(true);
		if (talent == Talent.WARRIOR_INTUITION && hero.pointsInTalent(talent) == 2){
			for (Item i : hero.belongings) if (i instanceof Armor) i.identify();
		}
	}

	@Override
	public void onItemEquipped(Hero hero, Item item){
		if (item instanceof Armor && hero.hasTalent(Talent.WARRIOR_INTUITION)) item.identify();
	}

	@Override
	public void onItemCollected(Hero hero, Item item){
		if (item instanceof Armor && hero.pointsInTalent(Talent.WARRIOR_INTUITION) >= 2) item.identify();
	}

	@Override
	public void act(Hero hero){
		//heavenly chains: kept rooted while anchored, also when roots of another source end
		if (!hero.rooted && hero.buff(HeavenlyChains.ChainAnchor.class) != null) hero.rooted = true;

		//eternal strength +3: the crown gives 4 strength along with the ability (once, when it is first worn)
		if (warrior(hero) && hero.armorAbility != null && hero.buff(TWBuffs.CrownStrength.class) == null){
			Buff.affect(hero, TWBuffs.CrownStrength.class);
			if (hero.pointsInTalent(Talent.ETERNAL_STRENGTH) >= 3) hero.STR += 4;
		}
	}
}

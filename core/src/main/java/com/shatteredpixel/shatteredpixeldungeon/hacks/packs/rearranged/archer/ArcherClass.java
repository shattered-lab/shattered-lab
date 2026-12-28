/*
 * Shattered Lab, content pack "Re-ARranged: Archer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The archer as a pack class: start kit, talents, critical hits of thrown weapons and every talent
 * effect. The fork wrote these into Hero, Talent, Dewdrop, HighGrass and other game files; here they sit
 * in the hooks of PackClass, and the few game files that had to call out do so in one marked line each.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer.abilities.Dash;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer.abilities.Hunt;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer.abilities.Snipe;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.PocketKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

public class ArcherClass extends PackClass {

	//first icon number of the archer's icon sheets
	public static final int ICONS = 5000;

	private final ContentPack pack;

	public ArcherClass(ContentPack pack) {
		this.pack = pack;
	}

	@Override
	public HeroClass cls() {
		return HeroClass.ARCHER;
	}

	@Override
	public ContentPack pack() {
		return pack;
	}

	@Override
	public int iconBase() {
		return ICONS;
	}

	@Override
	public void initHero(Hero hero) {
		(hero.belongings.weapon = new WornShortBow()).identify();

		PocketKnife knife = new PocketKnife();
		knife.identify().collect();

		ArrowBag bag = new ArrowBag();
		bag.identify().collect();

		ArrowBelt[] belts = {new ArrowBelt(), new ArrowBelt(), new ArrowBelt()};
		for (ArrowBelt belt : belts) belt.identify().collect();

		Dungeon.hero().quickslot.setSlot(0, hero.belongings.weapon);
		Dungeon.hero().quickslot.setSlot(1, knife);
		Dungeon.hero().quickslot.setSlot(2, bag);
		Dungeon.hero().quickslot.setSlot(3, belts[0]);

		new ScrollOfMagicMapping().identify();
		new PotionOfHaste().identify();
	}

	@Override
	public ArmorAbility[] armorAbilities() {
		return new ArmorAbility[]{new Dash(), new Hunt(), new Snipe()};
	}

	@Override
	public ClassArmor classArmor() {
		return new ArcherArmor();
	}

	//the fork gave the archer the huntress's bow fragment
	@Override
	public com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem remains() {
		return new com.shatteredpixel.shatteredpixeldungeon.items.remains.BowFragment();
	}

	@Override
	public void classTalents(int tier, ArrayList<Talent> out) {
		switch (tier) {
			case 1:
				Collections.addAll(out, Talent.FORCE_SAVING, Talent.ARCHERS_INTUITION, Talent.LEG_SWEEP,
						Talent.SURVIVAL_TECHNIQUE, Talent.DEXTERITY);
				break;
			case 2:
				Collections.addAll(out, Talent.FIGHTING_MEAL, Talent.FULLY_POTION, Talent.NATURE_FRIENDLY,
						Talent.PUSHBACK, Talent.ARCHERS_FORESIGHT, Talent.POWERFUL_CRIT);
				break;
			case 3:
				Collections.addAll(out, Talent.MAKESHIFT_BOW, Talent.FOLLOWUP_SHOOT);
				break;
		}
	}

	@Override
	public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out) {
		switch (sub) {
			case BOWMASTER:
				Collections.addAll(out, Talent.FASTSHOT, Talent.EXPANDED_POWER, Talent.MOVING_FOCUS,
						Talent.BOTTLE_EXPANSION, Talent.SPECTRE_ARROW, Talent.UNENCUMBERED_STEP);
				break;
			case JUGGLER:
				Collections.addAll(out, Talent.HABITUAL_HAND, Talent.SWIFT_JUGGLING, Talent.SKILLFUL_JUGGLING,
						Talent.FOCUS_MAINTAIN, Talent.FANCY_PERFORMANCE, Talent.TOUR_PERFORMANCE);
				break;
			case SHARPSHOOTER:
				Collections.addAll(out, Talent.HURRICANE, Talent.PERFECT_SHOT, Talent.FOCUS_SHOT,
						Talent.BULLSEYE, Talent.RANGED_LETHALITY, Talent.CHANNELING);
				break;
			default:
				break;
		}
	}

	@Override
	public int heroicEnergyIcon() {
		return ICONS + ArcherSheet.TALENT_HEROIC_ENERGY;
	}

	@Override
	public String spritesheet() {
		return ArcherSheet.HERO;
	}

	@Override
	public String splashArt() {
		return ArcherSheet.SPLASH;
	}

	@Override
	public String avatar() {
		return ArcherSheet.AVATAR;
	}

	@Override
	public String talentIcons() {
		return ArcherSheet.TALENT_ICONS;
	}

	@Override
	public String heroIcons() {
		return ArcherSheet.HERO_ICONS;
	}

	@Override
	public Image icon() {
		return new ItemSprite(ArcherSheet.ARROW_BAG);
	}

	@Override
	public Image tabIcon() {
		return new ItemSprite(ArcherSheet.BOW, null);
	}

	@Override
	public Image[] infoIcons() {
		return new Image[]{new TalentIcon(Talent.FORCE_SAVING),
				new ItemSprite(ArcherSheet.WORN_SHORTBOW),
				new ItemSprite(ArcherSheet.ARROW_BAG),
				new ItemSprite(ArcherSheet.ARROW)};
	}

	@Override
	public void onClassSet(Hero hero, boolean gained) {
		if (!gained) {
			Buff.detach(hero, BowMasterSkill.class);
			Buff.detach(hero, Juggling.class);
			Buff.detach(hero, SharpShooterBuff.class);
			Buff.detach(hero, SharpShooterBuff.SharpShootingCoolDown.class);
		}
	}

	//---------------- critical hits (thrown weapons and arrows) ----------------

	//set when the hero's last damage roll was a critical hit, to show the "!" of the damage text
	private static boolean lastWasCrit = false;

	public static float critChance(Hero hero, Weapon wep) {
		float chance = 0;

		if (hero.heroClass == HeroClass.ARCHER && wep instanceof MissileWeapon) {
			chance = 0.03f;
			chance += 0.03f * (hero.lvl - 1);
			chance = Math.min(chance, 0.3f);
			chance += Math.max(0, 0.03f * (hero.STR() - wep.STRReq()));
		}

		return GameMath.gate(0, chance, 2);
	}

	public static int criticalDamage(Hero hero, int damage, Weapon wep) {
		int max = wep.max();
		if (hero.STR() > wep.STRReq()) {
			max += hero.STR() - wep.STRReq();
		}
		float multi = 1f + Math.max(0, critChance(hero, wep) - 1);

		damage = (int) (max * 0.75f + damage * 0.25f);

		if (hero.hasTalent(Talent.POWERFUL_CRIT) && wep instanceof MissileWeapon) {
			multi += 0.1f * hero.pointsInTalent(Talent.POWERFUL_CRIT);
		}

		return Math.round(damage * multi);
	}

	//---------------- hooks ----------------

	@Override
	public int damageRoll(Hero hero, KindOfWeapon wep, int dmg) {
		lastWasCrit = false;
		if (hero.heroClass != HeroClass.ARCHER || !(wep instanceof Weapon)) return dmg;

		float chance = critChance(hero, (Weapon) wep);
		if (chance <= 0) return dmg;

		if (Random.Float() < chance) {
			lastWasCrit = true;
			dmg = criticalDamage(hero, dmg, (Weapon) wep);
		}
		return dmg;
	}

	@Override
	public String damageText(Char defender, Object src, String text) {
		if (lastWasCrit && src != null && Party.isHero(src) && Dungeon.hero().heroClass == HeroClass.ARCHER) {
			lastWasCrit = false;
			return text + "!";
		}
		return text;
	}

	@Override
	public String weaponInfo(Hero hero, Weapon wep) {
		if (hero.heroClass != HeroClass.ARCHER || !(wep instanceof MissileWeapon)) return null;
		float chance = critChance(hero, wep);
		if (chance <= 0) return null;
		return Messages.get(ArcherClass.class, "critchance", Messages.decimalFormat("#.##", 100 * chance));
	}

	@Override
	public float accuracy(Hero hero, Char target, float accuracy) {
		accuracy *= Juggling.accuracyFactor(hero);
		//a makeshift bow helps every class but the archer with thrown weapons
		if (hero.heroClass != HeroClass.ARCHER && hero.hasTalent(Talent.MAKESHIFT_BOW)
				&& hero.belongings.attackingWeapon() instanceof MissileWeapon) {
			accuracy *= 1f + 0.2f * hero.pointsInTalent(Talent.MAKESHIFT_BOW);
		}
		return accuracy;
	}

	@Override
	public void onKill(Hero hero, Mob mob) {
		Juggling.kill();
		SharpShooterBuff.kill();
	}

	@Override
	public int attackProc(Hero hero, Char enemy, int damage) {
		KindOfWeapon wep = hero.belongings.attackingWeapon();

		if (hero.hasTalent(Talent.FOLLOWUP_SHOOT) && enemy.alignment == Char.Alignment.ENEMY) {
			if (!(wep instanceof MissileWeapon)) {
				Buff.prolong(hero, FollowupShootTracker.class, 5f).object = enemy.id();
			} else if (hero.buff(FollowupShootTracker.class) != null
					&& hero.buff(FollowupShootTracker.class).object == enemy.id()) {
				damage = Math.round(damage * (1.0f + .1f * hero.pointsInTalent(Talent.FOLLOWUP_SHOOT)));
			}
		}

		if (wep instanceof Weapon) {
			Weapon weapon = (Weapon) wep;

			if (hero.buff(ForceSavingTracker.class) != null) {
				BowWeapon.pushEnemy(weapon, hero, enemy, 1 + hero.pointsInTalent(Talent.FORCE_SAVING));
				hero.buff(ForceSavingTracker.class).detach();
			}

			if (enemy instanceof Mob && enemy.buff(SurprisePanicTracker.class) == null
					&& hero.hasTalent(Talent.LEG_SWEEP) && !enemy.flying) {
				if (((Mob) enemy).surprisedBy(hero)) {
					new FlavourBuff() {
						{
							actPriority = VFX_PRIO;
						}

						public boolean act() {
							Buff.affect(target, Cripple.class, 1 + hero.pointsInTalent(Talent.LEG_SWEEP));
							return super.act();
						}
					}.attachTo(enemy);
				}
				Buff.affect(enemy, SurprisePanicTracker.class);
			}

			if (hero.hasTalent(Talent.PUSHBACK) && !(wep instanceof BowWeapon)) {
				if (Dungeon.level.adjacent(hero.pos, enemy.pos)
						&& ((enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) || Random.Float() < 0.4f)) {
					BowWeapon.pushEnemy(weapon, hero, enemy, hero.pointsInTalent(Talent.PUSHBACK));
				}
			}
		}

		return damage;
	}

	@Override
	public boolean quickMeal(Hero hero) {
		return hero.hasTalent(Talent.FIGHTING_MEAL);
	}

	@Override
	public void onFoodEaten(Hero hero, float foodVal, Item food) {
		if (hero.hasTalent(Talent.FORCE_SAVING)) {
			Buff.affect(hero, ForceSavingTracker.class);
		}
		if (hero.hasTalent(Talent.FIGHTING_MEAL)) {
			Buff.affect(hero, Adrenaline.class, 1 + hero.pointsInTalent(Talent.FIGHTING_MEAL));
		}
	}

	@Override
	public void onItemEquipped(Hero hero, Item item) {
		if (hero.hasTalent(Talent.ARCHERS_INTUITION) && item instanceof BowWeapon) {
			item.identify();
		}
	}

	@Override
	public void onItemCollected(Hero hero, Item item) {
		if (hero.pointsInTalent(Talent.ARCHERS_INTUITION) == 2 && item instanceof BowWeapon) {
			item.cursedKnown = true;
		}
	}

	@Override
	public void onTalentUpgraded(Hero hero, Talent talent) {
		if (talent == Talent.MAKESHIFT_BOW && hero.heroClass == HeroClass.ARCHER) {
			BowWeapon bow = null;
			switch (hero.pointsInTalent(Talent.MAKESHIFT_BOW)) {
				case 1:
					bow = new Bow();
					break;
				case 2:
					bow = new LongBow();
					break;
				case 3:
					bow = new GreatBow();
					break;
				default:
					break;
			}
			if (bow != null) giveBow(hero, bow);
		}

		if (talent == Talent.ARCHERS_INTUITION && hero.heroClass == HeroClass.ARCHER
				&& hero.pointsInTalent(Talent.ARCHERS_INTUITION) == 2) {
			giveBow(hero, new ShortBow());
		}
	}

	private static void giveBow(Hero hero, BowWeapon bow) {
		bow.identify();
		if (bow.doPickUp(hero)) {
			GLog.i(Messages.get(hero, "you_now_have", bow.name()));
			hero.spend(-1);
		} else {
			Dungeon.level.drop(bow, hero.pos).sprite.drop();
		}
	}

	//---------------- calls from the few game files that name the archer ----------------

	public static float moveSpeed(Hero hero) {
		return BowMasterSkill.speedBoost(hero);
	}

	public static void onStep() {
		BowMasterSkill.move();
		Juggling.move();
	}

	//survival technique: a dewdrop picked up shields
	public static void dewdrop(Hero hero) {
		if (hero.hasTalent(Talent.SURVIVAL_TECHNIQUE)) {
			Buff.affect(hero, Barrier.class).setShield(2 + 3 * hero.pointsInTalent(Talent.SURVIVAL_TECHNIQUE));
		}
	}

	//nature friendly: walking through high grass gives barkskin
	public static void grass(Char ch) {
		if (ch instanceof Hero && ((Hero) ch).hasTalent(Talent.NATURE_FRIENDLY)) {
			Barkskin.conditionallyAppend(ch, 1 + 2 * ((Hero) ch).pointsInTalent(Talent.NATURE_FRIENDLY), 3);
		}
	}

	//fully potion: a potion drunk fills the stomach
	public static void potionUsed(Hero hero, int cell, float factor) {
		if (hero.hasTalent(Talent.FULLY_POTION) && cell == hero.pos) {
			Hunger hunger = hero.buff(Hunger.class);
			if (hunger != null) {
				hunger.satisfy(factor * (10 + 20 * hero.pointsInTalent(Talent.FULLY_POTION)));
			}
		}
	}

	//archer's foresight: arriving on a level may show all its traps (the same on every visit of a level)
	public static void foresight() {
		Hero hero = Dungeon.hero();
		if (hero == null || !hero.hasTalent(Talent.ARCHERS_FORESIGHT)) return;
		if (!(Dungeon.level instanceof RegularLevel) || Dungeon.branch != 0) return;

		boolean show;
		Random.pushGenerator(Dungeon.seedCurDepth() + 1);
		try {
			show = Random.Float() < 0.2f + 0.3f * hero.pointsInTalent(Talent.ARCHERS_FORESIGHT);
		} finally {
			Random.popGenerator();
		}
		if (show) {
			boolean[] mapped = Dungeon.level.mapped;
			for (int i = 0; i < Dungeon.level.length(); i++) {
				Trap trap = Dungeon.level.traps.get(i);
				if (trap != null) {
					mapped[i] = true;
					Dungeon.level.discover(i);
				}
			}
		}
	}

	//the tengu's mask: the sharpshooter gets his burst
	public static void chosen(Hero hero, HeroSubClass way) {
		if (way == HeroSubClass.SHARPSHOOTER) {
			Buff.affect(hero, SharpShooterBuff.class);
		}
	}

	//the juggler's action: a thrown weapon he is strong enough for can be juggled
	public static final String AC_JUGGLE = "JUGGLE";
	public static final String AC_SCRAP_ARCHER = "SCRAP_ARCHER";

	private static boolean jugglable(MissileWeapon wep, Hero hero) {
		return hero.subClass == HeroSubClass.JUGGLER && wep.STRReq() <= hero.STR() && !(wep instanceof ArcherMissile);
	}

	public static void juggleAction(MissileWeapon wep, Hero hero, ArrayList<String> actions) {
		if (jugglable(wep, hero)) actions.add(AC_JUGGLE);
	}

	public static String juggleDefault(MissileWeapon wep, String normal) {
		if (Dungeon.hero() != null && jugglable(wep, Dungeon.hero())) {
			wep.usesTargeting = false;
			return AC_JUGGLE;
		}
		if (AC_JUGGLE.equals(normal)) return null;
		return normal;
	}

	public static void juggleExecute(MissileWeapon wep, Hero hero, String action) {
		if (!AC_JUGGLE.equals(action)) return;
		Item i = wep.split(1);
		if (i == null) {
			i = wep;
			wep.detach(hero.belongings.backpack);
		}
		if (i instanceof MissileWeapon) {
			Buff.affect(hero, Juggling.class).juggle(hero, (MissileWeapon) i, true);
		}
		Item.updateQuickslot();
	}

	//the archer breaks a spare melee weapon into a random thrown weapon
	public static void scrapAction(MeleeWeapon wep, Hero hero, ArrayList<String> actions) {
		if (!wep.isEquipped(hero) && hero.heroClass == HeroClass.ARCHER && !(wep instanceof BowWeapon)
				&& wep.getClass().getSimpleName().indexOf("Pickaxe") < 0) {
			actions.add(AC_SCRAP_ARCHER);
		}
	}

	public static void scrapExecute(MeleeWeapon wep, Hero hero, String action) {
		if (!AC_SCRAP_ARCHER.equals(action)) return;
		wep.detach(hero.belongings.backpack);
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		CellEmitter.center(hero.pos).burst(Speck.factory(Speck.STAR), 7);
		GLog.p(Messages.get(ArcherClass.class, "scrap"));
		MissileWeapon result = Generator.randomMissile(true);
		if (!result.doPickUp(hero, hero.pos)) {
			GLog.i(Messages.get(Dungeon.hero(), "you_now_have", result.name()));
			hero.spend(-1);
			Dungeon.level.drop(result, hero.pos).sprite.drop();
		}
		Item.updateQuickslot();
	}

	//---------------- trackers ----------------

	//after a meal the next hit pushes the enemy away
	public static class ForceSavingTracker extends Buff {
		@Override
		public int icon() {
			return BuffIndicator.WEAPON;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(1f, 1f, 0);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc");
		}
	}

	//a melee hit makes the next shot at the same enemy hit harder
	public static class FollowupShootTracker extends FlavourBuff {
		public int object;

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.INVERT_MARK;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(1f, 0f, 0.5f);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, 1f - (visualcooldown() / 5));
		}

		private static final String OBJECT = "object";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(OBJECT, object);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			object = bundle.getInt(OBJECT);
		}
	}

	//leg sweep works once on each enemy
	public static class SurprisePanicTracker extends Buff {
	}
}

/*
 * Shattered Lab, content pack "Re-ARranged: Samurai".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Samurai (HeroClass.SAMURAI): his kit, talents and looks, and the game hooks of his critical hits,
 * sheath, subclasses and armor abilities (the fork's code in Hero, Char, Mob, Level, Armor and Talent).
 *
 * Critical hits: every weapon attack of a samurai has a chance to be critical (1% + 1% per level above 1,
 * + 2% per point of strength above the weapon's requirement, plus talents and the sheath). A critical hit
 * deals 75% of the weapon's top damage plus 25% of the rolled damage, more with lethal power; a chance
 * above 100% adds its excess as extra damage. Heroes with no chance draw no random number.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Combo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee.WornKatana;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.abilities.Awake;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.abilities.KunaiThrow;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.abilities.ShadowBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.watabou.noosa.Image;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

public class SamuraiClass extends PackClass {

	//first icon number of the samurai's icon sheets
	public static final int ICONS = 1000;

	private final ContentPack pack;

	public SamuraiClass(ContentPack pack){
		this.pack = pack;
	}

	@Override
	public HeroClass cls(){
		return HeroClass.SAMURAI;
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
	public void initHero(Hero hero){
		(hero.belongings.weapon = new WornKatana()).identify();

		Sheath sheath = new Sheath();
		sheath.collect();

		ThrowingKnife knives = new ThrowingKnife();
		knives.identify().collect();

		Dungeon.hero().quickslot.setSlot(0, sheath);
		Dungeon.hero().quickslot.setSlot(1, knives);

		new ScrollOfRetribution().identify();
		new PotionOfStrength().identify();
	}

	@Override
	public ArmorAbility[] armorAbilities(){
		return new ArmorAbility[]{new Awake(), new ShadowBlade(), new KunaiThrow()};
	}

	@Override
	public ClassArmor classArmor(){
		return new SamuraiArmor();
	}

	@Override
	public RemainsItem remains(){
		return new SheathFragment();
	}

	@Override
	public void classTalents(int tier, ArrayList<Talent> out){
		switch (tier){
			case 1:
				Collections.addAll(out, Talent.BASIC_PRACTICE, Talent.MASTERS_INTUITION, Talent.DRAWING_ENHANCE,
						Talent.PARRING, Talent.ADRENALINE_SURGE);
				break;
			case 2:
				Collections.addAll(out, Talent.CRITICAL_MEAL, Talent.INSCRIBED_LETHALITY, Talent.UNEXPECTED_SLASH,
						Talent.DRAGONS_EYE, Talent.WEAPON_MASTERY, Talent.CRITICAL_THROW);
				break;
			case 3:
				Collections.addAll(out, Talent.QUICK_SHEATHING, Talent.LETHAL_POWER);
				break;
		}
	}

	@Override
	public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out){
		switch (sub){
			case SLASHER:
				Collections.addAll(out, Talent.MIND_FOCUSING, Talent.STORED_POWER, Talent.ARCANE_POWER,
						Talent.ENERGY_COLLECT, Talent.ENERGY_SAVING, Talent.WIND_BLAST);
				break;
			case MASTER:
				Collections.addAll(out, Talent.ENHANCED_CRIT, Talent.POWERFUL_SLASH, Talent.STATIC_PREPARATION,
						Talent.ACCELERATION, Talent.INNER_EYE, Talent.DYNAMIC_PREPARATION);
				break;
			case SLAYER:
				Collections.addAll(out, Talent.FASTER_THAN_LIGHT, Talent.AFTERIMAGE, Talent.QUICK_RECOVER,
						Talent.HASTE_EVASION, Talent.ACCELERATED_LETHALITY, Talent.STABLE_BARRIER);
				break;
			default:
				break;
		}
	}

	@Override
	public int heroicEnergyIcon(){
		return ICONS + SamuraiSheet.TALENT_HEROIC_ENERGY;
	}

	@Override
	public String spritesheet(){
		return SamuraiSheet.HERO;
	}

	@Override
	public String splashArt(){
		return SamuraiSheet.SPLASH;
	}

	@Override
	public String avatar(){
		return SamuraiSheet.AVATAR;
	}

	@Override
	public String talentIcons(){
		return SamuraiSheet.TALENT_ICONS;
	}

	@Override
	public String heroIcons(){
		return SamuraiSheet.HERO_ICONS;
	}

	@Override
	public Image icon(){
		return new ItemSprite(SamuraiSheet.SHEATH);
	}

	@Override
	public Image tabIcon(){
		return new ItemSprite(ExtrasSheet.LONG_KATANA, null);
	}

	@Override
	public Image[] infoIcons(){
		return new Image[]{new TalentIcon(Talent.BASIC_PRACTICE),
				new ItemSprite(SamuraiSheet.SHEATH),
				new ItemSprite(ExtrasSheet.WORN_KATANA),
				new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
	}

	@Override
	public void onClassSet(Hero hero, boolean gained){
		if (!gained){
			Buff.detach(hero, Sheath.Sheathing.class);
			Buff.detach(hero, SwordAura.class);
			Buff.detach(hero, Awakening.class);
		}
	}

	//---------------- critical hits ----------------

	public static float critChance(Hero hero, Weapon wep){
		float chance = 0;

		if (hero.heroClass == HeroClass.SAMURAI){
			chance = 0.01f;
			chance += 0.01f * (hero.lvl - 1);
			chance += Math.max(0, (0.02f + 0.005f * hero.pointsInTalent(Talent.WEAPON_MASTERY)) * (hero.STR() - wep.STRReq()));
		}

		if (hero.buff(Sheath.CertainCrit.class) != null){
			chance += 1f;
		}

		if (hero.hasTalent(Talent.BASIC_PRACTICE)){
			chance += 0.02f * hero.pointsInTalent(Talent.BASIC_PRACTICE);
		}

		if (wep instanceof MissileWeapon && hero.hasTalent(Talent.CRITICAL_THROW)){
			chance += 0.125f * hero.pointsInTalent(Talent.CRITICAL_THROW);
		}

		Awakening awakening = hero.buff(Awakening.class);
		if (awakening != null && awakening.isAwaken()){
			if (hero.hasTalent(Talent.ACCELERATED_LETHALITY)){
				chance += 0.1f * hero.pointsInTalent(Talent.ACCELERATED_LETHALITY);
			}
			//1% per point of evasion above a naked hero's
			if (hero.buff(Combo.ParryTracker.class) == null){
				chance += Math.max(0, 0.01f * (hero.defenseSkill(null) - (4 + hero.lvl)));
			}
		}

		Sheath.Sheathing sheathing = hero.buff(Sheath.Sheathing.class);
		if (hero.hasTalent(Talent.UNEXPECTED_SLASH) && sheathing != null){
			chance += 0.1f * hero.pointsInTalent(Talent.UNEXPECTED_SLASH);
		}

		if (sheathing != null){
			if (Sheath.isFlashSlash(hero) && hero.belongings.attackingWeapon() instanceof MeleeWeapon){
				switch (hero.pointsInTalent(Talent.ENHANCED_CRIT)){
					case 0: default:
						chance *= 1.5f;
						break;
					case 1:
						chance *= 1.6f;
						break;
					case 2:
						chance *= 1.75f;
						break;
					case 3:
						chance *= 2f;
						break;
				}
			} else {
				chance *= 1.2f;
			}
			chance += 0.05f;
		}

		return GameMath.gate(0, chance, 2);
	}

	public static int criticalDamage(Hero hero, int damage, Weapon wep){
		int max = wep.max();
		if (hero.STR() > wep.STRReq()){
			max += hero.STR() - wep.STRReq();
		}
		float multi = 1f + Math.max(0, critChance(hero, wep) - 1);

		damage = (int) (max * 0.75f + damage * 0.25f);

		multi += 0.05f * hero.pointsInTalent(Talent.LETHAL_POWER);

		if (Sheath.isFlashSlash(hero)){
			multi += 0.15f * hero.pointsInTalent(Talent.POWERFUL_SLASH);
		}

		Buff.affect(hero, Sheath.CriticalAttack.class);

		Awakening awakening = hero.buff(Awakening.class);
		if (awakening != null && awakening.isAwaken() && hero.hasTalent(Talent.STABLE_BARRIER)){
			int maxShield = Math.round(hero.HT * 0.2f * hero.pointsInTalent(Talent.STABLE_BARRIER));
			int curShield = hero.buff(Barrier.class) != null ? hero.buff(Barrier.class).shielding() : 0;
			int shield = Math.min(1, maxShield - curShield);
			if (shield > 0){
				Buff.affect(hero, Barrier.class).incShield(shield);
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
			}
		}

		return Math.round(damage * multi);
	}

	//---------------- hooks ----------------

	@Override
	public float accuracy(Hero hero, Char target, float accuracy){
		if (hero.buff(Sheath.Sheathing.class) != null){
			accuracy *= 1.2f;
			//the flash slash always hits
			if (Sheath.isFlashSlash(hero)) accuracy = Float.POSITIVE_INFINITY;
		}
		return accuracy;
	}

	@Override
	public boolean dodgesAll(Hero hero){
		return hero.buff(EvasiveMove.class) != null;
	}

	@Override
	public void onDodge(Hero hero){
		Awakening awakening = hero.buff(Awakening.class);
		if (awakening != null && awakening.isAwaken() && hero.hasTalent(Talent.HASTE_EVASION)){
			Buff.prolong(hero, Haste.class, 1 + hero.pointsInTalent(Talent.HASTE_EVASION));
		}
	}

	@Override
	public int drRoll(Hero hero, int dr){
		if (hero.hasTalent(Talent.PARRING)){
			dr += Random.NormalIntRange(0, 1 + hero.pointsInTalent(Talent.PARRING));
		}
		return dr;
	}

	@Override
	public int damageRoll(Hero hero, KindOfWeapon wep, int dmg){
		Sheath.CriticalAttack old = hero.buff(Sheath.CriticalAttack.class);
		if (old != null) old.detach();

		if (!(wep instanceof Weapon)) return dmg;
		float chance = critChance(hero, (Weapon) wep);
		if (chance <= 0) return dmg;

		if (Random.Float() < chance){
			dmg = criticalDamage(hero, dmg, (Weapon) wep);
		} else if (Sheath.isFlashSlash(hero)){
			Buff.prolong(hero, Sheath.FlashSlashCooldown.class, (30 - 5 * hero.pointsInTalent(Talent.STATIC_PREPARATION)) - 1);
		}
		return dmg;
	}

	@Override
	public float attackSpeed(Hero hero){
		if (hero.buff(ShadowBlade.ShadowBladeTracker.class) != null){
			return ShadowBlade.speedFactor(hero);
		}
		return 1f;
	}

	@Override
	public boolean attackUsesTurn(Hero hero){
		Awakening awakening = hero.buff(Awakening.class);
		if (awakening != null && awakening.isAwaken() && hero.buff(Sheath.CriticalAttack.class) != null){
			return false;
		}
		return !Sheath.isFlashSlash(hero);
	}

	@Override
	public void afterAttack(Hero hero, Char target, boolean hit){
		if (hero.buff(Sheath.Sheathing.class) != null){
			hero.buff(Sheath.Sheathing.class).detach();
			if (target != null && !target.isAlive() && hero.hasTalent(Talent.QUICK_SHEATHING)
					&& Random.Float() < hero.pointsInTalent(Talent.QUICK_SHEATHING) / 3f){
				Buff.affect(hero, Sheath.Sheathing.class);
			}
		}

		Sheath.CriticalAttack crit = hero.buff(Sheath.CriticalAttack.class);
		if (crit != null) crit.detach();
	}

	@Override
	public void act(Hero hero){
		if (hero.subClass == HeroSubClass.SLAYER && hero.buff(Awakening.class) == null){
			Buff.affect(hero, Awakening.class).indicate();
		}
		//a critical thrown hit has no attack end to clear it
		Sheath.CriticalAttack crit = hero.buff(Sheath.CriticalAttack.class);
		if (crit != null) crit.detach();
	}

	@Override
	public int attackProc(Hero hero, Char enemy, int dmg){
		if (hero.hasTalent(Talent.DRAWING_ENHANCE) && hero.buff(Sheath.Sheathing.class) != null){
			dmg += 1 + hero.pointsInTalent(Talent.DRAWING_ENHANCE);
		}

		Sheath.DashAttackTracker dash = hero.buff(Sheath.DashAttackTracker.class);
		if (dash != null){
			if (hero.hasTalent(Talent.ACCELERATION)){
				Sheath.DashAttackAcceleration acc = Buff.prolong(hero, Sheath.DashAttackAcceleration.class, Sheath.DashAttackAcceleration.DURATION);
				acc.hit(hero);
				dmg = Math.round(dmg * acc.getDmgMulti());
			}
			dash.detach();
		}

		ShadowBlade.ShadowBladeTracker shadow = hero.buff(ShadowBlade.ShadowBladeTracker.class);
		if (shadow != null){
			dmg = Math.round(dmg * 0.5f) + shadow.pendingBonus;
			shadow.pendingBonus = 0;
		}

		if (hero.subClass == HeroSubClass.SLASHER){
			Buff.affect(hero, SwordAura.class).hit(dmg);
		}

		Sheath.CertainCrit certain = hero.buff(Sheath.CertainCrit.class);
		if (certain != null) certain.hit();

		return dmg;
	}

	@Override
	public float attackMulti(Hero hero, Char attacker, Char defender){
		if (hero.buff(Awake.AwakeTracker.class) != null && (attacker == hero || defender == hero)){
			return Awake.damageFactor(hero);
		}
		return 1f;
	}

	//shadow blade: half of the hits ignore armor
	@Override
	public int attackerDr(Hero hero, Char enemy, int dr){
		ShadowBlade.ShadowBladeTracker shadow = hero.buff(ShadowBlade.ShadowBladeTracker.class);
		if (shadow != null){
			shadow.pendingBonus = 0;
			if (Random.Int(2) == 0){
				if (hero.hasTalent(Talent.CRITICAL_SHADOW)){
					shadow.pendingBonus = Random.NormalIntRange(0, 5 * hero.pointsInTalent(Talent.CRITICAL_SHADOW));
				}
				if (hero.hasTalent(Talent.HERBAL_SHADOW)){
					int heal = Math.min(hero.pointsInTalent(Talent.HERBAL_SHADOW), hero.HT - hero.HP);
					if (heal > 0){
						hero.HP += heal;
						hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
					}
				}
				return 0;
			}
		}
		return dr;
	}

	@Override
	public void onKill(Hero hero, Mob mob){
		if (hero.hasTalent(Talent.ADRENALINE_SURGE)){
			Buff.prolong(hero, Adrenaline.class, 1 + 2 * hero.pointsInTalent(Talent.ADRENALINE_SURGE));
		}
	}

	//a sheathing samurai closes his eyes and only senses the cells next to him
	@Override
	public boolean eyesClosed(Hero hero){
		return hero.buff(Sheath.Sheathing.class) != null;
	}

	@Override
	public int mindVisionRange(Hero hero, int range){
		int bonus = 0;
		if (hero.hasTalent(Talent.DRAGONS_EYE) && hero.buff(Sheath.Sheathing.class) != null){
			bonus += 2 + hero.pointsInTalent(Talent.DRAGONS_EYE);
		}
		if (hero.hasTalent(Talent.INNER_EYE) && hero.buff(Sheath.DashAttackVision.class) != null){
			bonus += 3 * hero.pointsInTalent(Talent.INNER_EYE);
		}
		return Math.max(range, bonus);
	}

	@Override
	public float evasion(Hero hero, Armor armor, float evasion, int excessStr){
		Awakening awakening = hero.buff(Awakening.class);
		if (awakening != null){
			evasion += awakening.evasionBonus(hero.lvl, excessStr);
		}
		return evasion;
	}

	@Override
	public String weaponInfo(Hero hero, Weapon wep){
		if (wep instanceof MeleeWeapon && !wep.isEquipped(hero)) return null;
		float chance = critChance(hero, wep);
		if (chance <= 0) return null;
		return Messages.get(SamuraiClass.class, "critchance", Messages.decimalFormat("#.##", 100 * chance));
	}

	@Override
	public boolean quickMeal(Hero hero){
		return hero.hasTalent(Talent.CRITICAL_MEAL);
	}

	@Override
	public String damageText(Char defender, Object src, String text){
		if (src != null && Party.isHero(src) && Dungeon.hero().buff(Sheath.CriticalAttack.class) != null){
			return text + "!";
		}
		return text;
	}

	@Override
	public void onTalentUpgraded(Hero hero, Talent talent){
		if (talent == Talent.DRAGONS_EYE){
			Dungeon.observe();
		}
		if (talent == Talent.MASTERS_INTUITION && hero.belongings.weapon instanceof MeleeWeapon){
			identify(hero.belongings.weapon);
		}
		if (talent == Talent.STORED_POWER){
			BuffIndicator.refreshHero();
		}
	}

	@Override
	public void onFoodEaten(Hero hero, float foodVal, Item food){
		if (hero.hasTalent(Talent.CRITICAL_MEAL)){
			Buff.affect(hero, Sheath.CertainCrit.class).set(hero.pointsInTalent(Talent.CRITICAL_MEAL));
		}
	}

	@Override
	public void onScrollUsed(Hero hero, float factor){
		int hits = (int) (factor * hero.pointsInTalent(Talent.INSCRIBED_LETHALITY));
		if (hits > 0){
			Buff.affect(hero, Sheath.CertainCrit.class).set(hits);
		}
	}

	@Override
	public void onItemEquipped(Hero hero, Item item){
		if (hero.hasTalent(Talent.MASTERS_INTUITION) && item instanceof MeleeWeapon){
			identify(item);
		}
	}

	@Override
	public void onItemCollected(Hero hero, Item item){
		if (hero.pointsInTalent(Talent.MASTERS_INTUITION) == 2 && item instanceof MeleeWeapon){
			item.cursedKnown = true;
		}
	}

	private static void identify(Item item){
		if (ShardOfOblivion.passiveIDDisabled()){
			if (item instanceof Weapon) ((Weapon) item).setIDReady();
		} else {
			item.identify();
		}
	}
}

/*
 * Shattered Lab
 * A hero class added by a content pack (ContentPack.heroClasses()).
 *
 * The class itself is a HeroClass constant appended after CLERIC; its subclasses are HeroSubClass constants
 * and its talents Talent constants, appended the same way. Saves store their names, so they are never
 * renamed or removed. Everything else lives in the pack: this object tells the game's //SHD hooks what
 * the class starts with, how it looks and how its talents work. PackClasses is the registry the hooks call.
 *
 * Icons of talents, subclasses, armor abilities and action buttons are ints. An icon from iconBase() to
 * iconBase()+999 is a 16x16 cell (numbered row by row) of this class's talentIcons() sheet for talents, or
 * of its heroIcons() sheet for the others. Each class picks its own base: 1000, 2000, ...
 *
 * The methods under "hooks" are called for every registered class, whatever the hero's class and
 * whether the pack is on: a save keeps playing with the pack switched off, and a hero can carry another
 * class's buffs after a cheat class change. Each must first check its own talents or buffs, do nothing
 * otherwise, and then draw no random numbers, so other classes play exactly as before.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;

import java.util.ArrayList;

public abstract class PackClass {

	//the class's HeroClass constant
	public abstract HeroClass cls();

	//the pack whose switch offers the class at hero select
	public abstract ContentPack pack();

	//first icon number of this class's icon sheets (1000, 2000, ...), unique per class
	public abstract int iconBase();

	//the starting kit, given after the items every hero gets (cloth armor, food, velvet pouch, waterskin,
	//known scroll of identify); talents are already set up
	public abstract void initHero(Hero hero);

	public abstract ArmorAbility[] armorAbilities();

	//the armor the king's crown turns worn armor into
	public abstract ClassArmor classArmor();

	//what remains of a hero of this class in a later run's bones; null gives a seal shard
	public RemainsItem remains(){
		return null;
	}

	//class talents of tier 1, 2 or 3 (as Talent.initClassTalents)
	public abstract void classTalents(int tier, ArrayList<Talent> out);

	//talents of one of the class's subclasses, shown in tier 3 after the class talents
	public abstract void subclassTalents(HeroSubClass sub, ArrayList<Talent> out);

	//the class's picture for the universal heroic energy talent, a cell of talentIcons()
	public abstract int heroicEnergyIcon();

	//hero sprite sheet, laid out like sprites/warrior.png (12x15 frames, a row per armor tier), unless the
	//class gives its own animations and still frame below
	public abstract String spritesheet();

	//the sheet has frames of its own size and the class gives heroAnimations and heroStill
	public boolean ownFrames(){
		return false;
	}

	//animations of a sheet with frames of another size: {idle, run, die, attack, zap, operate, fly, read}
	//for the armor tier
	public MovieClip.Animation[] heroAnimations(int tier){
		return null;
	}

	//a still frame of the hero in armor of the tier (avatars, hero select button, game slots)
	public Image heroStill(int tier){
		return null;
	}

	//Hero.tier: the row of the sprite sheet the hero wears now, or -1 for the one of the worn armor
	public int costume(Hero hero){
		return -1;
	}

	//hero select background, 800x450 like splashes/warrior.jpg
	public abstract String splashArt();

	//a 24x32 portrait for the surface scene after a win
	public abstract String avatar();

	public abstract String talentIcons();

	public abstract String heroIcons();

	//the class's emblem (start scene, rankings), like the warrior's seal
	public abstract Image icon();

	//tab icon of the class info window
	public Image tabIcon(){
		return icon();
	}

	//icons beside the paragraphs of the class description (<class>_desc): one per paragraph
	public abstract Image[] infoIcons();

	//the cheat hero editor made the hero this class (gained) or another one (!gained): add or take away
	//what the class needs that isn't an item (buffs, action buttons)
	public void onClassSet(Hero hero, boolean gained){}

	//---------------- hooks ----------------

	//Hero.attackSkill: accuracy multiplier
	public float accuracy(Hero hero, Char target, float accuracy){
		return accuracy;
	}

	//Hero.defenseSkill: true makes the hero dodge every attack
	public boolean dodgesAll(Hero hero){
		return false;
	}

	//Hero.defenseVerb: the hero dodged an attack
	public void onDodge(Hero hero){}

	//Hero.drRoll
	public int drRoll(Hero hero, int dr){
		return dr;
	}

	//Hero.damageRoll, right after the weapon's own roll
	public int damageRoll(Hero hero, KindOfWeapon wep, int dmg){
		return dmg;
	}

	//Hero.attackDelay: attack speed multiplier
	public float attackSpeed(Hero hero){
		return 1f;
	}

	//Hero.onAttackComplete: false makes the melee attack take no time
	public boolean attackUsesTurn(Hero hero){
		return true;
	}

	//Hero.onAttackComplete, after the attack and its time
	public void afterAttack(Hero hero, Char target, boolean hit){}

	//Hero.act, at the start of the hero's turn
	public void act(Hero hero){}

	//Talent.onAttackProc: the hero hit enemy for dmg
	public int attackProc(Hero hero, Char enemy, int dmg){
		return dmg;
	}

	//Char.attack(enemy): damage multiplier of a plain attack between attacker and defender
	public float attackMulti(Hero hero, Char attacker, Char defender){
		return 1f;
	}

	//Char.attack: the armor of enemy that the hero's hit has to get through
	public int attackerDr(Hero hero, Char enemy, int dr){
		return dr;
	}

	//Mob.die: the hero killed an enemy
	public void onKill(Hero hero, Mob mob){}

	//Level.updateFieldOfView: true while the hero sees only the cells next to him (eyes closed)
	public boolean eyesClosed(Hero hero){
		return false;
	}

	//Level.updateFieldOfView: radius of the hero's mind vision
	public int mindVisionRange(Hero hero, int range){
		return range;
	}

	//Armor.evasionFactor: evasion of the hero in this armor; excessStr is strength above its requirement
	public float evasion(Hero hero, Armor armor, float evasion, int excessStr){
		return evasion;
	}

	//MeleeWeapon.info and MissileWeapon.info: a paragraph to add, or null
	public String weaponInfo(Hero hero, Weapon wep){
		return null;
	}

	//food: true makes eating take 1 turn like the meal talents
	public boolean quickMeal(Hero hero){
		return false;
	}

	//Char.damage: the damage number shown over a char hit by src
	public String damageText(Char defender, Object src, String text){
		return text;
	}

	public void onTalentUpgraded(Hero hero, Talent talent){}

	public void onFoodEaten(Hero hero, float foodVal, Item food){}

	//factor is 2 for scrolls of upgrade and transmutation and the like, as in Talent.onScrollUsed
	public void onScrollUsed(Hero hero, float factor){}

	public void onItemEquipped(Hero hero, Item item){}

	public void onItemCollected(Hero hero, Item item){}

	//Hero.speed: the hero's movement speed
	public float speed(Hero hero, float speed){
		return speed;
	}

	//Hero.defenseProc: damage of a hit on the hero before his armor takes its share (after the worn armor's proc)
	public int defenseProc(Hero hero, Char enemy, int damage){
		return damage;
	}

	//Hero.damage: damage the hero is about to take, after his own reductions
	public int damageTaken(Hero hero, int dmg, Object src){
		return dmg;
	}

	//Hero.glyphLevel: level of a glyph that works from something besides the worn armor, -1 for none
	public int glyphLevel(Hero hero, Class<? extends Armor.Glyph> glyph){
		return -1;
	}

	//Hero.die, before anything else (ankhs): true makes the hero live on
	public boolean preventDeath(Hero hero, Object cause){
		return false;
	}

	//Hero.isAlive: true keeps the hero alive at 0 health
	public boolean aliveAtZero(Hero hero){
		return false;
	}

	//Hero.earnExp: the hero gained a level
	public void onLevelUp(Hero hero){}

	//Char.attack: true makes the hero take a hit meant for his ally instead
	public boolean takesHitFor(Hero hero, Char ally){
		return false;
	}

	//Char.attack: damage multiplier of a hit the hero took for an ally
	public float hitForMulti(Hero hero){
		return 1f;
	}

	//Char.resist: multiplier of the hero's damage from an effect
	public float resist(Hero hero, Class effect){
		return 1f;
	}

	//Armor.DRMax: the armor's top damage reduction at upgrade level lvl, for the hero wearing it
	public int armorMax(Hero hero, Armor armor, int lvl, int max){
		return max;
	}

	//UpgradeDust.boost (Item.buffedLvl): extra upgrade levels of the hero's equipped armor or weapon
	public int itemBoost(Hero hero, Item item){
		return 0;
	}

	//---------------- added for the Gunner (pack rearranged_gunner) ----------------

	//ids of other packs the class needs: it is offered only while they are on too (PackClasses.available)
	public String[] needsPacks(){
		return new String[0];
	}

	//Char.stealth, for the hero
	public float stealth(Hero hero, float stealth){
		return stealth;
	}

	//a factor on the hero's view distance (Level.updateFieldOfView and Dungeon.observe)
	public float viewDistance(Hero hero){
		return 1f;
	}

	//Hunger.act: true means the hero gets no hungrier this turn
	public boolean noHunger(Hero hero){
		return false;
	}

	//Hero.rest, after the time is spent
	public void onRest(Hero hero, boolean fullRest){}

	//Hero.getCloser: the hero took one step and spent its time
	public void onMove(Hero hero){}

	//Hero.spendConstant: the hero spends time on anything (also 0)
	public void onSpend(Hero hero, float time){}

	//HighGrass.trample and Hero.canSelfTrample: the hero leaves high grass furrowed, as the Huntress does
	public boolean keepsGrass(Hero hero){
		return false;
	}

	//HighGrass.trample: the hero stepped into high grass
	public void onGrassTrampled(Hero hero){}

	//Mob.die: a monster died, from any cause
	public void onMobDie(Hero hero, Mob mob, Object cause){}

	//Item.actions: actions the class adds to an item
	public void itemActions(Hero hero, Item item, ArrayList<String> actions){}

	//Item.execute: runs an action the class added
	public void itemExecute(Hero hero, Item item, String action){}

	//Hero.STR: strength added on top of the hero's own (buffs, talents)
	public int strBonus(Hero hero){
		return 0;
	}

	//Hero.updateHT (through AntiworldItems.heroHT): maximum HP added before the ring of might multiplies it
	public int htBonus(Hero hero){
		return 0;
	}

	//Hero.maxExp: experience the hero needs for the next level
	public int maxExp(Hero hero, int exp){
		return exp;
	}

	//Challenges.isItemBlocked: the item never appears in the hero's run (level items, drops, rewards)
	public boolean itemBlocked(Hero hero, Item item){
		return false;
	}

	//PotionOfStrength and ElixirOfMight: false if their strength point is lost on the hero
	public boolean strengthPotion(Hero hero){
		return true;
	}

	//ScrollOfUpgrade.doRead: true if the class used the scroll up its own way
	public boolean readUpgrade(Hero hero, Scroll scroll){
		return false;
	}

	//Potion.drink, after the potion worked, and PotionOfDivineInspiration's choice. mustThrow: a potion meant
	//to be thrown (toxic gas, liquid flame...); wasFull: the hero's HP was full before drinking
	public void onPotionDrunk(Hero hero, Potion potion, boolean mustThrow, boolean wasFull){}

	//MeleeWeapon.damageRoll: damage from the hero's strength above the weapon's requirement (excess > 0);
	//-1 keeps the game's random 0 to excess
	public int excessStrDamage(Hero hero, int excess){
		return -1;
	}

	//Item.cast: the hero's thrown item reached cell; enemy is who stood there when it was thrown, or null
	public void onThrown(Hero hero, Item item, Char enemy, int cell){}

	//Hero.talentPointsAvailable and PotionOfDivineInspiration: false for a tier the class has no talents in
	public boolean hasTalentTier(Hero hero, int tier){
		return true;
	}

	//the hero select button's picture; null gives the class armor frame of spritesheet()
	public Image selectIcon(){
		return null;
	}

	//---------------- added for the Antiworld heretic (pack antiworld_heretic) ----------------

	//Char.resist (timed buffs: Buff.append, affect, prolong) and Poison, Corrosion, Burning: a factor on how long
	//a buff of this class lasts on target, any character; hero is the run's hero. PackClasses.buffType(buff) tells
	//a positive buff from a negative one
	public float debuffDuration(Hero hero, Char target, Class<?> buff){
		return 1f;
	}

	//Mob.lootChance: a factor on the chance of a monster to drop its loot
	public float lootFactor(Hero hero, Mob mob){
		return 1f;
	}

	//Hunger.act and Hunger.affectHunger: the hero's stomach is this many times the game's (hunger thresholds and
	//capacity); kept as the game's numbers divided by the factor, so a full stomach still reads 450
	public float stomach(Hero hero){
		return 1f;
	}

	//Hunger.affectHunger: true if nothing restores the hero's satiety (food and the like)
	public boolean noSatiety(Hero hero){
		return false;
	}

	//EquipableItem.doUnequip and Ring.soloBonus: true if the hero takes off cursed gear freely and cursed rings work
	//as if they were not cursed
	public boolean cursedGearWorks(Hero hero){
		return false;
	}

	//ScrollOfUpgrade.upgradeItem and MagicalInfusion.upgradeItem, right before and right after the item is upgraded
	public void beforeUpgrade(Hero hero, Item item){}

	public Item afterUpgrade(Hero hero, Item item){
		return item;
	}

	//---------------- added for the Antiworld Archaeologist (pack antiworld_archaeologist) ----------------

	//Hero.act, after act(): true if the hero's turn can't go on, because what the class did left the floor or
	//killed the hero
	public boolean endsAct(Hero hero){
		return false;
	}

	//Hero.damage: the hero really lost this much health or shielding (above 0)
	public void onDamaged(Hero hero, int damage, Object src){}

	//Hero.checkVisibleMobs: an enemy the hero did not see before came into sight
	public void onMobSpotted(Hero hero){}

	//---------------- added for the spell swordswoman (pack magicling_spellsword) ----------------

	//Hero.defenseSkill: evasion added on top of the hero's own
	public float evasionBonus(Hero hero){
		return 0;
	}

	//Hero.drRoll: what the worn armor blocks this time
	public int armorRoll(Hero hero, int dr){
		return dr;
	}

	//Char.hit, before anything is rolled: true if the attack on the hero comes to nothing. magic: not a plain blow
	public boolean evades(Hero hero, Char attacker, boolean magic){
		return false;
	}

	//Char.damage: a factor on damage above 0 from this hero (see Party.causer) to any character, himself too
	public float damageDealt(Hero hero, Char target, Object src){
		return 1f;
	}

	//Regeneration.act: a factor on the speed of the hero's natural healing
	public float regeneration(Hero hero){
		return 1f;
	}

	//Level.updateFieldOfView: true if walls don't block the hero's sight
	public boolean seesThroughWalls(Hero hero){
		return false;
	}

	//Talent.itemIDSpeedFactor: a factor on how fast the hero identifies the item by using it
	public float identifySpeed(Hero hero, Item item){
		return 1f;
	}

	//EquipableItem.execute: true if the hero doesn't put the item on after all
	public boolean refusesEquip(Hero hero, Item item){
		return false;
	}
}

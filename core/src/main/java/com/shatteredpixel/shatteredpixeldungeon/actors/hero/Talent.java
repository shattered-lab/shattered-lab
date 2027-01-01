/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.ui.TalentsPane;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EnhancedRings;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PhysicalEmpower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RevealedArea;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ScrollEmpower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TargetActTriggerBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WandEmpower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.DivineSense;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.RecallInscription;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;

public enum Talent {

	/***********************
	 * (we re-use the variable for this declared in Badges.java)
	 * Talents added with icon IDs beyond CUSTOM_THRESHOLD use Assets.Custom.TALENT_ICONS_CUSTOM,
	 * instead of Assets.Interface.TALENT_ICONS. This makes it easier for other devs to add new talents
	 * to Shattered without having to mess with the base talent icons file, and manage upstream changes
	 *
	 * Note that the order of talents in the enum below doesn't need to relate to their sprite ID
	 ***********************/

	//Warrior T1
	HEARTY_MEAL(0), VETERANS_INTUITION(1), PROVOKED_ANGER(2), IRON_WILL(3),
	//Warrior T2
	IRON_STOMACH(4), LIQUID_WILLPOWER(5), RUNIC_TRANSFERENCE(6), LETHAL_MOMENTUM(7), IMPROVISED_PROJECTILES(8),
	//Warrior T3
	HOLD_FAST(9, 3), STRONGMAN(10, 3),
	//Berserker T3
	ENDLESS_RAGE(11, 3), DEATHLESS_FURY(12, 3), ENRAGED_CATALYST(13, 3),
	//Gladiator T3
	CLEAVE(14, 3), LETHAL_DEFENSE(15, 3), ENHANCED_COMBO(16, 3),
	//Heroic Leap T4
	BODY_SLAM(17, 4), IMPACT_WAVE(18, 4), DOUBLE_JUMP(19, 4),
	//Shockwave T4
	EXPANDING_WAVE(20, 4), STRIKING_WAVE(21, 4), SHOCK_FORCE(22, 4),
	//Endure T4
	SUSTAINED_RETRIBUTION(23, 4), SHRUG_IT_OFF(24, 4), EVEN_THE_ODDS(25, 4),

	//Mage T1
	EMPOWERING_MEAL(32), SCHOLARS_INTUITION(33), LINGERING_MAGIC(34), BACKUP_BARRIER(35),
	//Mage T2
	ENERGIZING_MEAL(36), INSCRIBED_POWER(37), WAND_PRESERVATION(38), ARCANE_VISION(39), SHIELD_BATTERY(40),
	//Mage T3
	DESPERATE_POWER(41, 3), ALLY_WARP(42, 3),
	//Battlemage T3
	EMPOWERED_STRIKE(43, 3), MYSTICAL_CHARGE(44, 3), EXCESS_CHARGE(45, 3),
	//Warlock T3
	SOUL_EATER(46, 3), SOUL_SIPHON(47, 3), NECROMANCERS_MINIONS(48, 3),
	//Elemental Blast T4
	BLAST_RADIUS(49, 4), ELEMENTAL_POWER(50, 4), REACTIVE_BARRIER(51, 4),
	//Wild Magic T4
	WILD_POWER(52, 4), FIRE_EVERYTHING(53, 4), CONSERVED_MAGIC(54, 4),
	//Warp Beacon T4
	TELEFRAG(55, 4), REMOTE_BEACON(56, 4), LONGRANGE_WARP(57, 4),

	//Rogue T1
	CACHED_RATIONS(64), THIEFS_INTUITION(65), SUCKER_PUNCH(66), PROTECTIVE_SHADOWS(67),
	//Rogue T2
	MYSTICAL_MEAL(68), INSCRIBED_STEALTH(69), WIDE_SEARCH(70), SILENT_STEPS(71), ROGUES_FORESIGHT(72),
	//Rogue T3
	ENHANCED_RINGS(73, 3), LIGHT_CLOAK(74, 3),
	//Assassin T3
	ENHANCED_LETHALITY(75, 3), ASSASSINS_REACH(76, 3), BOUNTY_HUNTER(77, 3),
	//Freerunner T3
	EVASIVE_ARMOR(78, 3), PROJECTILE_MOMENTUM(79, 3), SPEEDY_STEALTH(80, 3),
	//Smoke Bomb T4
	HASTY_RETREAT(81, 4), BODY_REPLACEMENT(82, 4), SHADOW_STEP(83, 4),
	//Death Mark T4
	FEAR_THE_REAPER(84, 4), DEATHLY_DURABILITY(85, 4), DOUBLE_MARK(86, 4),
	//Shadow Clone T4
	SHADOW_BLADE(87, 4), CLONED_ARMOR(88, 4), PERFECT_COPY(89, 4),

	//Huntress T1
	NATURES_BOUNTY(96), SURVIVALISTS_INTUITION(97), FOLLOWUP_STRIKE(98), NATURES_AID(99),
	//Huntress T2
	INVIGORATING_MEAL(100), LIQUID_NATURE(101), REJUVENATING_STEPS(102), HEIGHTENED_SENSES(103), DURABLE_PROJECTILES(104),
	//Huntress T3
	POINT_BLANK(105, 3), SEER_SHOT(106, 3),
	//Sniper T3
	FARSIGHT(107, 3), SHARED_ENCHANTMENT(108, 3), SHARED_UPGRADES(109, 3),
	//Warden T3
	DURABLE_TIPS(110, 3), BARKSKIN(111, 3), SHIELDING_DEW(112, 3),
	//Spectral Blades T4
	FAN_OF_BLADES(113, 4), PROJECTING_BLADES(114, 4), SPIRIT_BLADES(115, 4),
	//Natures Power T4
	GROWING_POWER(116, 4), NATURES_WRATH(117, 4), WILD_MOMENTUM(118, 4),
	//Spirit Hawk T4
	EAGLE_EYE(119, 4), GO_FOR_THE_EYES(120, 4), SWIFT_SPIRIT(121, 4),

	//Duelist T1
	STRENGTHENING_MEAL(128), ADVENTURERS_INTUITION(129), PATIENT_STRIKE(130), AGGRESSIVE_BARRIER(131),
	//Duelist T2
	FOCUSED_MEAL(132), LIQUID_AGILITY(133), WEAPON_RECHARGING(134), LETHAL_HASTE(135), SWIFT_EQUIP(136),
	//Duelist T3
	PRECISE_ASSAULT(137, 3), DEADLY_FOLLOWUP(138, 3),
	//Champion T3
	VARIED_CHARGE(139, 3), TWIN_UPGRADES(140, 3), COMBINED_LETHALITY(141, 3),
	//Monk T3
	UNENCUMBERED_SPIRIT(142, 3), MONASTIC_VIGOR(143, 3), COMBINED_ENERGY(144, 3),
	//Challenge T4
	CLOSE_THE_GAP(145, 4), INVIGORATING_VICTORY(146, 4), ELIMINATION_MATCH(147, 4),
	//Elemental Strike T4
	ELEMENTAL_REACH(148, 4), STRIKING_FORCE(149, 4), DIRECTED_POWER(150, 4),
	//Feint T4
	FEIGNED_RETREAT(151, 4), EXPOSE_WEAKNESS(152, 4), COUNTER_ABILITY(153, 4),

	//Cleric T1
	SATIATED_SPELLS(160), HOLY_INTUITION(161), SEARING_LIGHT(162), SHIELD_OF_LIGHT(163),
	//Cleric T2
	ENLIGHTENING_MEAL(164), RECALL_INSCRIPTION(165), SUNRAY(166), DIVINE_SENSE(167), BLESS(168),
	//Cleric T3
	CLEANSE(169, 3), LIGHT_READING(170, 3),
	//Priest T3
	HOLY_LANCE(171, 3), HALLOWED_GROUND(172, 3), MNEMONIC_PRAYER(173, 3),
	//Paladin T3
	LAY_ON_HANDS(174, 3), AURA_OF_PROTECTION(175, 3), WALL_OF_LIGHT(176, 3),
	//Ascended Form T4
	DIVINE_INTERVENTION(177, 4), JUDGEMENT(178, 4), FLASH(179, 4),
	//Trinity T4
	BODY_FORM(180, 4), MIND_FORM(181, 4), SPIRIT_FORM(182, 4),
	//Power of Many T4
	BEAMING_RAY(183, 4), LIFE_LINK(184, 4), STASIS(185, 4),

	//universal T4
	HEROIC_ENERGY(26, 4), //See icon() and title() for special logic for this one
	//Ratmogrify T4
	RATSISTANCE(215, 4), RATLOMACY(216, 4), RATFORCEMENTS(217, 4),

	//SHD: talents of pack classes (hacks/packs/classes), appended only and never renamed: saves store the name.
	//Icons from 1000 are on the class's own sheet.
	//Samurai (pack rearranged_samurai) T1
	BASIC_PRACTICE(1000), MASTERS_INTUITION(1001), DRAWING_ENHANCE(1002), PARRING(1003), ADRENALINE_SURGE(1004),
	//Samurai T2
	CRITICAL_MEAL(1005), INSCRIBED_LETHALITY(1006), UNEXPECTED_SLASH(1007), DRAGONS_EYE(1008), WEAPON_MASTERY(1009), CRITICAL_THROW(1010),
	//Samurai T3
	QUICK_SHEATHING(1011, 3), LETHAL_POWER(1012, 3),
	//Slasher T3
	MIND_FOCUSING(1013, 3), STORED_POWER(1014, 3), ARCANE_POWER(1015, 3), ENERGY_COLLECT(1016, 3), ENERGY_SAVING(1017, 3), WIND_BLAST(1018, 3),
	//Master T3
	ENHANCED_CRIT(1019, 3), POWERFUL_SLASH(1020, 3), STATIC_PREPARATION(1021, 3), ACCELERATION(1022, 3), INNER_EYE(1023, 3), DYNAMIC_PREPARATION(1024, 3),
	//Slayer T3
	FASTER_THAN_LIGHT(1025, 3), AFTERIMAGE(1026, 3), QUICK_RECOVER(1027, 3), HASTE_EVASION(1028, 3), ACCELERATED_LETHALITY(1029, 3), STABLE_BARRIER(1030, 3),
	//Awake T4
	AWAKE_LIMIT(1031, 4), AWAKE_DURATION(1032, 4), INSURANCE(1033, 4),
	//Shadow Blade T4
	DOUBLE_BLADE_PRACTICE(1034, 4), CRITICAL_SHADOW(1035, 4), HERBAL_SHADOW(1036, 4),
	//Kunai T4
	KUNAI_OF_DOOM(1037, 4), MYSTICAL_KUNAI(1038, 4), CORROSIVE_KUNAI(1039, 4),
	//Rat King (pack rkpd2_rat_king) T1, each standing for talents of the first four classes
	ROYAL_PRIVILEGE(2000), ROYAL_INTUITION(2001), KINGS_WISDOM(2002), NOBLE_CAUSE(2003),
	//Rat King T2
	ROYAL_MEAL(2004), RESTORATION(2005), POWER_WITHIN(2006), KINGS_VISION(2007), PURSUIT(2008),
	//King T3, one per subclass of the first four classes
	RK_BERSERKER(2009, 3), RK_GLADIATOR(2010, 3), RK_BATTLEMAGE(2011, 3), RK_WARLOCK(2012, 3),
	RK_ASSASSIN(2013, 3), RK_FREERUNNER(2014, 3), RK_SNIPER(2015, 3), RK_WARDEN(2016, 3),
	//Wrath T4 (pack rkpd2_rat_king)
	AFTERSHOCK(2018, 4), RAT_BLAST(2019, 4), SMOKE_AND_MIRRORS(2020, 4),
	SEA_OF_BLADES(2021, 4),
	//Archer (pack rearranged_archer) T1, icons from 5000 (the fork's row 11 of its talent sheet)
	FORCE_SAVING(5000), ARCHERS_INTUITION(5001), LEG_SWEEP(5002), SURVIVAL_TECHNIQUE(5003), DEXTERITY(5004),
	//Archer T2
	FIGHTING_MEAL(5005), FULLY_POTION(5006), NATURE_FRIENDLY(5007), PUSHBACK(5008), ARCHERS_FORESIGHT(5009), POWERFUL_CRIT(5010),
	//Archer T3
	MAKESHIFT_BOW(5011, 3), FOLLOWUP_SHOOT(5012, 3),
	//Bowmaster T3
	FASTSHOT(5013, 3), EXPANDED_POWER(5014, 3), MOVING_FOCUS(5015, 3), BOTTLE_EXPANSION(5016, 3), SPECTRE_ARROW(5017, 3), UNENCUMBERED_STEP(5018, 3),
	//Juggler T3
	HABITUAL_HAND(5019, 3), SWIFT_JUGGLING(5020, 3), SKILLFUL_JUGGLING(5021, 3), FOCUS_MAINTAIN(5022, 3), FANCY_PERFORMANCE(5023, 3), TOUR_PERFORMANCE(5024, 3),
	//Sharpshooter T3
	HURRICANE(5025, 3), PERFECT_SHOT(5026, 3), FOCUS_SHOT(5027, 3), BULLSEYE(5028, 3), RANGED_LETHALITY(5029, 3), CHANNELING(5030, 3),
	//Dash T4
	LONGRANGE_DASH(5031, 4), DUST_SPREAD(5032, 4), KINETIC_DASH(5033, 4),
	//Hunt T4
	CHASE(5034, 4), CHILL_BACK(5035, 4), CANNOT_ESCAPE(5036, 4),
	//Snipe T4
	ENHANCED_ARROW(5037, 4), ACCURATE_SNIPE(5038, 4), KNOCKING_ARROW(5039, 4),
	//Knight (pack rearranged_knight) T1
	TOUGH_MEAL(3000), KNIGHTS_INTUITION(3001), KINETIC_BATTLE(3002), HARD_SHIELD(3003), WAR_CRY(3004),
	//Knight T2
	IMPREGNABLE_MEAL(3005), SMITHING_SPELL(3006), ARMOR_ADAPTION(3007), CHIVALRY(3008), PROTECTION(3009), FLAG_OF_CONQUEST(3010),
	//Knight T3
	CRAFTMANS_SKILLS(3011, 3), TACKLE(3012, 3),
	//Death Knight T3
	ARMY_OF_DEATH(3013, 3), DEATHS_CHILL(3014, 3), OVERCOME(3015, 3), RESENTMENT(3016, 3), UNDEAD(3017, 3), DEATHS_FEAR(3018, 3),
	//Horseman T3
	SHOCKWAVE(3019, 3), ARMORED_HORSE(3020, 3), DASH_ENHANCE(3021, 3), BUFFER(3022, 3), PARKOUR(3023, 3), PILOTING(3024, 3),
	//Crusader T3
	HOLY_SHIELD(3025, 3), PRAY_FOR_DEAD(3026, 3), GODS_JUDGEMENT(3027, 3), CLEANSING_PRAY(3028, 3), PUNISHMENT(3029, 3), ANTI_DEMON(3030, 3),
	//Holy Barrier T4
	BUFFER_BARRIER(3031, 4), HOLY_LIGHT(3032, 4), BLESSING(3033, 4),
	//Combat Stimulant T4
	BURDEN_RELIEF(3034, 4), LASTING_PACK(3035, 4), TIME_STOP(3036, 4),
	//Unstable Ankh T4
	BLESSED_ANKH(3037, 4), ANKH_ENHANCE(3038, 4), COMPLETE_ANKH(3039, 4),
	//Gunner (pack rearranged_gunner) T1
	RELOADING_MEAL(4000), GUNNERS_INTUITION(4001), SPEEDY_MOVE(4002), SAFE_RELOAD(4003), CLOSE_COMBAT(4004),
	//Gunner T2
	INFINITE_BULLET_MEAL(4005), INSCRIBED_BULLET(4006), MIND_VISION(4007), CAMOUFLAGE(4008), LARGER_MAGAZINE(4009), BULLET_COLLECT(4010),
	//Gunner T3
	STREET_BATTLE(4011, 3), FAST_RELOAD(4012, 3),
	//Outlaw T3
	ROLLING(4013, 3), PERFECT_FOCUSING(4014, 3), HONORABLE_SHOT(4015, 3), BULLET_TIME(4016, 3), INEVITABLE_DEATH(4017, 3), HEADSHOT(4018, 3),
	//Gunslinger T3
	QUICK_RELOAD(4019, 3), MOVING_SHOT(4020, 3), ELEMENTAL_BULLET(4021, 3), IMPROVISATION(4022, 3), SOUL_BULLET(4023, 3), LIGHT_MOVEMENT(4024, 3),
	//Specialist T3
	STEALTH_MASTER(4025, 3), SKILLFUL_RUNNER(4026, 3), STEALTH(4027, 3), INTO_THE_SHADOW(4028, 3), RANGED_SNIPING(4029, 3), TELESCOPE(4030, 3),
	//Riot T4
	HASTE_MOVE(4031, 4), SHOT_CONCENTRATION(4032, 4), ROUND_PRESERVE(4033, 4),
	//Reinforced Armor T4
	BAYONET(4034, 4), TACTICAL_SIGHT(4035, 4), PLATE_ADD(4036, 4),
	//First Aid Kit T4
	ADDITIONAL_MEDS(4037, 4), THERAPEUTIC_BANDAGE(4038, 4), FASTER_HEALING(4039, 4),
	//Medic (pack rearranged_medic) T1
	SCAR_ATTACK(7000), DOCTORS_INTUITION(7001), FINISH_ATTACK(7002), FIRST_AID_TREAT(7003), BREAKTHROUGH(7004),
	//Medic T2
	HEALING_MEAL(7005), RECYCLING(7006), HIGH_POWER(7007), RADIATION(7008), STRONG_HEALPOWER(7009), DIET(7010),
	//Medic T3
	STRONG_NEXUS(7011, 3), TARGET_SET(7012, 3),
	//Savior T3
	RECRUIT(7013, 3), DELAYED_HEALING(7014, 3), APPEASE(7015, 3), ADRENALINE(7016, 3), STIMPACK(7017, 3), MEDICAL_RAY(7018, 3),
	//Therapist T3
	OINTMENT(7019, 3), COMPRESS_BANDAGE(7020, 3), ANTIBIOTICS(7021, 3), QUICK_PREPARE(7022, 3), SPLINT(7023, 3), DEFIBRILLATOR(7024, 3),
	//Medical Officer T3
	MOVE_CMD(7025, 3), STIMPACK_CMD(7026, 3), ENGINEER_CMD(7027, 3), PROMOTE_CMD(7028, 3), EXPLOSION_CMD(7029, 3), CAS_CMD(7030, 3),
	//Regenerator T4
	HEALING_AMP(7031, 4), SHIELD_GEN(7032, 4), DURABLE_GEN(7033, 4),
	//Angel Wing T4
	LIGHT_LIKE_FEATHER(7034, 4), ANGELS_BLESS(7035, 4), HEALING_WING(7036, 4),
	//Gamma Ray Emission T4
	TRANSMOG_BIAS(7037, 4), IMPRINTING_EFFECT(7038, 4), SHEEP_TRANSMOG(7039, 4),
	//SHD: Adventurer (pack rearranged_adventurer) T1
	HARVEST_BERRY(6000), SAFE_POTION(6001), ROOT(6002), PROTECTIVE_SLASH(6003), KINETIC_ATTACK(6004),
	//Adventurer T2
	NATURES_MEAL(6005), PHARMACEUTICS(6006), HERB_EXTRACTION(6007), FIREWATCH(6008), ROPE_REBOUND(6009), WEAKENING_POISON(6010),
	//Adventurer T3
	LONG_MACHETE(6011, 3), BLOOMING_WEAPON(6012, 3),
	//Engineer T3
	BARRICADE(6013, 3), WIRE(6014, 3), WATCHTOWER(6015, 3), CANNON(6016, 3), MACHINEGUN(6017, 3), MORTAR(6018, 3),
	//Explorer T3
	JUNGLE_EXPLORE(6019, 3), DURABLE_ROPE(6020, 3), LASSO(6021, 3), ROPE_COLLECTOR(6022, 3), ROPE_MASTER(6023, 3), VINE_BIND(6024, 3),
	//Researcher T3
	BIOLOGY_PROJECT(6025, 3), RAPID_GROWTH(6026, 3), BIO_ENERGY(6027, 3), WATER_ABSORB(6028, 3), POWERFUL_ACID(6029, 3), STICKY_OOZE(6030, 3),
	//Sprout T4
	JUNGLE(6031, 4), FOREST(6032, 4), REGROWTH(6033, 4),
	//Treasure Map T4
	LONG_LUCK(6034, 4), FORESIGHT(6035, 4), GOLD_HUNTER(6036, 4),
	//Root T4
	POISONOUS_ROOT(6037, 4), ROOT_SPREAD(6038, 4), ROOT_ARMOR(6039, 4),
	//SHD: Tainted Warrior (pack antiworld_tainted_warrior) T1
	HEAL_MEAL(8000), COOL_HEALTH(8001), WARRIOR_INTUITION(8002),
	//Tainted Warrior T2
	TAINTED_IRON_STOMACH(8003), HEAVY_CRUSH(8004), POWER_THROW(8005), LIQUID_ARMOR(8006),
	//Weightlifter T3
	REAL_WEIGHT(8007, 3), COOL_WEIGHTS(8008, 3), ETERNAL_STRENGTH(8009, 3),
	//Sumo T3
	MASS(8010, 3), OVERWHELMING_FORCE(8011, 3), STEEL_VEINS(8012, 3),
	//SHD: Heretic (pack antiworld_heretic) T1
	CURSED_CHARMS(13000, 3), BLIGHT(13001, 3), BLOOD_FOR_BLOOD(13002, 3),
	//Heretic T2
	BLOODY_LIGHT(13003, 1), CURSED_PAIN(13004, 1), EXSANGUINATION(13005, 1),
	//Doomed T3
	LIBERATION(13006, 1), PERMANENT_CHARMS(13007, 4), ENCHANTED(13008, 3),
	//Beggar T3
	FOREVER_BIG(13009, 3), BEGGAR_DEVOUR(13010, 3), MEAT_PAIN(13011, 3), //SHD
	CURSED_DAGGER(10000, 2), THIEF_KNOWLEDGE(10001, 2), HIDING_SHADOWS(10002, 2), FRIGHTENING_CLOAK(10003, 2), SURPRISE_EFFECT(10004, 2), DIVE_SHADOWS(10005, 2), AEROSOLS(10006, 2), LORD_RINGS(10007, 2), QUIET_STEPS(10008, 2), BLOOD_MAGIC(10009, 3), DEMONIC_ENTITY(10010, 3), SELF_DESTRUCTION(10011, 3), DEVOURER(10012, 4), MEAT_LOVER(10013, 3), GHOST_RIDER(10014, 1), //SHD
	MUSHROOM_STRENGTH(11000, 3), SPORE_POP(11001, 2), SPORE_SHIELD(11002, 1), DESTROY_MUSHROOMS(11003, 1), HIVE_POWER(11004, 3), SWARM_BOOST(11005, 2), BAG_BOMB(11006, 3), MUSHROOM_BOOST(11007, 1), RAKING(11008, 1), THEY_GROW(11009, 3), THEY_GROW_INSIDE(11010, 1), THEY_SPRAY(11011, 1), //SHD
	MAGIC_BLOOD(9000,1), MAGIC_LUNCH(9001,1), CONSTANT_SUPPLY(9002,2), IMPROVED_SNACK(9003,2), MIRACLE_SPELLS(9004,1), MAGIC_SMOLDER(9005,2), RESIN_BREWING(9006,1), LIQUID_CHARGES(9007,1), MANA_FROM_ARTIFACTS(9008,3), ARTIFACT_POWER(9009,3), POWER_FROM_ARTIFACT(9010,3), ALCHEMICAL_TRIAD(9011,3), DEADLY_POTIONS(9012,3), GAS_WORKER(9013,3), //SHD
	//SHD: Mechanical Hunter
	ROBOTO_JUMP(12000), STEEL_HOOVES(12001), COMBAT_CLEAVER(12002), CHOP_CABBAGE(12003), BURN(12004), BYTECODE(12005), //SHD
	AMMUNITION(12006,3), DESTRUCTION(12007,2), SLOW_TICKING(12008,1), BLACK_PANTHER(12009,2), POGO(12010,1), SELF_HEALING(12011,2), //SHD
	//SHD: Cram Dungeon (pack cram_yokai): Oni from 14000, Kitsune from 15027 (one icon sheet)
	COMFORT_FOOD(14000), TAKES_ONE_TO_KNOW_ONE(14001), KICK_THEM(14002), CATCH(14003), //SHD
	QUICK_BITE(14004), CLINGY(14005), MISREAD(14006), WANNA_PLAY(14007), WATCH_YOUR_STEP(14008), //SHD
	HIDE_AND_SEEK(14009, 3), GRUDGE(14010, 3), //SHD
	MINE(14011, 3), SHARE_THE_MISERY(14012, 3), SMUG(14013, 3), //SHD
	HOT_POTATO(14014, 3), BUTTERFINGERS(14015, 3), PILE_UP(14016, 3), //SHD
	ONE_MORE(14017, 4), HARDER(14018, 4), YOURE_OUT(14019, 4), //SHD
	LONGER_SONG(14020, 4), DIZZY(14021, 4), CLUMSY(14022, 4), //SHD
	MORE_STRAW(14023, 4), NAILS(14024, 4), YOURE_NEXT(14025, 4), //SHD
	OFFERING(15027), FOX_NOSE(15028), SURPRISE(15029), FLUFFY(15030), //SHD
	SNACK(15031), SHED_SKIN(15032), NEW_LOOK(15033), FAMILIAR_SMELL(15034), OLD_PRAYERS(15035), //SHD
	LONG_TAIL(15036, 3), TAIL_SLAP(15037, 3), //SHD
	EWW(15038, 3), NOTHING_TO_WASTE(15039, 3), EXTRA_PADDING(15040, 3), //SHD
	SHOWING_OFF(15041, 3), DONT_TOUCH(15042, 3), MISSED_ME(15043, 3), //SHD
	ENCORE(15044, 4), METHOD_ACTING(15045, 4), STAGE_FRIGHT(15046, 4), //SHD
	GOOD_COSTUME(15047, 4), EVERYONES_FAVORITE(15048, 4), HAND_ME_DOWN(15049, 4), //SHD
	STILL_A_GODDESS(15050, 4), FOX_BLESSING(15051, 4), FOXFIRE(15052, 4), //SHD
	//SHD: Archaeologist (pack antiworld_archaeologist)
	SEALED_MAGIC(16000), BEWITCHMENT(16001, 4), DEMONISM(16002), //SHD
	PUSH_MY_SCROLL(16003), INFERNAL_K(16004, 1), ARCHAEOLOGY_CURSE(16005), MAGIC_POOL(16006), //SHD
	ROCK_STABILITY(16007, 3), LAZY_COMPUTATION(16008, 3), INFERNAL_SLEEP(16009, 3), //SHD
	ART_OF_MAGIC(16010, 3), AUTOLAMP(16011, 3), CHIAROSCURO(16012, 3), //SHD
	//SHD: Magic Ling, the spell swordswoman (pack magicling_spellsword)
	MAGIC_COMPRESSION(17000), MAGICDAMAGE_MELEE(17001), ICE_LIBERATION(17002), COLD_HARDY_CONSTITUTION(17003), MALICIOUS_SPECULATION(17004), //SHD
	MAGICPOWER_FOOD(17005), BONELESS_BARB(17006), HIGHMAGIC_ANKH(17007), BLOOD_RIVER(17008), SHIELD_POWER(17009), //SHD
	MANA_NUTRITION(17010, 3), MANA_RECYCLE(17011, 3), //SHD
	SWORD_MOMENTUM(17012, 3), SWORD_MIND(17013, 3), SWORD_WILL_ASCENSION(17014, 3), //SHD
	ENCHANTED_BODY(17015, 3), MAGIC_POWER_BURST(17016, 3), SPIRIT_TOUCH(17017, 3), //SHD
	WIDE_STORM(17018, 4), BONE_CHILL(17019, 4), MILLENNIUM_FROST(17020, 4), //SHD
	SWIFT_RIFT(17021, 4), CURVED_RIFT(17022, 4), KINETIC_CHARGE(17023, 4), //SHD
	DEMONIC_ENDLESS(17024, 4), DEMONIC_VITALITY(17025, 4), DEMONIC_WRATH(17026, 4); //SHD


	public static class ImprovisedProjectileCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.15f, 0.2f, 0.5f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 50); }
	};
	public static class LethalMomentumTracker extends FlavourBuff{};
	public static class StrikingWaveTracker extends FlavourBuff{};
	public static class WandPreservationCounter extends CounterBuff{{revivePersists = true;}};
	public static class EmpoweredStrikeTracker extends FlavourBuff{
		//blast wave on-hit doesn't resolve instantly, so we delay detaching for it
		public boolean delayedDetach = false;
	};
	public static class ProtectiveShadowsTracker extends Buff {
		float barrierInc = 0.5f;

		@Override
		public boolean act() {
			//barrier every 2/1 turns, to a max of 3/5
			if (((Hero)target).hasTalent(Talent.PROTECTIVE_SHADOWS) && target.invisible > 0){
				Barrier barrier = Buff.affect(target, Barrier.class);
				if (barrier.shielding() < 1 + 2*((Hero)target).pointsInTalent(Talent.PROTECTIVE_SHADOWS)) {
					barrierInc += 0.5f * ((Hero) target).pointsInTalent(Talent.PROTECTIVE_SHADOWS);
				}
				if (barrierInc >= 1){
					barrierInc = 0;
					barrier.incShield(1);
				} else {
					barrier.incShield(0); //resets barrier decay
				}
			} else {
				detach();
			}
			spend( TICK );
			return true;
		}

		private static final String BARRIER_INC = "barrier_inc";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( BARRIER_INC, barrierInc);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			barrierInc = bundle.getFloat( BARRIER_INC );
		}
	}
	public static class BountyHunterTracker extends FlavourBuff{};
	public static class RejuvenatingStepsCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0f, 0.35f, 0.15f); }
		public float iconFadePercent() { return GameMath.gate(0, visualcooldown() / (15 - 5*((Hero)target).pointsInTalent(REJUVENATING_STEPS)), 1); }
	};
	public static class RejuvenatingStepsFurrow extends CounterBuff{{revivePersists = true;}};
	public static class SeerShotCooldown extends FlavourBuff{
		public int icon() { return target.buff(RevealedArea.class) != null ? BuffIndicator.NONE : BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.7f, 0.4f, 0.7f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 20); }
	};
	public static class SpiritBladesTracker extends FlavourBuff{};
	public static class PatientStrikeTracker extends Buff {
		public int pos;
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		@Override
		public boolean act() {
			if (pos != target.pos) {
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}
		private static final String POS = "pos";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(POS, pos);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			pos = bundle.getInt(POS);
		}
	};
	public static class AggressiveBarrierCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.35f, 0f, 0.7f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 50); }
	};
	public static class LiquidAgilEVATracker extends TargetActTriggerBuff {}
	public static class LiquidAgilACCTracker extends FlavourBuff{
		public int uses;

		{ type = buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }

		private static final String USES = "uses";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(USES, uses);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			uses = bundle.getInt(USES);
		}
	};
	public static class LethalHasteCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.35f, 0f, 0.7f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 100); }
	};
	public static class SwiftEquipCooldown extends FlavourBuff{
		public boolean secondUse;
		public boolean hasSecondUse(){
			return secondUse;
		}

		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) {
			if (hasSecondUse()) icon.hardlight(0.85f, 0f, 1.0f);
			else                icon.hardlight(0.35f, 0f, 0.7f);
		}
		public float iconFadePercent() { return GameMath.gate(0, visualcooldown() / 20f, 1); }

		private static final String SECOND_USE = "second_use";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(SECOND_USE, secondUse);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			secondUse = bundle.getBoolean(SECOND_USE);
		}
	};
	public static class DeadlyFollowupTracker extends FlavourBuff{
		public int object;
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
		private static final String OBJECT    = "object";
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
	public static class PreciseAssaultTracker extends FlavourBuff{
		{ type = buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(1f, 1f, 0.0f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
	};
	public static class VariedChargeTracker extends Buff{
		public Class weapon;

		private static final String WEAPON    = "weapon";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(WEAPON, weapon);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			weapon = bundle.getClass(WEAPON);
		}
	}
	public static class CombinedLethalityAbilityTracker extends FlavourBuff{
		public MeleeWeapon weapon;
	};
	public static class CombinedEnergyAbilityTracker extends FlavourBuff{
		public boolean monkAbilused = false;
		public boolean wepAbilUsed = false;

		private static final String MONK_ABIL_USED  = "monk_abil_used";
		private static final String WEP_ABIL_USED   = "wep_abil_used";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(MONK_ABIL_USED, monkAbilused);
			bundle.put(WEP_ABIL_USED, wepAbilUsed);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			monkAbilused = bundle.getBoolean(MONK_ABIL_USED);
			wepAbilUsed = bundle.getBoolean(WEP_ABIL_USED);
		}
	}
	public static class CounterAbilityTacker extends FlavourBuff{}
	public static class SatiatedSpellsTracker extends Buff{
		@Override
		public int icon() {
			return BuffIndicator.SPELL_FOOD;
		}
	}
	//used for metamorphed searing light
	public static class SearingLightCooldown extends FlavourBuff{
		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}
		public void tintIcon(Image icon) { icon.hardlight(0f, 0f, 1f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 20); }
	}

	int icon;
	int maxPoints;

	// tiers 1/2/3/4 start at levels 2/7/13/21
	public static int[] tierLevelThresholds = new int[]{0, 2, 7, 13, 21, 31};

	Talent( int icon ){
		this(icon, 2);
	}

	Talent( int icon, int maxPoints ){
		this.icon = icon;
		this.maxPoints = maxPoints;
	}

	public int icon(){
		if (this == HEROIC_ENERGY){
			if (Ratmogrify.useRatroicEnergy){
				return 218;
			}
			HeroClass cls = TalentsPane.viewedHero != null ? TalentsPane.viewedHero.heroClass : Party.inRun() ? Party.local().heroClass : GamesInProgress.selectedClass;
			if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.of(cls) != null) return com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.heroicEnergyIcon(cls); //SHD: pack classes
			switch (cls){
				case WARRIOR: default:
					return 26;
				case MAGE:
					return 58;
				case ROGUE:
					return 90;
				case HUNTRESS:
					return 122;
				case DUELIST:
					return 154;
				case CLERIC:
					return 186;
			}
		} else {
			return icon;
		}
	}

	public int maxPoints(){
		return maxPoints;
	}

	public String title(){
		if (this == HEROIC_ENERGY && Ratmogrify.useRatroicEnergy){
			return Messages.get(this, name() + ".rat_title");
		}
		return Messages.get(this, name() + ".title");
	}

	public final String desc(){
		return desc(false);
	}

	public String desc(boolean metamorphed){
		if (metamorphed){
			String metaDesc = Messages.get(this, name() + ".meta_desc");
			if (!metaDesc.equals(Messages.NO_TEXT_FOUND)){
				return Messages.get(this, name() + ".desc") + "\n\n" + metaDesc;
			}
		}
		return Messages.get(this, name() + ".desc");
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.onTalentUpgraded(hero, talent); //SHD: pack class talents
		//for metamorphosis
		if (talent == IRON_WILL && !com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking.RatKing.isClass(hero.heroClass, HeroClass.WARRIOR)){ //SHD: the Rat King counts as all four first classes
			Buff.affect(hero, BrokenSeal.WarriorShield.class);
		}

		if (talent == VETERANS_INTUITION && hero.pointsInTalent(VETERANS_INTUITION) == 2){
			if (hero.belongings.armor() != null && !ShardOfOblivion.passiveIDDisabled())  {
				hero.belongings.armor.identify();
			}
		}
		if (talent == THIEFS_INTUITION && hero.pointsInTalent(THIEFS_INTUITION) == 2){
			if (hero.belongings.ring instanceof Ring && !ShardOfOblivion.passiveIDDisabled()) {
				hero.belongings.ring.identify();
			}
			if (hero.belongings.misc instanceof Ring && !ShardOfOblivion.passiveIDDisabled()) {
				hero.belongings.misc.identify();
			}
			for (Item item : hero.belongings){
				if (item instanceof Ring){
					((Ring) item).setKnown();
				}
			}
		}
		if (talent == THIEFS_INTUITION && hero.pointsInTalent(THIEFS_INTUITION) == 1){
			if (hero.belongings.ring instanceof Ring) hero.belongings.ring.setKnown();
			if (hero.belongings.misc instanceof Ring) ((Ring) hero.belongings.misc).setKnown();
		}
		if (talent == ADVENTURERS_INTUITION && hero.pointsInTalent(ADVENTURERS_INTUITION) == 2){
			if (hero.belongings.weapon() != null && !ShardOfOblivion.passiveIDDisabled()){
				hero.belongings.weapon().identify();
			}
			if (hero.belongings.secondWep() != null && !ShardOfOblivion.passiveIDDisabled()){
				hero.belongings.secondWep().identify();
			}
		}

		if (talent == PROTECTIVE_SHADOWS && hero.invisible > 0){
			Buff.affect(hero, Talent.ProtectiveShadowsTracker.class);
		}

		if (talent == LIGHT_CLOAK && com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking.RatKing.isClass(hero.heroClass, HeroClass.ROGUE)){ //SHD: the Rat King counts as all four first classes
			for (Item item : hero.belongings.backpack){
				if (item instanceof CloakOfShadows){
					if (!hero.belongings.lostInventory() || item.keptThroughLostInventory()) {
						((CloakOfShadows) item).activate(hero);
					}
				}
			}
		}

		if (talent == HEIGHTENED_SENSES || talent == FARSIGHT || talent == DIVINE_SENSE){
			Dungeon.observe();
			hero.checkVisibleMobs();
		}

		if (talent == TWIN_UPGRADES || talent == DESPERATE_POWER
				|| talent == STRONGMAN || talent == DURABLE_PROJECTILES){
			Item.updateQuickslot();
		}

		if (talent == UNENCUMBERED_SPIRIT && hero.pointsInTalent(talent) == 3){
			Item toGive = new ClothArmor().identify();
			if (!toGive.collect()){
				Dungeon.level.drop(toGive, hero.pos).sprite.drop();
			}
			toGive = new Gloves().identify();
			if (!toGive.collect()){
				Dungeon.level.drop(toGive, hero.pos).sprite.drop();
			}
		}

		if (talent == LIGHT_READING && hero.heroClass == HeroClass.CLERIC){
			for (Item item : hero.belongings.backpack){
				if (item instanceof HolyTome){
					if (!hero.belongings.lostInventory() || item.keptThroughLostInventory()) {
						((HolyTome) item).activate(hero);
					}
				}
			}
		}

		//if we happen to have spirit form applied with a ring of might
		if (talent == SPIRIT_FORM){
			hero.updateHT(false);
		}
	}

	public static class CachedRationsDropped extends CounterBuff{{revivePersists = true;}};
	public static class NatureBerriesDropped extends CounterBuff{{revivePersists = true;}};

	public static void onFoodEaten( Hero hero, float foodVal, Item foodSource ){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.onFoodEaten(hero, foodVal, foodSource); //SHD: pack class talents
		if (hero.hasTalent(HEARTY_MEAL)){
			//4/6 HP healed, when hero is below 33% health (with a little rounding up)
			if (hero.hasTalent(ROYAL_PRIVILEGE) ? hero.HP <= 0.30f*hero.HT : hero.HP/(float)hero.HT < 0.334f) { //SHD
				int healing = (hero.hasTalent(ROYAL_PRIVILEGE) ? 1 : 2) + 2 * hero.pointsInTalent(HEARTY_MEAL); //SHD
				hero.HP = Math.min(hero.HP + healing, hero.HT);
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(healing), FloatingText.HEALING);

			}
		}
		if (hero.hasTalent(IRON_STOMACH)){
			Buff.affect(hero, WarriorFoodImmunity.class);
		}
		if (hero.hasTalent(EMPOWERING_MEAL)){
			//2/3 bonus wand damage for next 3 zaps
			Buff.affect( hero, WandEmpower.class).set(1 + hero.pointsInTalent(EMPOWERING_MEAL), 3);
			ScrollOfRecharging.charge( hero );
		}
		int wandChargeTurns = 0;
		if (hero.hasTalent(ENERGIZING_MEAL)){
			//5/8 turns of recharging
			wandChargeTurns += 2 + 3*hero.pointsInTalent(ENERGIZING_MEAL);
		}
		int artifactChargeTurns = 0;
		if (hero.hasTalent(MYSTICAL_MEAL)){
			//3/5 turns of recharging
			artifactChargeTurns += 1 + 2*hero.pointsInTalent(MYSTICAL_MEAL);
		}
		if (hero.hasTalent(INVIGORATING_MEAL)){
			//effectively 1/2 turns of haste
			Buff.prolong( hero, Haste.class, 0.67f+hero.pointsInTalent(INVIGORATING_MEAL));
		}
		if (hero.hasTalent(STRENGTHENING_MEAL)){
			//3 bonus physical damage for next 2/3 attacks
			Buff.affect( hero, PhysicalEmpower.class).set(3, 1 + hero.pointsInTalent(STRENGTHENING_MEAL));
		}
		if (hero.hasTalent(FOCUSED_MEAL)){
			if (hero.heroClass == HeroClass.DUELIST){
				//0.67/1 charge for the duelist
				Buff.affect( hero, MeleeWeapon.Charger.class ).gainCharge((hero.pointsInTalent(FOCUSED_MEAL)+1)/3f);
				ScrollOfRecharging.charge( hero );
			} else {
				// lvl/3 / lvl/2 bonus dmg on next hit for other classes
				Buff.affect( hero, PhysicalEmpower.class).set(Math.round(hero.lvl / (4f - hero.pointsInTalent(FOCUSED_MEAL))), 1);
			}
		}
		if (hero.hasTalent(SATIATED_SPELLS)){
			if (hero.heroClass == HeroClass.CLERIC) {
				Buff.affect(hero, SatiatedSpellsTracker.class);
			} else {
				//3/5 shielding, delayed up to 10 turns
				int amount = 1 + 2*hero.pointsInTalent(SATIATED_SPELLS);
				Barrier b = Buff.affect(hero, Barrier.class);
				if (b.shielding() <= amount){
					b.setShield(amount);
					b.delay(Math.max(10-b.cooldown(), 0));
				}
			}
		}
		if (hero.hasTalent(ENLIGHTENING_MEAL)){
			if (hero.heroClass == HeroClass.CLERIC) {
				HolyTome tome = hero.belongings.getItem(HolyTome.class);
				if (tome != null) {
					// 2/3 of a charge at +1, 1 full charge at +2
					tome.directCharge( (1+hero.pointsInTalent(ENLIGHTENING_MEAL))/3f );
					ScrollOfRecharging.charge(hero);
				}
			} else {
				//2/3 turns of recharging, both kinds
				wandChargeTurns += 1 + hero.pointsInTalent(ENLIGHTENING_MEAL);
				artifactChargeTurns += 1 + hero.pointsInTalent(ENLIGHTENING_MEAL);
			}
		}

		//we process these at the end as they can stack together from some talents
		if (wandChargeTurns > 0){
			Buff.prolong( hero, Recharging.class, wandChargeTurns );
			ScrollOfRecharging.charge( hero );
			SpellSprite.show(hero, SpellSprite.CHARGE);
		}
		if (artifactChargeTurns > 0){
			ArtifactRecharge buff = Buff.affect( hero, ArtifactRecharge.class);
			if (buff.left() < artifactChargeTurns){
				buff.set(artifactChargeTurns).ignoreHornOfPlenty = foodSource instanceof HornOfPlenty;
			}
			ScrollOfRecharging.charge( hero );
			SpellSprite.show(hero, SpellSprite.CHARGE, 0, 1, 1);
		}
	}

	public static class WarriorFoodImmunity extends TargetActTriggerBuff {}

	public static float itemIDSpeedFactor( Hero hero, Item item ){
		if (hero.hasTalent(ROYAL_INTUITION)) return 1f + hero.pointsInTalent(ROYAL_INTUITION) * (0.75f + (item instanceof Wand ? 3 : item instanceof MeleeWeapon || item instanceof Armor || item instanceof Ring ? 2 : 0)); //SHD
		float factor = 1f;

		// Affected by both Warrior(1.75x/2.5x) and Duelist(2.5x/inst.) talents
		if (item instanceof MeleeWeapon){
			factor *= 1f + 1.5f*hero.pointsInTalent(ADVENTURERS_INTUITION); //instant at +2 (see onItemEquipped)
			factor *= 1f + 0.75f*hero.pointsInTalent(VETERANS_INTUITION);
		}
		// Affected by both Warrior(2.5x/inst.) and Duelist(1.75x/2.5x) talents
		if (item instanceof Armor){
			factor *= 1f + 0.75f*hero.pointsInTalent(ADVENTURERS_INTUITION);
			factor *= 1f + hero.pointsInTalent(VETERANS_INTUITION); //instant at +2 (see onItemEquipped)
		}
		// 3x/instant for Mage (see Wand.wandUsed())
		if (item instanceof Wand){
			factor *= 1f + 2.0f*hero.pointsInTalent(SCHOLARS_INTUITION);
		}
		// 3x/instant speed with Huntress talent (see MissileWeapon.proc)
		if (item instanceof MissileWeapon){
			factor *= 1f + 2.0f*hero.pointsInTalent(SURVIVALISTS_INTUITION);
		}
		// 2x/instant for Rogue (see onItemEqupped), also id's type on equip/on pickup
		if (item instanceof Ring){
			factor *= 1f + hero.pointsInTalent(THIEFS_INTUITION);
		}
		factor *= com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.identifySpeed(hero, item); //SHD: pack class talents
		return factor;
	}

	public static void onPotionUsed( Hero hero, int cell, float factor ){
	com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer.ArcherClass.potionUsed(hero, cell, factor); //SHD: fully potion
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerHooks.onPotionUsed(hero, factor); //SHD: the Adventurer's pharmaceutics talent
		if (hero.hasTalent(RESTORATION)) com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking.RatKingTalents.restoreShield(hero, factor * 0.25f * (1 + hero.pointsInTalent(RESTORATION))); //SHD
		else if (hero.hasTalent(LIQUID_WILLPOWER)){ //SHD
			// 6.5/10% of max HP
			int shieldToGive = Math.round( factor * hero.HT * (0.030f + 0.035f*hero.pointsInTalent(LIQUID_WILLPOWER)));
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldToGive), FloatingText.SHIELDING);
			Buff.affect(hero, Barrier.class).setShield(shieldToGive);
		}
		if (hero.hasTalent(LIQUID_NATURE)){
			ArrayList<Integer> grassCells = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS9){
				grassCells.add(cell+i);
			}
			Random.shuffle(grassCells);
			for (int grassCell : grassCells){
				Char ch = Actor.findChar(grassCell);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY){
					//1/2 turns of roots
					Buff.affect(ch, Roots.class, factor * hero.pointsInTalent(LIQUID_NATURE));
				}
				if (Dungeon.level.map[grassCell] == Terrain.EMPTY ||
						Dungeon.level.map[grassCell] == Terrain.EMBERS ||
						Dungeon.level.map[grassCell] == Terrain.EMPTY_DECO){
					Level.set(grassCell, Terrain.GRASS);
					GameScene.updateMap(grassCell);
				}
				CellEmitter.get(grassCell).burst(LeafParticle.LEVEL_SPECIFIC, 4);
			}
			// 4/6 cells total
			int totalGrassCells = (int) (factor * (2 + 2 * hero.pointsInTalent(LIQUID_NATURE)));
			while (grassCells.size() > totalGrassCells){
				grassCells.remove(0);
			}
			for (int grassCell : grassCells){
				int t = Dungeon.level.map[grassCell];
				if ((t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMBERS
						|| t == Terrain.GRASS || t == Terrain.FURROWED_GRASS)
						&& Dungeon.level.plants.get(grassCell) == null){
					Level.set(grassCell, Terrain.HIGH_GRASS);
					GameScene.updateMap(grassCell);
				}
			}
			Dungeon.observe();
		}
		if (hero.hasTalent(LIQUID_AGILITY)){
			//if factor > 1 then we persist for a bit after hero acting
			Buff.affect(hero, LiquidAgilEVATracker.class).addExtraTime(factor-1);
			if (factor >= 0.5f){
				Buff.prolong(hero, LiquidAgilACCTracker.class, 5f).uses = Math.round(factor);
			}
		}
	}

	public static void onScrollUsed( Hero hero, int pos, float factor, Class<?extends Item> cls ){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.onScrollUsed(hero, factor); //SHD: pack class talents
		if (hero.hasTalent(INSCRIBED_POWER)){
			// 2/3 empowered wand zaps
			Buff.affect(hero, ScrollEmpower.class).reset((int) (factor * (1 + hero.pointsInTalent(INSCRIBED_POWER))));
		}
		if (hero.hasTalent(INSCRIBED_STEALTH)){
			// 3/5 turns of stealth
			Buff.affect(hero, Invisibility.class, factor * (1 + 2*hero.pointsInTalent(INSCRIBED_STEALTH)));
			Sample.INSTANCE.play( Assets.Sounds.MELD );
		}
		if (hero.hasTalent(RECALL_INSCRIPTION) && Scroll.class.isAssignableFrom(cls) && cls != ScrollOfUpgrade.class){
			if (hero.heroClass == HeroClass.CLERIC){
				Buff.prolong(hero, RecallInscription.UsedItemTracker.class, hero.pointsInTalent(RECALL_INSCRIPTION) == 2 ? 300 : 10).item = cls;
			} else {
				// 10/15%
				if (Random.Int(20) < 1 + hero.pointsInTalent(RECALL_INSCRIPTION)){
					Reflection.newInstance(cls).collect();
					GLog.p(Messages.get(Talent.class, RECALL_INSCRIPTION.name() + ".refunded"));
				}
			}
		}
	}

	public static void onRunestoneUsed( Hero hero, int pos, Class<?extends Item> cls ){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist.ArchaeologyWell.stoneUsed(hero, cls); //SHD: the Archaeologist's well
		if (hero.hasTalent(RECALL_INSCRIPTION) && Runestone.class.isAssignableFrom(cls)){
			if (hero.heroClass == HeroClass.CLERIC){
				Buff.prolong(hero, RecallInscription.UsedItemTracker.class, hero.pointsInTalent(RECALL_INSCRIPTION) == 2 ? 300 : 10).item = cls;
			} else {

				//don't trigger on 1st intuition use
				if (cls.equals(StoneOfIntuition.class) && hero.buff(StoneOfIntuition.IntuitionUseTracker.class) != null){
					return;
				}
				// 10/15%
				if (Random.Int(20) < 1 + hero.pointsInTalent(RECALL_INSCRIPTION)){
					Reflection.newInstance(cls).collect();
					GLog.p(Messages.get(Talent.class, RECALL_INSCRIPTION.name() + ".refunded"));
				}
			}
		}
	}

	public static void onArtifactUsed( Hero hero ){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage.MageHooks.artifactUsed(hero); //SHD
		if (hero.hasTalent(ENHANCED_RINGS)){
			Buff.prolong(hero, EnhancedRings.class, 3f*hero.pointsInTalent(ENHANCED_RINGS));
		}

		if (hero.heroClass != HeroClass.CLERIC
				&& hero.hasTalent(Talent.DIVINE_SENSE)){
			Buff.prolong(hero, DivineSense.DivineSenseTracker.class, hero.cooldown()+1);
		}

		// 10/20/30%
		if (hero.heroClass != HeroClass.CLERIC
				&& hero.hasTalent(Talent.CLEANSE)
				&& Random.Int(10) < hero.pointsInTalent(Talent.CLEANSE)){
			boolean removed = false;
			for (Buff b : hero.buffs()) {
				if (b.type == Buff.buffType.NEGATIVE
						&& !(b instanceof LostInventory)) {
					b.detach();
					removed = true;
				}
			}
			if (removed && hero.sprite != null) {
				new Flare( 6, 32 ).color(0xFF4CD2, true).show( hero.sprite, 2f );
			}
		}
	}

	public static void onItemEquipped( Hero hero, Item item ){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.onItemEquipped(hero, item); //SHD: pack class talents
		boolean identify = hero.pointsInTalent(ROYAL_INTUITION) == 2; //SHD
		if (hero.pointsInTalent(VETERANS_INTUITION) == 2 && item instanceof Armor){
			identify = true;
		}
		if (hero.hasTalent(THIEFS_INTUITION) && item instanceof Ring){
			if (hero.pointsInTalent(THIEFS_INTUITION) == 2){
				identify = true;
			}
			((Ring) item).setKnown();
		}
		if (hero.pointsInTalent(ADVENTURERS_INTUITION) == 2 && item instanceof Weapon){
			identify = true;
		}

		if (identify) {
			if (ShardOfOblivion.passiveIDDisabled()) {
				if (item instanceof Weapon){
					((Weapon) item).setIDReady();
				} else if (item instanceof Armor){
					((Armor) item).setIDReady();
				} else if (item instanceof Ring){
					((Ring) item).setIDReady();
				}
			} else {
				item.identify();
			}
		}
	}

	public static void onItemCollected( Hero hero, Item item ){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.onItemCollected(hero, item); //SHD: pack class talents
		if (hero.pointsInTalent(THIEFS_INTUITION) == 2){
			if (item instanceof Ring) ((Ring) item).setKnown();
		}
	}

	public static int onAttackProc( Hero hero, Char enemy, int dmg ){

		if (hero.hasTalent(Talent.PROVOKED_ANGER)
			&& hero.buff(ProvokedAngerTracker.class) != null){
			dmg += 1 + (hero.hasTalent(KINGS_WISDOM) ? hero.pointsInTalent(KINGS_WISDOM) : 2*hero.pointsInTalent(Talent.PROVOKED_ANGER)); //SHD
			hero.buff(ProvokedAngerTracker.class).detach();
		}

		if (hero.hasTalent(Talent.LINGERING_MAGIC)
				&& hero.buff(LingeringMagicTracker.class) != null){
			dmg += Random.IntRange(hero.pointsInTalent(Talent.LINGERING_MAGIC) , 2);
			hero.buff(LingeringMagicTracker.class).detach();
		}

		if (hero.hasTalent(Talent.SUCKER_PUNCH)
				&& enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)
				&& enemy.buff(SuckerPunchTracker.class) == null){
			dmg += Random.IntRange(hero.pointsInTalent(Talent.SUCKER_PUNCH) , 2);
			Buff.affect(enemy, SuckerPunchTracker.class);
		}

		if (hero.hasTalent(Talent.FOLLOWUP_STRIKE) && enemy.isAlive() && enemy.alignment == Char.Alignment.ENEMY) {
			if (hero.belongings.attackingWeapon() instanceof MissileWeapon) {
				Buff.prolong(hero, FollowupStrikeTracker.class, 5f).object = enemy.id();
			} else if (hero.buff(FollowupStrikeTracker.class) != null
					&& hero.buff(FollowupStrikeTracker.class).object == enemy.id()){
				dmg += 1 + hero.pointsInTalent(FOLLOWUP_STRIKE);
				hero.buff(FollowupStrikeTracker.class).detach();
			}
		}

		if (hero.buff(Talent.SpiritBladesTracker.class) != null
				&& Random.Int(10) < 3*hero.pointsInTalent(Talent.SPIRIT_BLADES)){
			SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
			if (bow != null) dmg = bow.proc( hero, enemy, dmg );
			hero.buff(Talent.SpiritBladesTracker.class).detach();
		}

		if (hero.hasTalent(PATIENT_STRIKE)){
			if (hero.buff(PatientStrikeTracker.class) != null
					&& !(hero.belongings.attackingWeapon() instanceof MissileWeapon)){
				hero.buff(PatientStrikeTracker.class).detach();
				dmg += Random.IntRange(hero.pointsInTalent(Talent.PATIENT_STRIKE), 2);
			}
		}

		if (hero.hasTalent(DEADLY_FOLLOWUP) && enemy.alignment == Char.Alignment.ENEMY) {
			if (hero.belongings.attackingWeapon() instanceof MissileWeapon) {
				if (!(hero.belongings.attackingWeapon() instanceof SpiritBow.SpiritArrow)) {
					Buff.prolong(hero, DeadlyFollowupTracker.class, 5f).object = enemy.id();
				}
			} else if (hero.buff(DeadlyFollowupTracker.class) != null
					&& hero.buff(DeadlyFollowupTracker.class).object == enemy.id()){
				dmg = Math.round(dmg * (1.0f + .1f*hero.pointsInTalent(DEADLY_FOLLOWUP)));
			}
		}

		dmg = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.attackProc(hero, enemy, dmg); //SHD: pack class talents and buffs
		return dmg;
	}

	public static class ProvokedAngerTracker extends FlavourBuff{
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.WEAPON; }
		public void tintIcon(Image icon) { icon.hardlight(1.43f, 1.43f, 1.43f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
	}
	public static class LingeringMagicTracker extends FlavourBuff{
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.WEAPON; }
		public void tintIcon(Image icon) { icon.hardlight(1.43f, 1.43f, 0f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
	}
	public static class SuckerPunchTracker extends Buff{};
	public static class FollowupStrikeTracker extends FlavourBuff{
		public int object;
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0f, 0.75f, 1f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
		private static final String OBJECT    = "object";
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
	};

	public static final int MAX_TALENT_TIERS = 4;

	public static void initClassTalents( Hero hero ){
		initClassTalents( hero.heroClass, hero.talents, hero.metamorphedTalents );
	}

	public static void initClassTalents( HeroClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents){
		initClassTalents( cls, talents, new LinkedHashMap<>());
	}

	public static void initClassTalents( HeroClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents, LinkedHashMap<Talent, Talent> replacements ){
		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.classTalents(cls, talents, replacements)) return; //SHD: pack classes

		ArrayList<Talent> tierTalents = new ArrayList<>();

		//tier 1
		switch (cls){
			case WARRIOR: default:
				Collections.addAll(tierTalents, HEARTY_MEAL, VETERANS_INTUITION, PROVOKED_ANGER, IRON_WILL);
				break;
			case MAGE:
				Collections.addAll(tierTalents, EMPOWERING_MEAL, SCHOLARS_INTUITION, LINGERING_MAGIC, BACKUP_BARRIER);
				break;
			case ROGUE:
				Collections.addAll(tierTalents, CACHED_RATIONS, THIEFS_INTUITION, SUCKER_PUNCH, PROTECTIVE_SHADOWS);
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, NATURES_BOUNTY, SURVIVALISTS_INTUITION, FOLLOWUP_STRIKE, NATURES_AID);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, STRENGTHENING_MEAL, ADVENTURERS_INTUITION, PATIENT_STRIKE, AGGRESSIVE_BARRIER);
				break;
			case CLERIC:
				Collections.addAll(tierTalents, SATIATED_SPELLS, HOLY_INTUITION, SEARING_LIGHT, SHIELD_OF_LIGHT);
				break;
		}
		for (Talent talent : tierTalents){
			if (replacements.containsKey(talent)){
				talent = replacements.get(talent);
			}
			talents.get(0).put(talent, 0);
		}
		tierTalents.clear();

		//tier 2
		switch (cls){
			case WARRIOR: default:
				Collections.addAll(tierTalents, IRON_STOMACH, LIQUID_WILLPOWER, RUNIC_TRANSFERENCE, LETHAL_MOMENTUM, IMPROVISED_PROJECTILES);
				break;
			case MAGE:
				Collections.addAll(tierTalents, ENERGIZING_MEAL, INSCRIBED_POWER, WAND_PRESERVATION, ARCANE_VISION, SHIELD_BATTERY);
				break;
			case ROGUE:
				Collections.addAll(tierTalents, MYSTICAL_MEAL, INSCRIBED_STEALTH, WIDE_SEARCH, SILENT_STEPS, ROGUES_FORESIGHT);
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, INVIGORATING_MEAL, LIQUID_NATURE, REJUVENATING_STEPS, HEIGHTENED_SENSES, DURABLE_PROJECTILES);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, FOCUSED_MEAL, LIQUID_AGILITY, WEAPON_RECHARGING, LETHAL_HASTE, SWIFT_EQUIP);
				break;
			case CLERIC:
				Collections.addAll(tierTalents, ENLIGHTENING_MEAL, RECALL_INSCRIPTION, SUNRAY, DIVINE_SENSE, BLESS);
				break;
		}
		for (Talent talent : tierTalents){
			if (replacements.containsKey(talent)){
				talent = replacements.get(talent);
			}
			talents.get(1).put(talent, 0);
		}
		tierTalents.clear();

		//tier 3
		switch (cls){
			case WARRIOR: default:
				Collections.addAll(tierTalents, HOLD_FAST, STRONGMAN);
				break;
			case MAGE:
				Collections.addAll(tierTalents, DESPERATE_POWER, ALLY_WARP);
				break;
			case ROGUE:
				Collections.addAll(tierTalents, ENHANCED_RINGS, LIGHT_CLOAK);
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, POINT_BLANK, SEER_SHOT);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, PRECISE_ASSAULT, DEADLY_FOLLOWUP);
				break;
			case CLERIC:
				Collections.addAll(tierTalents, CLEANSE, LIGHT_READING);
				break;
		}
		for (Talent talent : tierTalents){
			if (replacements.containsKey(talent)){
				talent = replacements.get(talent);
			}
			talents.get(2).put(talent, 0);
		}
		tierTalents.clear();

		//tier4
		//TBD
	}

	public static void initSubclassTalents( Hero hero ){
		initSubclassTalents( hero.subClass, hero.talents );
	}

	public static void initSubclassTalents( HeroSubClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents ){
		if (cls == HeroSubClass.NONE) return;

		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.subclassTalents(cls, talents)) return; //SHD: subclasses of pack classes

		ArrayList<Talent> tierTalents = new ArrayList<>();

		//tier 3
		switch (cls){
			case BERSERKER: default:
				Collections.addAll(tierTalents, ENDLESS_RAGE, DEATHLESS_FURY, ENRAGED_CATALYST);
				break;
			case GLADIATOR:
				Collections.addAll(tierTalents, CLEAVE, LETHAL_DEFENSE, ENHANCED_COMBO);
				break;
			case BATTLEMAGE:
				Collections.addAll(tierTalents, EMPOWERED_STRIKE, MYSTICAL_CHARGE, EXCESS_CHARGE);
				break;
			case WARLOCK:
				Collections.addAll(tierTalents, SOUL_EATER, SOUL_SIPHON, NECROMANCERS_MINIONS);
				break;
			case ASSASSIN:
				Collections.addAll(tierTalents, ENHANCED_LETHALITY, ASSASSINS_REACH, BOUNTY_HUNTER);
				break;
			case FREERUNNER:
				Collections.addAll(tierTalents, EVASIVE_ARMOR, PROJECTILE_MOMENTUM, SPEEDY_STEALTH);
				break;
			case SNIPER:
				Collections.addAll(tierTalents, FARSIGHT, SHARED_ENCHANTMENT, SHARED_UPGRADES);
				break;
			case WARDEN:
				Collections.addAll(tierTalents, DURABLE_TIPS, BARKSKIN, SHIELDING_DEW);
				break;
			case CHAMPION:
				Collections.addAll(tierTalents, VARIED_CHARGE, TWIN_UPGRADES, COMBINED_LETHALITY);
				break;
			case MONK:
				Collections.addAll(tierTalents, UNENCUMBERED_SPIRIT, MONASTIC_VIGOR, COMBINED_ENERGY);
				break;
			case PRIEST:
				Collections.addAll(tierTalents, HOLY_LANCE, HALLOWED_GROUND, MNEMONIC_PRAYER);
				break;
			case PALADIN:
				Collections.addAll(tierTalents, LAY_ON_HANDS, AURA_OF_PROTECTION, WALL_OF_LIGHT);
				break;
		}
		for (Talent talent : tierTalents){
			talents.get(2).put(talent, 0);
		}
		tierTalents.clear();

	}

	public static void initArmorTalents( Hero hero ){
		initArmorTalents( hero.armorAbility, hero.talents);
	}

	public static void initArmorTalents(ArmorAbility abil, ArrayList<LinkedHashMap<Talent, Integer>> talents ){
		if (abil == null) return;

		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		for (Talent t : abil.talents()){
			talents.get(3).put(t, 0);
		}
	}

	private static final String TALENT_TIER = "talents_tier_";

	public static void storeTalentsInBundle( Bundle bundle, Hero hero ){
		for (int i = 0; i < MAX_TALENT_TIERS; i++){
			LinkedHashMap<Talent, Integer> tier = hero.talents.get(i);
			Bundle tierBundle = new Bundle();

			for (Talent talent : tier.keySet()){
				if (tier.get(talent) > 0){
					tierBundle.put(talent.name(), tier.get(talent));
				}
				if (tierBundle.contains(talent.name())){
					tier.put(talent, Math.min(tierBundle.getInt(talent.name()), talent.maxPoints()));
				}
			}
			bundle.put(TALENT_TIER+(i+1), tierBundle);
		}

		Bundle replacementsBundle = new Bundle();
		for (Talent t : hero.metamorphedTalents.keySet()){
			replacementsBundle.put(t.name(), hero.metamorphedTalents.get(t));
		}
		bundle.put("replacements", replacementsBundle);
	}

	private static final HashSet<String> removedTalents = new HashSet<>();
	static{
		//nothing atm
	}

	private static final HashMap<String, String> renamedTalents = new HashMap<>();
	static{
		//nothing atm
	}

	public static void restoreTalentsFromBundle( Bundle bundle, Hero hero ){
		if (bundle.contains("replacements")){
			Bundle replacements = bundle.getBundle("replacements");
			for (String key : replacements.getKeys()){
				String value = replacements.getString(key);
				if (renamedTalents.containsKey(key)) key = renamedTalents.get(key);
				if (renamedTalents.containsKey(value)) value = renamedTalents.get(value);
				if (!removedTalents.contains(key) && !removedTalents.contains(value)){
					try {
						hero.metamorphedTalents.put(Talent.valueOf(key), Talent.valueOf(value));
					} catch (Exception e) {
						ShatteredPixelDungeon.reportException(e);
					}
				}
			}
		}

		if (hero.heroClass != null)     initClassTalents(hero);
		if (hero.subClass != null)      initSubclassTalents(hero);
		if (hero.armorAbility != null)  initArmorTalents(hero);

		for (int i = 0; i < MAX_TALENT_TIERS; i++){
			LinkedHashMap<Talent, Integer> tier = hero.talents.get(i);
			Bundle tierBundle = bundle.contains(TALENT_TIER+(i+1)) ? bundle.getBundle(TALENT_TIER+(i+1)) : null;

			if (tierBundle != null){
				for (String tName : tierBundle.getKeys()){
					int points = tierBundle.getInt(tName);
					if (renamedTalents.containsKey(tName)) tName = renamedTalents.get(tName);
					if (!removedTalents.contains(tName)) {
						try {
							Talent talent = Talent.valueOf(tName);
							if (tier.containsKey(talent)) {
								tier.put(talent, Math.min(points, talent.maxPoints()));
							}
						} catch (Exception e) {
							ShatteredPixelDungeon.reportException(e);
						}
					}
				}
			}
		}
	}

}

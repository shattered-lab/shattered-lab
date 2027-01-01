/*
 * Shattered Lab
 * Registry of content packs and their switches. Register a new pack in ALL below, at the end
 * (the order is the order of the list in the grimoire).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.TreeSet;

public class Packs {

	private static final List<ContentPack> ALL = Arrays.asList(
			//registered packs, in menu order
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.WarpedMelee(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles.WarpedMissiles(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.WarpedMagic(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.RearrangedBooks(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana.WarpedArcana(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot.ExperiencedLoot(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.WarpedMobsA(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.WarpedMobsB(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a.MagicLingWeaponsA(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b.MagicLingWeaponsB(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.WarpedMeleeB(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.SummoningItems(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.RearrangedExtras(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing.ExperiencedFishing(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory.WarpedArmory(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.WarpedPantry(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items.MagicLingItems(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold.MagicLingGoldMobs(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.RearrangedGuns(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.arena.ExperiencedArena(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.SummoningStaffs(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.RearrangedSamurai(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.guns.WarpedGuns(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal.MagicLingNormalMobs(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.mobs.SummoningMobs(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen.WarpedFrozen(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking.RatKingPack(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare.MagicLingRareMobs(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb.MagicLingTombMobs(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer.RearrangedArcher(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.RearrangedKnight(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.RearrangedGunner(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.RearrangedMedic(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.RearrangedAdventurer(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.MagicLingBosses(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider.WarpedSpider(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.RearrangedLabs(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.temple.RearrangedTemple(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy.RearrangedAlchemy(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.MagicLingDragon(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic.ExperiencedBlackMimic(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss.SummoningAbyss(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sandbox.items.SandboxItems(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruelTrials(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs.AntiworldMobs(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items.AntiworldItems(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets.SproutedPets(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms.AntiworldArms(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot.AntiworldTarot(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior.AntiworldTaintedWarrior(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldBonus(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.SproutedKeys(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.AntiworldRatCity(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedBosses(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew.SproutedDew(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror.AntiworldMirror(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes.AntiworldGnomes(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge.AntiworldForge(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber.AntiworldBarber(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items.SproutedItems(),
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic.AntiworldHeretic(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue.AntiworldTaintedRogue(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress.AntiworldTaintedHuntress(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules.AntiworldRules(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage.AntiworldTaintedMage(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.AntiworldRegions(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mechanical.AntiworldMechanicalHunter(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.jasg.AntiworldJasg(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.AntiworldAlien(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.CramYokai(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist.AntiworldArchaeologist(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alchemy.AntiworldAlchemy(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots.AntiworldRobots(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court.RatKingCourtPack(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.MagicLingBzmdr(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword.MagicLingSpellsword(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.thief.MagicLingThief(), //SHD
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas.MagicLingChristmas() //SHD
	);

	//texts of the built-in mod rules (hacks/packs/rules/), keyed by class path like pack texts
	public static final String RULES_MESSAGES = "messages/packs/rules";

	public static List<ContentPack> all(){
		return ALL;
	}

	public static ContentPack byId(String id){
		for (ContentPack p : ALL) if (p.id().equals(id)) return p;
		return null;
	}

	private static String key(ContentPack p){
		return "shd_pack_" + p.id();
	}

	//packs are off by default, so a new player gets the standard game and picks what to turn on (WndPacksIntro
	//asks once, at hero select). The headless stand starts with every pack on (-Dshd.packsOn=true).
	public static boolean defaultOn = Boolean.getBoolean("shd.packsOn");

	private static final String KEY_RUN = "shd_run_packs"; //save of a game with several players

	//the packs of a game with several players: chosen by the host, fixed when the game starts and the same on
	//every device. Null while this device uses its own switches (a solo game, the host before the start)
	private static volatile HashSet<String> shared = null;

	public static boolean enabled(ContentPack p){
		HashSet<String> s = shared;
		if (s != null && Party.coopSetting()) return s.contains(p.id());
		return chosen(p);
	}

	//this device's own switch, whatever the current game uses
	public static boolean chosen(ContentPack p){
		return SPDSettings.getBoolean(key(p), defaultOn);
	}

	//the player has used the switch of this pack, whichever way it stands
	public static boolean touched(ContentPack p){
		return com.watabou.utils.GameSettings.contains(key(p));
	}

	public static void share(String[] ids){
		shared = ids == null ? null : new HashSet<>(Arrays.asList(ids));
	}

	public static String[] sharedIds(){
		HashSet<String> s = shared;
		return s == null ? null : s.toArray(new String[0]);
	}

	public static String[] chosenIds(){
		ArrayList<String> out = new ArrayList<>();
		for (ContentPack p : ALL) if (chosen(p)) out.add(p.id());
		return out.toArray(new String[0]);
	}

	//a new run starts (Dungeon.init)
	public static void startRun(){
		share(Party.coopSetting() ? chosenIds() : null);
	}

	public static void store(Bundle bundle){
		HashSet<String> s = shared;
		if (s != null && Party.isCoop()) bundle.put(KEY_RUN, new TreeSet<>(s).toArray(new String[0]));
	}

	//a game with several players saved without the list was played without packs
	public static void restore(Bundle bundle, boolean coop){
		if (!coop) share(null);
		else share(bundle.contains(KEY_RUN) ? bundle.getStringArray(KEY_RUN) : new String[0]);
	}

	public static int enabledCount(){
		int n = 0;
		for (ContentPack p : ALL) if (enabled(p)) n++;
		return n;
	}

	public static void enabled(ContentPack p, boolean value){
		SPDSettings.put(key(p), value);
		//the host may change the packs of a running game, the others get them with the next state of the game
		HashSet<String> s = shared;
		if (s == null || Net.isClient()) return;
		s = new HashSet<>(s);
		if (value) s.add(p.id());
		else s.remove(p.id());
		shared = s;
	}

	public static ArrayList<ContentPack> active(){
		ArrayList<ContentPack> out = new ArrayList<>();
		for (ContentPack p : ALL) if (enabled(p)) out.add(p);
		return out;
	}

	//sections of all enabled packs (item search and the test stand)
	public static ArrayList<LibraryCatalog.Section> activeSections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		for (ContentPack p : active()) out.addAll(p.sections());
		return out;
	}

	//monsters of all enabled packs (bestiary)
	public static ArrayList<Class<? extends Mob>> activeMobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		for (ContentPack p : active()) out.addAll(p.mobs());
		return out;
	}

	//Water in a saved well still works after switching the pack off.
	public static Class<?>[] wellTypes(com.shatteredpixel.shatteredpixeldungeon.levels.Level level){
		ArrayList<Class<?>> types = new ArrayList<>();
		types.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth.class);
		types.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfAwareness.class);
		for (Class<?> type : level.blobs.keySet()){
			if (com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater.class.isAssignableFrom(type)
					&& !types.contains(type)) types.add(type);
		}
		return types.toArray(new Class<?>[0]);
	}

	//message bundles of all packs, enabled or not: items of a pack switched off can still be in a save
	public static ArrayList<String> messageFiles(){
		ArrayList<String> out = new ArrayList<>();
		out.add(RULES_MESSAGES);
		for (ContentPack p : ALL) if (!out.contains(p.messages())) out.add(p.messages());
		return out;
	}
}

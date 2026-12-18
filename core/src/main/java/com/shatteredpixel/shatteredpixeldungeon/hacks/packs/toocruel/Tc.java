// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's modifier list (tcpd/Modifiers.kt): all 105 modifiers in the order of their fork ids, which are
// also the bits of the share code. Saves and settings keep rule ids built from the names: never rename or
// reorder the constants. Fork ids 0 to 8 are the vanilla challenges; the others become mod rules (TcRule)
// once they are ported (PORTED).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.thoughtless.Thoughtless;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public enum Tc {
	ON_DIET(0, "no_food", Challenges.NO_FOOD, "", "HERO ITEM"),
	FAITH_ARMOR(1, "no_armor", Challenges.NO_ARMOR, "", "HERO ITEM"),
	PHARMACOPHOBIA(2, "no_healing", Challenges.NO_HEALING, "", "HERO ITEM"),
	BARREN_LAND(3, "no_herbalism", Challenges.NO_HERBALISM, "", "ITEM LEVEL"),
	SWARM_INTELLIGENCE(4, "swarm_intelligence", Challenges.SWARM_INTELLIGENCE, "", "ENEMY"),
	DARKNESS(5, "darkness", Challenges.DARKNESS, "", "LEVEL HERO"),
	FORBIDDEN_RUNES(6, "no_scrolls", Challenges.NO_SCROLLS, "", "ITEM"),
	CHAMPION_ENEMIES(7, "champion_enemies", Challenges.CHAMPION_ENEMIES, "", "ENEMY COMBAT NEW_STUFF"),
	STRONGER_BOSSES(8, "stronger_bosses", Challenges.STRONGER_BOSSES, "", "COMBAT BOSS"),
	CARDINAL_DISABILITY(9, null, 0, "", "COMBAT NEW_STUFF"),
	RACING_THE_DEATH(10, null, 0, "", "EXTREME HERO NEW_STUFF"),
	HORDE(11, null, 0, "", "ENEMY LEVEL"),
	INVASION(12, null, 0, "", "HARD ENEMY LEVEL"),
	GREAT_MIGRATION(13, null, 0, "INVASION", "EXTREME ENEMY LEVEL"),
	MUTAGEN(14, null, 0, "", "ENEMY RNG"),
	EVOLUTION(15, null, 0, "MUTAGEN", "HARD ENEMY RNG"),
	ROTTEN_LUCK(16, null, 0, "", "HERO RNG COMBAT"),
	ARROWHEAD(17, null, 0, "", "HERO COMBAT NEW_STUFF"),
	THUNDERSTRUCK(18, null, 0, "ARROWHEAD", "SILLY HERO COMBAT"),
	SECOND_TRY(19, null, 0, "", "LEVEL ITEM RNG"),
	CRYSTAL_SHELTER(20, null, 0, "", "COMBAT NEW_STUFF"),
	CRYSTAL_BLOOD(21, null, 0, "", "COMBAT NEW_STUFF"),
	DEEPER_DANGER(22, null, 0, "", "COMBAT TRAPS"),
	HEAD_START(23, null, 0, "", "POSITIVE DUNGEON"),
	BLINDNESS(24, null, 0, "", "HARD HERO"),
	BLOODBAG(25, null, 0, "", "HERO COMBAT NEW_STUFF"),
	REVENGE(26, null, 0, "", "COMBAT NEW_STUFF"),
	REVENGE_FURY(27, null, 0, "", "COMBAT NEW_STUFF"),
	PREPARED_ENEMIES(28, null, 0, "", "ENEMY COMBAT"),
	REPEATER(29, null, 0, "", "TRAPS"),
	DUPLICATOR(30, null, 0, "", "ENEMY TRAPS"),
	EXTREME_CAUTION(31, null, 0, "", "LEVEL TRAPS"),
	COLOSSEUM(32, null, 0, "CHAMPION_ENEMIES", "EXTREME ENEMY"),
	PATRON_SAINTS(33, null, 0, "", "COMBAT NEW_STUFF"),
	PERSISTENT_SAINTS(34, null, 0, "PATRON_SAINTS", "HARD COMBAT"),
	HOLY_WATER(35, null, 0, "", "COMBAT LEVEL NEW_STUFF"),
	INTOXICATION(36, null, 0, "", "HERO ITEM NEW_STUFF"),
	PLAGUE(37, null, 0, "", "HERO ITEM NEW_STUFF"),
	TOXIC_WATER(38, null, 0, "", "HERO LEVEL NEW_STUFF"),
	CERTAINTY_OF_STEEL(39, null, 0, "", "HERO NEW_STUFF"),
	PARADOX_LEVELGEN(40, null, 0, "", "LEVEL SILLY"),
	RETIERED(41, null, 0, "", "ITEM"),
	UNTIERED(42, null, 0, "RETIERED", "HARD ITEM RNG"),
	UNSTABLE_ACCESSORIES(43, null, 0, "", "SILLY ITEM RNG HERO"),
	PANDEMONIUM(44, null, 0, "", "SILLY ITEM RNG HERO"),
	BARRIER_BREAKER(45, null, 0, "", "HERO"),
	MOLES(46, null, 0, "", "HARD ENEMY LEVEL NEW_STUFF"),
	LOFT(47, null, 0, "", "SILLY LEVEL"),
	BULKY_FRAME(48, null, 0, "", "ENEMY HERO"),
	SLIDING(49, null, 0, "", "SILLY LEVEL HERO NEW_STUFF"),
	INSOMNIA(50, null, 0, "", "HARD HERO ENEMY"),
	LOOT_PARADISE(51, null, 0, "", "POSITIVE ITEM LEVEL"),
	GOLDEN_COLOSSUS(52, null, 0, "CERTAINTY_OF_STEEL", "POSITIVE HERO NEW_STUFF"),
	BOMBERMOB(53, null, 0, "", "SILLY ENEMY NEW_STUFF"),
	CURSED(54, null, 0, "", "ITEM"),
	CURSE_MAGNET(55, null, 0, "CURSED", "HARD HERO ITEM"),
	SHROUDING_PRESENCE(56, null, 0, "BULKY_FRAME", "HARD ENEMY HERO"),
	EXTERMINATION(57, null, 0, "", "DUNGEON ENEMY NEW_STUFF"),
	POSTPAID_LOOT(58, null, 0, "EXTERMINATION", "HARD ITEM ITEM DUNGEON NEW_STUFF"),
	MIMICS(59, null, 0, "", "ITEM MIMICS LEVEL"),
	MIMICS_ALL(60, null, 0, "MIMICS", "HARD ITEM MIMICS LEVEL"),
	MIMICS_GRIND(61, null, 0, "MIMICS", "POSITIVE MIMICS LEVEL"),
	CONSTELLATION(62, null, 0, "BOMBERMOB", "SILLY ENEMY NEW_STUFF"),
	REPOPULATION(63, null, 0, "", "ENEMY"),
	RESURRECTION(64, null, 0, "REPOPULATION", "HARD ENEMY"),
	FRACTAL_HIVE(65, null, 0, "REPOPULATION", "EXTREME ENEMY"),
	PRISON_EXPRESS(66, null, 0, "HEAD_START", "DUNGEON"),
	CROOKED_DIE(67, null, 0, "", "SILLY RNG"),
	CRUMBLED_STAIRS(68, null, 0, "", "DUNGEON"),
	MULTICLASSING(69, null, 0, "", "SILLY HERO"),
	EXOTIC_GOODS(70, null, 0, "", "POSITIVE ITEM"),
	DROUGHT(71, null, 0, "", "LEVEL"),
	OVER_THE_EDGE(72, null, 0, "", "LEVEL SILLY"),
	WHIPLASH(73, null, 0, "", "SILLY COMBAT"),
	CASUAL_APPROACH(74, null, 0, "", "HERO COMBAT"),
	LET_THEM_REST(75, null, 0, "", "POSITIVE HERO"),
	ETERNAL_FLAMES(76, null, 0, "", "ENEMY ENVIRONMENT"),
	DOMAIN_OF_HELL(77, null, 0, "", "HARD LEVEL ENVIRONMENT"),
	JACK_IN_A_BOX(78, null, 0, "", "MIMICS ENEMY LEVEL"),
	BOXED(79, null, 0, "", "MIMICS ENEMY LEVEL"),
	RECURSIVE_HIERARCHY(80, null, 0, "JACK_IN_A_BOX", "MIMICS ENEMY"),
	CROWD_DIVERSITY(81, null, 0, "", "ENEMY COMBAT"),
	IN_YOUR_FACE(82, null, 0, "", "ENEMY LEVEL"),
	BODY_TRAPS(83, null, 0, "", "TRAPS"),
	PERFECT_INFORMATION(84, null, 0, "", "POSITIVE HERO"),
	SAFETY_BUFFER(85, null, 0, "", "POSITIVE"),
	SKELETON_CREW(86, null, 0, "", "ENEMY LEVEL HERO"),
	ABANDONED_SHIP(87, null, 0, "SKELETON_CREW", "ENEMY LEVEL"),
	TIER_UP(88, null, 0, "UNTIERED", "ITEM BOSS"),
	UNINSPIRED_TO_LEARN(89, null, 0, "", "HERO BOSS"),
	INFERTILITY(90, null, 0, "", "ENEMY POSITIVE"),
	HYDRA(91, null, 0, "INFERTILITY", "ENEMY"),
	PROTECTED_GOODS(92, null, 0, "", "ITEM BOSS DUNGEON"),
	BOSS_RUSH(93, null, 0, "HEAD_START PROTECTED_GOODS", "BOSS DUNGEON"),
	COMPLETE_KNOWLEDGE(94, null, 0, "", "POSITIVE ITEM"),
	THOUGHTLESS(95, null, 0, "COMPLETE_KNOWLEDGE", "ITEM"),
	FORCED_PACIFISM(96, null, 0, "UNINSPIRED_TO_LEARN", "ENEMY COMBAT EXTREME"),
	BLESSING_FOR_THE_WORTHY(97, null, 0, "", "POSITIVE BOSS"),
	TIMELESS_BODY(98, null, 0, "", "COMBAT NEW_STUFF"),
	BLACKJACK(99, null, 0, "", "DUNGEON ITEM NEW_STUFF"),
	GAMBLECORE(100, null, 0, "BLACKJACK", "ITEM NEW_STUFF RNG"),
	APPROACHING_INFINITY(101, null, 0, "HORDE INFERTILITY", "ENEMY LEVEL EXTREME"),
	SIMPLIFIED_PROGRESSION(102, null, 0, "UNINSPIRED_TO_LEARN", "HERO"),
	YET_ANOTHER_UPGRADE(103, null, 0, "", "ITEM"),
	SECOND_CHANCE(104, null, 0, "", "POSITIVE");

	public static final int COUNT = 105;

	//modifiers ported so far; each batch of the port added its own (all of them now)
	public static final EnumSet<Tc> PORTED = EnumSet.of(
			//batch 1: spawn knobs
			HORDE, SKELETON_CREW, ABANDONED_SHIP, EXTREME_CAUTION, DROUGHT, INVASION, GREAT_MIGRATION, MUTAGEN,
			EVOLUTION, DEEPER_DANGER, INFERTILITY, REPOPULATION, RESURRECTION, FRACTAL_HIVE, COLOSSEUM,
			//batch 2: dungeon flow, loot, Boss Rush and Blackjack
			HEAD_START, PROTECTED_GOODS, BOSS_RUSH, PRISON_EXPRESS, CRUMBLED_STAIRS, LOOT_PARADISE, SECOND_TRY, CURSED,
			CURSE_MAGNET, EXOTIC_GOODS, BLACKJACK, GAMBLECORE,
			//batch 3: combat core
			CARDINAL_DISABILITY, ARROWHEAD, THUNDERSTRUCK, BLOODBAG, TIMELESS_BODY, REVENGE, REVENGE_FURY,
			PREPARED_ENEMIES, ROTTEN_LUCK, WHIPLASH, FORCED_PACIFISM, UNINSPIRED_TO_LEARN, SIMPLIFIED_PROGRESSION,
			BLESSING_FOR_THE_WORTHY, SAFETY_BUFFER,
			//batch 4: hero conditions
			INTOXICATION, PLAGUE, TOXIC_WATER, CERTAINTY_OF_STEEL, GOLDEN_COLOSSUS, BLINDNESS, LET_THEM_REST,
			PERFECT_INFORMATION, INSOMNIA, CASUAL_APPROACH, BARRIER_BREAKER, SLIDING, MULTICLASSING, COMPLETE_KNOWLEDGE,
			THOUGHTLESS,
			//batch 5: enemies and environment
			CRYSTAL_SHELTER, CRYSTAL_BLOOD, PATRON_SAINTS, PERSISTENT_SAINTS, HOLY_WATER, CROWD_DIVERSITY, HYDRA,
			IN_YOUR_FACE, BODY_TRAPS, REPEATER, DUPLICATOR, ETERNAL_FLAMES, DOMAIN_OF_HELL, BOMBERMOB, CONSTELLATION,
			//batch 6: level shape, gear rolls, dice
			MOLES, LOFT, BULKY_FRAME, SHROUDING_PRESENCE, OVER_THE_EDGE, PARADOX_LEVELGEN, APPROACHING_INFINITY, CROOKED_DIE,
			RETIERED, UNTIERED, TIER_UP, UNSTABLE_ACCESSORIES, PANDEMONIUM,
			//batch 7: mimics, extermination and the last hero modifiers
			MIMICS, MIMICS_ALL, MIMICS_GRIND, JACK_IN_A_BOX, BOXED, RECURSIVE_HIERARCHY, EXTERMINATION, POSTPAID_LOOT,
			RACING_THE_DEATH, YET_ANOTHER_UPGRADE, SECOND_CHANCE
	);

	//the fork's own list order (its "default" sort)
	public static final List<Tc> DEFAULT_ORDER = Collections.unmodifiableList(Arrays.asList(
			CHAMPION_ENEMIES, COLOSSEUM, STRONGER_BOSSES, ON_DIET, FAITH_ARMOR, PHARMACOPHOBIA, BARREN_LAND, DROUGHT,
			SWARM_INTELLIGENCE, DARKNESS, FORBIDDEN_RUNES, CARDINAL_DISABILITY, RACING_THE_DEATH, HORDE, INVASION,
			GREAT_MIGRATION, MUTAGEN, EVOLUTION, ROTTEN_LUCK, ARROWHEAD, THUNDERSTRUCK, SECOND_TRY, CRYSTAL_SHELTER,
			CRYSTAL_BLOOD, DEEPER_DANGER, HEAD_START, PRISON_EXPRESS, BLINDNESS, BLOODBAG, REVENGE, REVENGE_FURY,
			PREPARED_ENEMIES, REPEATER, DUPLICATOR, BODY_TRAPS, EXTREME_CAUTION, PATRON_SAINTS, PERSISTENT_SAINTS,
			HOLY_WATER, INTOXICATION, PLAGUE, TOXIC_WATER, CERTAINTY_OF_STEEL, GOLDEN_COLOSSUS, PARADOX_LEVELGEN,
			RETIERED, UNTIERED, TIER_UP, UNSTABLE_ACCESSORIES, PANDEMONIUM, BARRIER_BREAKER, MOLES, LOFT, BULKY_FRAME,
			SHROUDING_PRESENCE, SLIDING, INSOMNIA, LOOT_PARADISE, BOMBERMOB, CONSTELLATION, CURSED, CURSE_MAGNET,
			EXTERMINATION, POSTPAID_LOOT, MIMICS, MIMICS_ALL, MIMICS_GRIND, JACK_IN_A_BOX, RECURSIVE_HIERARCHY, BOXED,
			REPOPULATION, RESURRECTION, FRACTAL_HIVE, INFERTILITY, HYDRA, CROOKED_DIE, CRUMBLED_STAIRS, MULTICLASSING,
			EXOTIC_GOODS, OVER_THE_EDGE, WHIPLASH, CASUAL_APPROACH, LET_THEM_REST, ETERNAL_FLAMES, DOMAIN_OF_HELL,
			CROWD_DIVERSITY, IN_YOUR_FACE, PERFECT_INFORMATION, COMPLETE_KNOWLEDGE, THOUGHTLESS, SAFETY_BUFFER,
			SKELETON_CREW, ABANDONED_SHIP, UNINSPIRED_TO_LEARN, SIMPLIFIED_PROGRESSION, PROTECTED_GOODS, BOSS_RUSH,
			FORCED_PACIFISM, BLESSING_FOR_THE_WORTHY, TIMELESS_BODY, BLACKJACK, GAMBLECORE, APPROACHING_INFINITY,
			YET_ANOTHER_UPGRADE, SECOND_CHANCE
	));

	//the fork's hard conflicts (Modifiers.kt), both ways
	private static final Tc[][] CONFLICTS = {
			{ABANDONED_SHIP, HORDE},
			{INFERTILITY, REPOPULATION},
			{BLOODBAG, TIMELESS_BODY},
			{FORCED_PACIFISM, EXTERMINATION},
	};

	public final int forkId;
	//the fork's text key: the vanilla challenge key for ids 0 to 8, else the name in lower case
	public final String key;
	//the vanilla challenge bit for ids 0 to 8, else 0
	public final int vanillaMask;
	private final String depNames;
	private final String tagNames;

	Tc(int forkId, String key, int vanillaMask, String deps, String tags){
		this.forkId = forkId;
		this.key = key != null ? key : name().toLowerCase(Locale.ROOT);
		this.vanillaMask = vanillaMask;
		this.depNames = deps;
		this.tagNames = tags;
	}

	public boolean vanilla(){
		return vanillaMask != 0;
	}

	public boolean ported(){
		return PORTED.contains(this);
	}

	//can be chosen in this version: a vanilla challenge or a ported rule
	public boolean available(){
		return vanilla() || ported();
	}

	public String ruleId(){
		return "toocruel_" + name().toLowerCase(Locale.ROOT);
	}

	public static Tc byRuleId(String id){
		if (id == null || !id.startsWith("toocruel_")) return null;
		try {
			return valueOf(id.substring("toocruel_".length()).toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e){
			return null;
		}
	}

	public static Tc byForkId(int id){
		return values()[id];
	}

	public String title(){
		return Messages.get(vanilla() ? Challenges.class : Tc.class, key);
	}

	public String desc(){
		//Thoughtless lists the items it destroys
		if (this == THOUGHTLESS) return Messages.get(Tc.class, key + "_desc", Thoughtless.itemNames());
		return Messages.get(vanilla() ? Challenges.class : Tc.class, key + "_desc");
	}

	public Tc[] requires(){
		ArrayList<Tc> out = new ArrayList<>();
		for (String n : depNames.split(" ")) if (!n.isEmpty()) out.add(valueOf(n));
		return out.toArray(new Tc[0]);
	}

	public Tc[] conflicts(){
		ArrayList<Tc> out = new ArrayList<>();
		for (Tc[] pair : CONFLICTS){
			if (pair[0] == this) out.add(pair[1]);
			if (pair[1] == this) out.add(pair[0]);
		}
		return out.toArray(new Tc[0]);
	}

	//tags as the fork shows them: sorted, NORMAL added when no difficulty tag is set, ADDON when the
	//modifier needs another one
	public List<Tag> tags(){
		LinkedHashSet<Tag> raw = new LinkedHashSet<>();
		for (String n : tagNames.split(" ")) if (!n.isEmpty()) raw.add(Tag.valueOf(n));
		ArrayList<Tag> out = new ArrayList<>(raw);
		Collections.sort(out);
		boolean normal = true;
		for (Tag t : out) if (t.difficulty()) normal = false;
		if (normal) out.add(Tag.NORMAL);
		if (requires().length > 0) out.add(Tag.ADDON);
		return out;
	}

	public enum Tag {
		NEW_STUFF, EASY, NORMAL, HARD, EXTREME, SILLY, POSITIVE, ENEMY, HERO, COMBAT, LEVEL, ENVIRONMENT, ITEM, RNG,
		DUNGEON, TRAPS, MIMICS, BOSS, ADDON;

		public boolean difficulty(){
			return this == SILLY || this == POSITIVE || this == NORMAL || this == HARD || this == EXTREME;
		}

		public String title(){
			return Messages.get(Tc.class, "tag_" + name().toLowerCase(Locale.ROOT));
		}

		public String desc(){
			return Messages.get(Tc.class, "tag_" + name().toLowerCase(Locale.ROOT) + "_desc");
		}
	}
}

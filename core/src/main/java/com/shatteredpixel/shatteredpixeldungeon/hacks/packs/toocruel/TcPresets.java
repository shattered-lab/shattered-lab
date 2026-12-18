// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The 32 trials the fork bundles (assets/trials/normal.json, hard.json, extreme.json), decoded from their share
// codes once and kept here as plain lists. Online trial lists, user lists and per-trial scores are not ported.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TcPresets {

	public static final String[] GROUPS = {"normal", "hard", "extreme"};

	public static final List<Preset> ALL = Collections.unmodifiableList(Arrays.asList(
			new Preset("tier_list", "normal", null, "STRONGER_BOSSES RETIERED"),
			new Preset("bloodbath", "normal", null, "ARROWHEAD BLOODBAG"),
			new Preset("great_faith", "normal", HeroClass.CLERIC, "FAITH_ARMOR PATRON_SAINTS"),
			new Preset("withered_garden", "normal", HeroClass.HUNTRESS, "BARREN_LAND CARDINAL_DISABILITY"),
			new Preset("champions_path", "normal", null, "CHAMPION_ENEMIES STRONGER_BOSSES"),
			new Preset("downgrade", "normal", null, "FORBIDDEN_RUNES RETIERED UNTIERED"),
			new Preset("amethyst", "normal", null, "CRYSTAL_SHELTER CRYSTAL_BLOOD"),
			new Preset("clumsiness_unforgiven", "normal", null, "ROTTEN_LUCK PREPARED_ENEMIES BARRIER_BREAKER SLIDING"),
			new Preset("minefield", "normal", null, "REPEATER EXTREME_CAUTION"),
			new Preset("toxic_spillage", "normal", null, "INTOXICATION TOXIC_WATER"),
			new Preset("unarmored_statue", "normal", null, "ON_DIET FAITH_ARMOR SECOND_TRY CERTAINTY_OF_STEEL"),
			new Preset("timeless_wealth", "normal", null, "CERTAINTY_OF_STEEL GOLDEN_COLOSSUS EXOTIC_GOODS TIMELESS_BODY"),
			new Preset("gambling_addiction", "normal", null, "RETIERED CROOKED_DIE BLACKJACK GAMBLECORE"),
			new Preset("boss_hunt", "hard", null, "STRONGER_BOSSES HEAD_START RETIERED UNTIERED SKELETON_CREW TIER_UP UNINSPIRED_TO_LEARN PROTECTED_GOODS BOSS_RUSH"),
			new Preset("nine_chal", "hard", null, "ON_DIET FAITH_ARMOR PHARMACOPHOBIA BARREN_LAND SWARM_INTELLIGENCE DARKNESS FORBIDDEN_RUNES CHAMPION_ENEMIES STRONGER_BOSSES"),
			new Preset("mimic_madness", "hard", null, "CERTAINTY_OF_STEEL LOOT_PARADISE GOLDEN_COLOSSUS EXTERMINATION POSTPAID_LOOT MIMICS MIMICS_ALL"),
			new Preset("stargazing", "hard", null, "BOMBERMOB CONSTELLATION REPOPULATION FRACTAL_HIVE"),
			new Preset("apocalypse", "hard", null, "BARREN_LAND SWARM_INTELLIGENCE MUTAGEN INSOMNIA"),
			new Preset("wall_breakers", "hard", null, "SWARM_INTELLIGENCE MOLES"),
			new Preset("operation_bloodmoon", "hard", null, "SWARM_INTELLIGENCE HORDE MUTAGEN EVOLUTION REVENGE REVENGE_FURY"),
			new Preset("the_dark_ages", "hard", null, "DARKNESS BLINDNESS PLAGUE TOXIC_WATER"),
			new Preset("roarborers", "hard", null, "REVENGE MOLES INSOMNIA"),
			new Preset("the_unblessed_machine", "hard", HeroClass.DUELIST, "FAITH_ARMOR PHARMACOPHOBIA HORDE HEAD_START PREPARED_ENEMIES CERTAINTY_OF_STEEL BARRIER_BREAKER"),
			new Preset("bastard_of_shadows", "hard", HeroClass.ROGUE, "RACING_THE_DEATH ARROWHEAD BLINDNESS RETIERED UNTIERED LOFT"),
			new Preset("academy_dropout", "hard", HeroClass.MAGE, "FORBIDDEN_RUNES PARADOX_LEVELGEN RETIERED UNTIERED UNSTABLE_ACCESSORIES PANDEMONIUM"),
			new Preset("trap_generation_facility", "hard", null, "BULKY_FRAME SHROUDING_PRESENCE BODY_TRAPS INFERTILITY HYDRA"),
			new Preset("nuclear_reaction", "hard", null, "HORDE BOMBERMOB INFERTILITY APPROACHING_INFINITY SECOND_CHANCE"),
			new Preset("the_broken_shield", "extreme", null, "PHARMACOPHOBIA ARROWHEAD THUNDERSTRUCK LOOT_PARADISE MIMICS MIMICS_GRIND"),
			new Preset("the_challenger", "extreme", null, "CHAMPION_ENEMIES STRONGER_BOSSES HEAD_START COLOSSEUM RETIERED"),
			new Preset("extinction_event", "extreme", null, "INVASION GREAT_MIGRATION DEEPER_DANGER HEAD_START REPEATER DUPLICATOR EXTREME_CAUTION PARADOX_LEVELGEN"),
			new Preset("the_holy_city", "extreme", null, "FAITH_ARMOR CHAMPION_ENEMIES PATRON_SAINTS PERSISTENT_SAINTS HOLY_WATER"),
			new Preset("teh_chariot", "extreme", null, "SWARM_INTELLIGENCE HORDE HEAD_START MOLES BULKY_FRAME SLIDING")
	));

	public static Preset byKey(String key){
		for (Preset p : ALL) if (p.key.equals(key)) return p;
		return null;
	}

	public static String groupTitle(String group){
		return Messages.get(TcPresets.class, "group_" + group);
	}

	public static class Preset {
		public final String key;
		public final String group;
		//the hero class the trial is played with, or null
		public final HeroClass lockedClass;
		public final List<Tc> modifiers;

		Preset(String key, String group, HeroClass lockedClass, String modifiers){
			this.key = key;
			this.group = group;
			this.lockedClass = lockedClass;
			ArrayList<Tc> mods = new ArrayList<>();
			for (String n : modifiers.split(" ")) mods.add(Tc.valueOf(n));
			this.modifiers = Collections.unmodifiableList(mods);
		}

		public String title(){
			return Messages.get(TcPresets.class, key);
		}

		//the vanilla challenges of the trial
		public int challengeMask(){
			int mask = 0;
			for (Tc t : modifiers) mask |= t.vanillaMask;
			return mask;
		}

		//modifiers of the trial this version lacks (none since all 96 are ported)
		public List<Tc> missing(){
			ArrayList<Tc> out = new ArrayList<>();
			for (Tc t : modifiers) if (!t.available()) out.add(t);
			return out;
		}

		public boolean complete(){
			return missing().isEmpty();
		}
	}
}

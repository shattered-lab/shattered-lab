/*
 * Shattered Lab, shared code of the Sprouted packs.
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c.
 *
 * The run state Sprouted keeps in vanilla classes (Dungeon.limitedDrops, the Statistics kill counters, the
 * Dungeon flags and the pet fields of Hero) lives here instead: a hero buff with no icon, saved with the hero.
 * A hero without it (an old save, a run that never met Sprouted content) reads everything as zero: use peek()
 * to read and get() to write.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class SproutedState extends Buff {

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	//kill counters (Statistics.archersKilled, skeletonsKilled, albinoPiranhasKilled, goldThievesKilled)
	public int archers, skeletons, albinos, goldThieves;

	//once-per-run drops already given (Dungeon.limitedDrops): the keys and the trophies, by name
	public final HashSet<String> dropped = new HashSet<>();

	//the pet (Hero.haspet, petType, petLevel, petKills, petHP, petExperience, petCooldown, petCount). The pet
	//copies itself here every turn; the whistle brings it back from this copy if it is lost.
	public boolean hasPet;
	public int petId = -1;
	public String petClass;
	public int petLevel, petKills, petHP, petExp, petCooldown;
	public int petsLost;

	//the dew (Dungeon.dewDraw, dewWater, wings), set by the Tinkerers
	public boolean dewDraw, dewWater, wings;

	//key levels: visits so far (each visit builds the level anew, from its own seed), and the rewards of
	//the last key used, handed over when the hero arrives back
	public int keyVisits;
	public final ArrayList<Item> keyRewards = new ArrayList<>();

	//lairs: visits so far (each builds its lair anew, from its own seed)
	public int lairVisits;

	//Dew Draw (rule sprouted_dew_draw): the moves to spare from the last floor cleared (Statistics.prevfloormoves),
	//the main dungeon floor the hero was on last, and a record of each main dungeon floor made while the rule is on
	//(the fork keeps these on the Level and in Dungeon.pars), by depth
	public int drawSpare;
	public int drawLastDepth = -1;
	public final HashMap<Integer, Floor> drawFloors = new HashMap<>();

	//one main dungeon floor under Dew Draw: its move goal, the hero's moves on it, whether it is cleared, whether
	//the hero has arrived there yet (the first arrival is the fork's newLevel, which gives the dew charge), and the
	//ids of the monsters it was made with (the fork's Mob.originalgen)
	public static class Floor implements Bundlable {
		public int depth, goal, moves;
		public boolean cleared, visited;
		public int[] originals = new int[0];

		private static final String DEPTH = "depth", GOAL = "goal", MOVES = "moves", CLEARED = "cleared",
				VISITED = "visited", ORIGINALS = "originals";

		@Override
		public void storeInBundle(Bundle bundle) {
			bundle.put(DEPTH, depth);
			bundle.put(GOAL, goal);
			bundle.put(MOVES, moves);
			bundle.put(CLEARED, cleared);
			bundle.put(VISITED, visited);
			bundle.put(ORIGINALS, originals);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			depth = bundle.getInt(DEPTH);
			goal = bundle.getInt(GOAL);
			moves = bundle.getInt(MOVES);
			cleared = bundle.getBoolean(CLEARED);
			visited = bundle.getBoolean(VISITED);
			originals = bundle.contains(ORIGINALS) ? bundle.getIntArray(ORIGINALS) : new int[0];
		}
	}

	//the buff, added on first use
	public static SproutedState get(){
		return Buff.affect(Party.keeper(), SproutedState.class);
	}

	//the buff if the hero has one, else null (read it as zero)
	public static SproutedState peek(){
		return Party.keeper() == null ? null : Party.keeper().buff(SproutedState.class);
	}

	public boolean drop(String what){
		return dropped.add(what);
	}

	@Override
	public boolean act() {
		//a store of numbers: it never needs a turn
		diactivate();
		return true;
	}

	private static final String ARCHERS = "archers", SKELETONS = "skeletons", ALBINOS = "albinos", THIEVES = "gold_thieves";
	private static final String DROPPED = "dropped";
	private static final String HAS_PET = "has_pet", PET_ID = "pet_id", PET_CLASS = "pet_class", PET_LEVEL = "pet_level",
			PET_KILLS = "pet_kills", PET_HP = "pet_hp", PET_EXP = "pet_exp", PET_COOLDOWN = "pet_cooldown", PETS_LOST = "pets_lost";
	private static final String DEW_DRAW = "dew_draw", DEW_WATER = "dew_water", WINGS = "wings";
	private static final String KEY_VISITS = "key_visits", KEY_REWARDS = "key_rewards";
	private static final String LAIR_VISITS = "lair_visits";
	private static final String DRAW_SPARE = "draw_spare", DRAW_LAST = "draw_last_depth", DRAW_FLOORS = "draw_floors";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ARCHERS, archers);
		bundle.put(SKELETONS, skeletons);
		bundle.put(ALBINOS, albinos);
		bundle.put(THIEVES, goldThieves);
		bundle.put(DROPPED, dropped.toArray(new String[0]));
		bundle.put(HAS_PET, hasPet);
		bundle.put(PET_ID, petId);
		if (petClass != null) bundle.put(PET_CLASS, petClass);
		bundle.put(PET_LEVEL, petLevel);
		bundle.put(PET_KILLS, petKills);
		bundle.put(PET_HP, petHP);
		bundle.put(PET_EXP, petExp);
		bundle.put(PET_COOLDOWN, petCooldown);
		bundle.put(PETS_LOST, petsLost);
		bundle.put(DEW_DRAW, dewDraw);
		bundle.put(DEW_WATER, dewWater);
		bundle.put(WINGS, wings);
		bundle.put(KEY_VISITS, keyVisits);
		bundle.put(KEY_REWARDS, keyRewards);
		bundle.put(LAIR_VISITS, lairVisits);
		bundle.put(DRAW_SPARE, drawSpare);
		bundle.put(DRAW_LAST, drawLastDepth);
		bundle.put(DRAW_FLOORS, drawFloors.values());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		archers = bundle.getInt(ARCHERS);
		skeletons = bundle.getInt(SKELETONS);
		albinos = bundle.getInt(ALBINOS);
		goldThieves = bundle.getInt(THIEVES);
		dropped.clear();
		if (bundle.contains(DROPPED)) for (String s : bundle.getStringArray(DROPPED)) dropped.add(s);
		hasPet = bundle.getBoolean(HAS_PET);
		petId = bundle.contains(PET_ID) ? bundle.getInt(PET_ID) : -1;
		petClass = bundle.contains(PET_CLASS) ? bundle.getString(PET_CLASS) : null;
		petLevel = bundle.getInt(PET_LEVEL);
		petKills = bundle.getInt(PET_KILLS);
		petHP = bundle.getInt(PET_HP);
		petExp = bundle.getInt(PET_EXP);
		petCooldown = bundle.getInt(PET_COOLDOWN);
		petsLost = bundle.getInt(PETS_LOST);
		dewDraw = bundle.getBoolean(DEW_DRAW);
		dewWater = bundle.getBoolean(DEW_WATER);
		wings = bundle.getBoolean(WINGS);
		keyVisits = bundle.getInt(KEY_VISITS);
		keyRewards.clear();
		if (bundle.contains(KEY_REWARDS)) for (Bundlable b : bundle.getCollection(KEY_REWARDS)) if (b instanceof Item) keyRewards.add((Item) b);
		lairVisits = bundle.getInt(LAIR_VISITS);
		drawSpare = bundle.getInt(DRAW_SPARE);
		drawLastDepth = bundle.contains(DRAW_LAST) ? bundle.getInt(DRAW_LAST) : -1;
		drawFloors.clear();
		if (bundle.contains(DRAW_FLOORS)) for (Bundlable b : bundle.getCollection(DRAW_FLOORS)) {
			if (b instanceof Floor) drawFloors.put(((Floor) b).depth, (Floor) b);
		}
	}
}

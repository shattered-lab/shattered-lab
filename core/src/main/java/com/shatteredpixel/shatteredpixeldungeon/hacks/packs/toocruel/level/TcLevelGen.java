// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's level post-create pipeline (tcpd/hooks/LevelHooks.kt, postCreateHook): run at the end of
// Level.create(), inside the level's seeded generator, after its mobs and items. The steps and the modifiers in
// each keep the fork's order.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.BlackjackShopLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blobs.PatronSaintsBlob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.PhaseShift;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcLevels;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class TcLevelGen {

	private TcLevelGen(){}

	//items a modifier wants next to the entrance of the level being created
	public static final ArrayList<Item> guaranteedNearEntrance = new ArrayList<>();

	public static void postCreate(Level level){
		//the Library is never touched
		if (TooCruel.libraryLevel(level)){
			TooCruel.clearGuaranteed();
			return;
		}
		guaranteedNearEntrance.clear();

		itemPopulation(level);
		terrain(level);
		itemChanges(level);
		enemies(level);
		placeGuaranteedNearEntrance(level);
		TooCruel.clearGuaranteed();
	}

	//the Blackjack shop: Loot Paradise and Blackjack leave it alone, as in the fork (the modifiers that skip boss and
	//branch levels skip it too)
	private static boolean shop(Level level){
		return level instanceof BlackjackShopLevel;
	}

	//1. modifiers that add or remove items
	private static void itemPopulation(Level level){
		if (TooCruel.on(Tc.HEAD_START)) Loot.headStart(level);
		if (TooCruel.on(Tc.SECOND_TRY)) SecondTry.apply(level);
		if (TooCruel.on(Tc.LOOT_PARADISE) && !shop(level)) Loot.lootParadise(level);
		if (TooCruel.on(Tc.FORCED_PACIFISM)) guaranteedNearEntrance.add(new PhaseShift());
	}

	//2. modifiers that change terrain but not items
	private static void terrain(Level level){
		if (TooCruel.on(Tc.DROUGHT)) Drought.apply(level);
		if (TooCruel.on(Tc.HOLY_WATER)) holyWater(level);
		//a chasm in the shop would drop the hero into a new, empty shop of the Blackjack branch
		if (TooCruel.on(Tc.LOFT) && !shop(level)) Loft.apply(level);
		if (TooCruel.on(Tc.THUNDERSTRUCK)) thunderstruck(level);
		if (TooCruel.on(Tc.OVER_THE_EDGE)) OverTheEdge.apply(level);
		if (TooCruel.on(Tc.DOMAIN_OF_HELL) && !shop(level)) DomainOfHell.apply(level);
	}

	//the fork's applyHolyWater (tcpd/hooks/level/MiscModifiers.kt): every water cell gets a saint area of at least
	//one stack
	private static void holyWater(Level level){
		for (int i = 0; i < level.length(); i++){
			if (level.map[i] == Terrain.WATER){
				Blob.seed(i, PatronSaintsBlob.SEED_BLESS, PatronSaintsBlob.class, level);
			}
		}
	}

	//the fork's applyThunderstruck: every trap is shown, for fairness (the trap's own reveal() would also redraw the
	//map of the scene on screen, which is not this level while it is made)
	private static void thunderstruck(Level level){
		for (Trap trap : level.traps.valueList()){
			trap.visible = true;
			if (level.map[trap.pos] == Terrain.SECRET_TRAP){
				Level.set(trap.pos, Terrain.TRAP, level);
			}
		}
	}

	//3. modifiers that change the items already on the level
	private static void itemChanges(Level level){
		if (TooCruel.on(Tc.CURSED)) Loot.cursed(level);
		if (TooCruel.on(Tc.PROTECTED_GOODS)) Loot.protectedGoods(level);
		if (TooCruel.on(Tc.BLACKJACK) && !shop(level)) Loot.blackjack(level);
	}

	//4. modifiers that create or change enemies
	private static void enemies(Level level){
		if (TooCruel.on(Tc.MIMICS)) Mimics.mimics(level);
		if (TooCruel.on(Tc.IN_YOUR_FACE)) InYourFace.apply(level);
		if (TooCruel.on(Tc.APPROACHING_INFINITY)) ApproachingInfinity.apply(level);
		if (TooCruel.on(Tc.EXTERMINATION)) Extermination.apply(level);
		if (TooCruel.on(Tc.JACK_IN_A_BOX)) Mimics.jackInTheBox(level);
		if (TooCruel.on(Tc.BOXED)) Mimics.boxed(level);
		if (TooCruel.on(Tc.RECURSIVE_HIERARCHY)) Mimics.recursiveHierarchy(level);
	}

	//5. guaranteed items, next to the entrance
	private static void placeGuaranteedNearEntrance(Level level){
		if (guaranteedNearEntrance.isEmpty()) return;
		LevelTransition t = level.getTransition(LevelTransition.Type.REGULAR_ENTRANCE);
		if (t != null){
			int entrance = t.cell();
			ArrayList<Integer> valid = new ArrayList<>();
			for (int o : PathFinder.NEIGHBOURS8){
				int pos = entrance + o;
				if (pos >= 0 && pos < level.length() && level.passable[pos]) valid.add(pos);
			}
			for (Item item : guaranteedNearEntrance){
				Integer cell = Random.element(valid);
				int target = cell == null ? entrance : cell;
				level.drop(item, target);
				TcLevels.furrowCell(level, target);
			}
		}
		guaranteedNearEntrance.clear();
	}
}

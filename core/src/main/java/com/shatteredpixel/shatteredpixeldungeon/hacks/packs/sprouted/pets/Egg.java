/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * items/Egg.java.
 *
 * What hatches depends on what the egg went through. BREAK OPEN takes the first row that matches:
 *   on 10 summoning traps         fairy (sugarplum fairy in December)
 *   frozen 5 times (1 in December) blue dragon
 *   on 5 poison dart traps         violet dragon
 *   on 5 lightning traps           green dragon (the shocking and storm traps)
 *   30 turns in fire               red dragon
 *   1 turn in fire                 velocirooster
 *   carried 10000 turns            scorpion
 *   carried 2000 turns             spider
 *   none of these                  the egg breaks, a yolk
 * A pet needs a free cell next to the hero, and the hero can have one pet at a time: otherwise the egg
 * is "not ready" and stays. SHAKE hints at what is inside.
 *
 * Shattered Lab additions: the Library's eggs are kept warm already (labPet: the pet they hatch into,
 * whatever the counters say), and the first pet hatched brings a whistle along, as the pet window of the
 * fork's hero screen is the whistle's window here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedClock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class Egg extends Item {

	public static final String AC_BREAK = "BREAK";
	public static final String AC_SHAKE = "SHAKE";

	public static final float TIME_TO_USE = 1;

	public static final int FAIRY = 10;
	public static final int BLUE_DRAGON = 5, BLUE_DRAGON_DECEMBER = 1;
	public static final int VIOLET_DRAGON = 5;
	public static final int GREEN_DRAGON = 5;
	public static final int RED_DRAGON = 30;
	public static final int VELOCIROOSTER = 1;
	public static final int SCORPION = 10000;
	public static final int SPIDER = 2000;

	{
		image = PetSheet.EGG;
		unique = true;
		stackable = false;
	}

	public int moves, burns, freezes, poisons, lits, summons;
	//inside a cold spell right now (a freeze counts once per spell)
	public boolean chilled;
	//a Library egg: the pet it hatches into
	public String labPet;

	public Egg lab(Class<? extends PET> pet){
		labPet = pet.getName();
		return this;
	}

	// ------------------------------------------------------------------ what is inside

	static boolean december(){
		return SproutedClock.month() == SproutedClock.DECEMBER;
	}

	//the pet this egg hatches into now, or null: a yolk
	@SuppressWarnings("unchecked")
	public Class<? extends PET> hatchling(){
		if (labPet != null){
			Class<?> c = Reflection.forName(labPet);
			if (c != null && PET.class.isAssignableFrom(c)) return (Class<? extends PET>) c;
		}
		if (summons >= FAIRY)                                         return december() ? SugarplumFairy.class : Fairy.class;
		if (freezes >= (december() ? BLUE_DRAGON_DECEMBER : BLUE_DRAGON)) return BlueDragon.class;
		if (poisons >= VIOLET_DRAGON)                                 return VioletDragon.class;
		if (lits >= GREEN_DRAGON)                                     return GreenDragon.class;
		if (burns >= RED_DRAGON)                                      return RedDragon.class;
		if (burns >= VELOCIROOSTER)                                   return Velocirooster.class;
		if (moves >= SCORPION)                                        return Scorpion.class;
		if (moves >= SPIDER)                                          return Spider.class;
		return null;
	}

	//SHAKE's answer for a pet
	protected String shakeKey(Class<? extends PET> pet){
		if (pet == null) return "slosh";
		if (PetFairy.class.isAssignableFrom(pet)) return "zap";
		if (pet == Velocirooster.class) return "scratch";
		if (pet == Scorpion.class || pet == Spider.class) return "slithers";
		return "kicks";
	}

	// ------------------------------------------------------------------ actions

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_BREAK);
		actions.add(AC_SHAKE);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_BREAK)){
			Class<? extends PET> pet = hatchling();
			if (pet == null){
				detach(hero.belongings.backpack);
				GLog.w(Messages.get(Egg.class, "yolk"));
				hero.next();
			} else if (hatch(hero, Reflection.newInstance(pet))){
				detach(hero.belongings.backpack);
				GLog.w(Messages.get(Egg.class, "hatch"));
				giveWhistle(hero);
				EggWarmth.watch();
				hero.next();
			} else {
				GLog.w(Messages.get(Egg.class, "not_ready"));
				hero.spendAndNext(TIME_TO_USE);
			}

		} else if (action.equals(AC_SHAKE)){
			String key = shakeKey(hatchling());
			GLog.w(Messages.get(Egg.class, key));
			if (key.equals("zap") && hero.sprite != null){
				hero.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
				hero.sprite.flash();
				//the fork's 1 damage, which never kills here
				if (hero.HP > 1) hero.damage(1, new DM100.LightningBolt());
			}
		}
	}

	//a free cell next to the hero (fork: getSpawnPos)
	public static int spawnCell(int around){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8){
			int c = around + n;
			if (Dungeon.level.insideMap(c) && Dungeon.level.passable[c] && Actor.findChar(c) == null) cells.add(c);
		}
		return cells.isEmpty() ? -1 : Random.element(cells);
	}

	//a level 1 pet comes out next to the hero and becomes theirs (fork: eggHatch); false if it cannot
	public static boolean hatch(Hero hero, PET pet){
		if (pet == null) return false;
		SproutedState s = SproutedState.peek();
		if (s != null && s.hasPet) return false;
		int cell = spawnCell(hero.pos);
		if (cell == -1) return false;
		place(pet, hero.pos, cell);
		return true;
	}

	//a new pet at cell, pushed out from the cell from
	public static void place(PET pet, int from, int cell){
		pet.spawn(1);
		pet.HP = pet.HT;
		pet.pos = cell;
		pet.state = pet.WANDERING;
		pet.adopt();
		GameScene.add(pet);
		if (from != cell) Actor.add(new Pushing(pet, from, cell));
		if (pet.sprite != null){
			pet.sprite.alpha(0);
			pet.sprite.parent.add(new AlphaTweener(pet.sprite, 1, 0.15f));
		}
	}

	//the pet window lives on the whistle: a hero who has none gets one with their first pet
	public static void giveWhistle(Hero hero){
		if (hero.belongings.getItem(Whistle.class) != null) return;
		Whistle w = new Whistle();
		if (!w.collect()) Dungeon.level.drop(w, hero.pos).sprite.drop();
		GLog.i(Messages.get(Egg.class, "whistle"));
	}

	// ------------------------------------------------------------------ the counters

	//an egg landing on a trap counts it, as the fork's traps counted the eggs in their heap
	public static void landOn(int cell, Egg egg){
		if (Dungeon.level == null || !Dungeon.level.insideMap(cell)) return;
		int t = Dungeon.level.map[cell];
		if (t != Terrain.TRAP && t != Terrain.SECRET_TRAP) return;
		Trap trap = Dungeon.level.traps.get(cell);
		if (trap == null || !trap.active) return;

		ArrayList<Egg> eggs = new ArrayList<>();
		eggs.add(egg);
		Heap heap = Dungeon.level.heaps.get(cell);
		if (heap != null && heap.type == Heap.Type.HEAP){
			for (Item i : heap.items) if (i instanceof Egg && i != egg) eggs.add((Egg) i);
		}
		for (Egg e : eggs){
			if (trap instanceof SummoningTrap) e.summons++;
			else if (trap instanceof PoisonDartTrap) e.poisons++;
			else if (trap instanceof ShockingTrap || trap instanceof StormTrap) e.lits++;
		}
	}

	@Override
	protected void onThrow(int cell) {
		landOn(cell, this);
		super.onThrow(cell);
		EggWarmth.watch();
	}

	@Override
	public void doDrop(Hero hero) {
		landOn(hero.pos, this);
		super.doDrop(hero);
		EggWarmth.watch();
	}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
		boolean had = EggWarmth.first(hero, getClass()) != null;
		if (super.doPickUp(hero, pos)){
			chilled = false;
			GLog.w(Messages.get(Egg.class, "warm"));
			if (had) GLog.w(Messages.get(Egg.class, "one_warm"));
			EggWarmth.watch();
			return true;
		}
		return false;
	}

	@Override
	public boolean collect(com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag container) {
		boolean ok = super.collect(container);
		if (ok) EggWarmth.watch();
		return ok;
	}

	// ------------------------------------------------------------------ texts

	@Override
	public String name() {
		Class<? extends PET> pet = labPet != null ? hatchling() : null;
		if (pet != null) return Messages.get(Egg.class, "name_lab", Messages.get(pet, "name"));
		return super.name();
	}

	@Override
	public String desc() {
		String d = super.desc();
		Class<? extends PET> pet = labPet != null ? hatchling() : null;
		if (pet != null) d += "\n\n" + Messages.get(Egg.class, "lab_hint", Messages.get(pet, "name"));
		return d;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 500 * quantity;
	}

	private static final String MOVES = "moves", BURNS = "burns", FREEZES = "freezes", POISONS = "poisons",
			LITS = "lits", SUMMONS = "summons", CHILLED = "chilled", LAB_PET = "lab_pet";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(MOVES, moves);
		bundle.put(BURNS, burns);
		bundle.put(FREEZES, freezes);
		bundle.put(POISONS, poisons);
		bundle.put(LITS, lits);
		bundle.put(SUMMONS, summons);
		bundle.put(CHILLED, chilled);
		if (labPet != null) bundle.put(LAB_PET, labPet);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		moves = bundle.getInt(MOVES);
		burns = bundle.getInt(BURNS);
		freezes = bundle.getInt(FREEZES);
		poisons = bundle.getInt(POISONS);
		lits = bundle.getInt(LITS);
		summons = bundle.getInt(SUMMONS);
		chilled = bundle.getBoolean(CHILLED);
		labPet = bundle.contains(LAB_PET) ? bundle.getString(LAB_PET) : null;
	}
}

// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's RetieredBuff (tcpd/actors/buffs/RetieredBuff.kt): Retiered gives each melee and thrown weapon class a
// tier of its own for the run; Untiered makes every weapon tier 1 with the lost tiers as upgrades; Tier Up raises
// every tier by 1 after each boss. The weapons the hero has are retiered when the buff comes and every turn after.
// The tier an item got is saved with the item (TooCruel.storeItem), so a loaded game doesn't add the lost tiers as
// upgrades again (the fork did, on every load).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class RetieredBuff extends Buff implements TcBuffs.OnBossSlain {

	{
		//act right after the hero, to retier new weapons
		actPriority = HERO_PRIO - 1;
		revivePersists = true;
	}

	//made when the buff first comes to the hero (a loaded buff has its own)
	private TiersMap tiers = null;
	private int universalBonus = 0;

	@Override
	public boolean attachTo(Char target){
		if (!(target instanceof Hero)) return false;
		if (!super.attachTo(target)) return false;
		if (tiers == null) tiers = TiersMap.create();
		processInventory((Hero) target);
		return true;
	}

	@Override
	public boolean act(){
		if (!(target instanceof Hero)){
			detach();
			return true;
		}
		//the Library pauses the run: weapons keep the tiers they have
		if (!TooCruel.paused()) processInventory((Hero) target);
		spend(TICK);
		return true;
	}

	public void processInventory(Hero hero){
		if (tiers == null) tiers = TiersMap.create();
		boolean untiered = TooCruel.on(Tc.UNTIERED);
		for (Item item : hero.belongings){
			int deducted = 0;
			if (item instanceof MeleeWeapon){
				MeleeWeapon w = (MeleeWeapon) item;
				int original = w.tier;
				w.tier = tiers.tierFor(w.getClass(), w.tier) + universalBonus;
				deducted = original - w.tier;
			} else if (item instanceof MissileWeapon){
				MissileWeapon w = (MissileWeapon) item;
				int original = w.tier;
				w.tier = tiers.tierFor(w.getClass(), w.tier) + universalBonus;
				deducted = original - w.tier;
			}
			if (untiered && deducted > 0){
				//the universal bonus raises the tier, which would leave weapons found later less upgraded; it is added
				//to keep them even
				int gain = UpgradeLimit.levels(item, deducted + universalBonus);
				if (gain > 0) item.level(item.level() + gain);
			}
		}
	}

	@Override
	public void onBossSlain(){
		if (!TooCruel.on(Tc.TIER_UP) || !(target instanceof Hero)) return;
		universalBonus++;
		processInventory((Hero) target);
	}

	//for tests and the window
	public int tierOf(Class<?> weapon){
		return tiers == null ? -1 : tiers.known(weapon);
	}

	public int universalBonus(){
		return universalBonus;
	}

	private static final String TIERS = "tiers";
	private static final String UNIVERSAL_BONUS = "universal_bonus";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		if (tiers != null) bundle.put(TIERS, tiers);
		bundle.put(UNIVERSAL_BONUS, universalBonus);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		if (bundle.contains(TIERS)) tiers = (TiersMap) bundle.get(TIERS);
		if (bundle.contains(UNIVERSAL_BONUS)) universalBonus = bundle.getInt(UNIVERSAL_BONUS);
	}

	//the tier of each weapon class seen in the run
	public static class TiersMap implements Bundlable {

		//in the order the classes were seen (the fork's mutableMapOf)
		private final LinkedHashMap<Class<?>, Integer> tiers = new LinkedHashMap<>();

		//the fork rolled the two tier 6 classes in the constructor, which also ran when a game was loaded; here only a
		//new map rolls them
		public static TiersMap create(){
			TiersMap m = new TiersMap();
			if (!TooCruel.on(Tc.UNTIERED)){
				m.pickTierSix(new Generator.Category[]{Generator.Category.MIS_T2, Generator.Category.MIS_T3,
						Generator.Category.MIS_T4, Generator.Category.MIS_T5});
				m.pickTierSix(new Generator.Category[]{Generator.Category.WEP_T2, Generator.Category.WEP_T3,
						Generator.Category.WEP_T4, Generator.Category.WEP_T5});
			}
			return m;
		}

		public int tierFor(Class<?> weapon, int curTier){
			Integer t = tiers.get(weapon);
			if (t != null) return t;
			int tier;
			if (TooCruel.on(Tc.UNTIERED)){
				tier = 1;
			} else {
				//tier 1: 50% -1 (stays 1), 25% the same, 25% +1, never random
				//other tiers: 50% -1, 20% the same, 25% +1, 5% a random tier from 1 to 5
				int roll = Random.chances(new float[]{0.5f, curTier != 1 ? 0.20f : 0.25f, 0.25f, curTier != 1 ? 0.05f : 0f});
				if (roll == 3){
					tier = Random.Int(1, 6);
				} else {
					tier = (int) GameMath.gate(1, curTier + (roll - 1), 5);
				}
			}
			tiers.put(weapon, tier);
			return tier;
		}

		public int known(Class<?> weapon){
			Integer t = tiers.get(weapon);
			return t == null ? -1 : t;
		}

		private void pickTierSix(Generator.Category[] categories){
			ArrayList<Class<?>> items = new ArrayList<>();
			for (Generator.Category cat : categories){
				for (Class<?> cl : cat.classes){
					if (cl != null) items.add(cl);
				}
			}
			tiers.put(items.get(Random.index(items)), 6);
		}

		private static final String TIERS = "tiers";
		private static final String CLASSES = "classes";

		@Override
		public void restoreFromBundle(Bundle bundle){
			int[] t = bundle.getIntArray(TIERS);
			Class<?>[] classes = bundle.getClassArray(CLASSES);
			tiers.clear();
			for (int i = 0; i < t.length && i < classes.length; i++){
				//a class gone from the game since the save is left out
				if (classes[i] != null) tiers.put(classes[i], t[i]);
			}
		}

		@Override
		public void storeInBundle(Bundle bundle){
			int[] t = new int[tiers.size()];
			Class<?>[] classes = new Class<?>[tiers.size()];
			int i = 0;
			for (Map.Entry<Class<?>, Integer> e : tiers.entrySet()){
				classes[i] = e.getKey();
				t[i] = e.getValue();
				i++;
			}
			bundle.put(TIERS, t);
			bundle.put(CLASSES, classes);
		}
	}
}

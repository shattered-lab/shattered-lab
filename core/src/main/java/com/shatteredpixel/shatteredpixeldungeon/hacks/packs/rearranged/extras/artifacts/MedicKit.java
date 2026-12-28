/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * MedicKit: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon, where it is
 * the Medic's artifact. It fills a little whenever you heal naturally (Regeneration calls regenCharge) and
 * its charge can be used all at once for fast healing. Strength potions, elixirs of might and pills of
 * awakening upgrade it, and every level makes you immune to one more debuff. The fork's elixir of talent
 * (not ported) was one more way to upgrade it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfAwakening;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class MedicKit extends Artifact {

	{
		image = ExtrasSheet.FIRST_AID_KIT;

		levelCap = 10;

		defaultAction = AC_USE;
	}

	public static final String AC_USE = "USE";
	public static final String AC_ADD = "ADD";

	//the debuffs the kit protects from, one more with every level
	private static final Class<?>[] IMMUNE = {
			Cripple.class, Ooze.class, Blindness.class, Chill.class, Vertigo.class, Corrosion.class,
			Weakness.class, Poison.class, Bleeding.class, Paralysis.class
	};

	@Override
	public ArrayList<String> actions(Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && level() < levelCap && !cursed) {
			actions.add(AC_ADD);
		}
		if (isEquipped( hero ) && charge >= 1 && !cursed) {
			actions.add(AC_USE);
		}
		return actions;
	}

	private int healAmt() {
		int healing = Math.round(charge * (this.level()+1) * 0.5f);
		if (Dungeon.isChallenged(Challenges.NO_HEALING)) healing = Math.round(healing * 0.33f);
		return healing;
	}

	@Override
	public void execute(Hero hero, String action ) {
		super.execute(hero, action);

		if (action.equals(AC_ADD)){
			GameScene.selectItem( itemSelector );
		}
		if (action.equals(AC_USE)) {
			useKit(hero);
		}
	}

	private void useKit(Hero hero) {
		if (healAmt() < 1) {
			GLog.w(Messages.get(this, "no_charge"));
			return;
		}
		Healing healing = Buff.affect(hero, Healing.class);
		healing.setHeal(healAmt(), 0.25f, 0, true);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		charge = 0;
		updateQuickslot();
	}

	@Override
	public String info() {
		String info = super.info();

		if (cursed && cursedKnown && !isEquipped( Dungeon.hero() )) {
			info += "\n\n" + Messages.get(Artifact.class, "curse_known");
		} else if (!isIdentified() && cursedKnown && !isEquipped( Dungeon.hero())) {
			info += "\n\n" + Messages.get(Artifact.class, "not_cursed");
		}

		if (!cursed && isEquipped( Dungeon.hero() )) {
			info += "\n\n" + Messages.get(this, "use_desc", healAmt());
		}

		return info;
	}

	@Override
	public String status() {
		return Messages.format( "%d", healAmt() );
	}

	private void onUpgrade(int upgrades, Item item) {
		if (upgrades > 0) {
			if (this.level() + upgrades > levelCap) {
				upgrades = levelCap - this.level();
			}
			GLog.p(Messages.get(MedicKit.class, "upgrade"));

			upgrade(upgrades);
			if (Dungeon.hero().buff(MedicKitBuff.class) != null) {
				Dungeon.hero().buff(MedicKitBuff.class).updateImmunity();
			}
			item.detach(Dungeon.hero().belongings.backpack);
			Dungeon.hero().sprite.operate(Dungeon.hero().pos);
			Dungeon.hero().spendAndNext(Actor.TICK);
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		}
	}

	@Override
	public void charge(Hero hero, float amount) {
		float chargeAmt = amount * RingOfEnergy.artifactChargeMultiplier(hero);
		if (charge + chargeAmt >= hero.HT) {
			chargeAmt = hero.HT-charge; //can't charge over the hero's max HP
		}
		if (cursed) chargeAmt = 0;

		partialCharge += chargeAmt;
		while (partialCharge >= 1) {
			charge++;
			partialCharge--;
		}
		updateQuickslot();
	}

	//called when the hero regains health naturally (hook in Regeneration)
	public static void regenCharge(Char hero) {
		if (hero instanceof Hero) {
			MedicKitBuff buff = hero.buff(MedicKitBuff.class);
			if (buff != null) buff.charge((Hero) hero, 0.25f);
		}
	}

	private String immuneList() {
		StringBuilder list = new StringBuilder();
		for (int i = 0; i < Math.min(level(), IMMUNE.length); i++) {
			if (i > 0) list.append(", ");
			list.append(Messages.get(IMMUNE[i], "name"));
		}
		return list.toString();
	}

	@Override
	public String desc() {
		String desc = super.desc();

		if (isEquipped( Dungeon.hero() )){
			if (cursed) {
				desc += "\n\n";
				desc += Messages.get(this, "desc_cursed");
			} else if (level() > 0) {
				desc += "\n\n";
				desc += Messages.get(this, "desc_equipped", immuneList());
			}
		}
		return desc;
	}

	protected WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(MedicKit.class, "inv_title");
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return PotionBandolier.class;
		}

		// PillOfAwakening: +1
		// PotionOfStrength: +2
		// ElixirOfMight: +2
		@Override
		public boolean itemSelectable(Item item) {
			return (item instanceof PillOfAwakening
					|| item instanceof PotionOfStrength
					|| item instanceof ElixirOfMight)
					&& item.isIdentified();
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null && itemSelectable(item)) {
				onUpgrade(item instanceof PillOfAwakening ? 1 : 2, item);
			}
		}
	};

	@Override
	public int value() {
		return 0;
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new MedicKitBuff();
	}

	public class MedicKitBuff extends ArtifactBuff {
		{
			updateImmunity();
		}

		@Override
		public boolean act() {
			cleanse();
			spend(TICK);
			return true;
		}

		private void cleanse() {
			if (cursed) return;
			for (int i = 0; i < Math.min(level(), IMMUNE.length); i++) {
				Buff debuff = target.buff((Class<? extends Buff>) IMMUNE[i]);
				if (debuff != null) debuff.detach();
			}
		}

		private void updateImmunity() {
			immunities.clear();
			for (int i = 0; i < Math.min(level(), IMMUNE.length); i++) {
				immunities.add(IMMUNE[i]);
			}
		}
	}
}

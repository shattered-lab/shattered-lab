/*
 * Shattered Lab, content pack "Magic Ling: items".
 * GoldIronHammer: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword.ZeroDefense;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items.curses.Fragile;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//a hammer blow at an enemy within reach. At +2 it only breaks the target's defense, at +4 it smashes everything
//around it, at +6 it leaves enemies exposed, at +8 it hits harder and at +10 it reaches 5x5 cells. With 4 charges
//(from +6) it can gild a weapon instead (Gilding), and a cursed one puts a crystal curse on the worn weapon.
//Changes from the fork: it has no level-up of its own there, so its work gives experience here; gilding was
//learned from two blacksmiths for their favor, here +6 brings it and +10 the stronger effects
public class GoldIronHammer extends Artifact {

	public static final String AC_BLAST = "BLAST";
	public static final String AC_GILD = "GILD";
	public static final int GILD_COST = 4;

	{
		image = MLItemSheet.GOLD_IRON_HAMMER;
		levelCap = 10;
		usesTargeting = true;
		updateChargeCap(true);
		defaultAction = AC_BLAST;
	}

	private void updateChargeCap(boolean refill){
		chargeCap = Math.min(10, level() / 2 + 1);
		if (refill){
			charge = chargeCap;
			partialCharge = 0f;
		} else {
			charge = Math.min(charge, chargeCap);
		}
	}

	@Override
	public Item upgrade() {
		super.upgrade();
		updateChargeCap(true);
		return this;
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		chargeCap = Math.min(10, level() / 2 + 1);
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new BlastRecharger();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed && hero.buff(MagicImmune.class) == null){
			actions.add(AC_BLAST);
			if (charge >= GILD_COST) actions.add(AC_GILD);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_BLAST)){
			if (!isEquipped(hero)) GLog.i(Messages.get(Artifact.class, "need_to_equip"));
			else if (cursed) GLog.w(Messages.get(this, "cursed"));
			else GameScene.selectCell(blaster);
		} else if (action.equals(AC_GILD)){
			if (!isEquipped(hero)) GLog.i(Messages.get(Artifact.class, "need_to_equip"));
			else if (cursed) GLog.w(Messages.get(this, "cursed"));
			else if (hero.buff(MagicImmune.class) != null) GLog.w(Messages.get(this, "cant_immune"));
			else if (charge < GILD_COST) GLog.w(Messages.get(this, "cant_no_charge_gild", GILD_COST));
			else GameScene.selectItem(gilder);
		}
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isEquipped(Dungeon.hero()) && cursed) desc += "\n\n" + Messages.get(this, "desc_cursed");
		return desc;
	}

	@Override
	public void charge(Hero target, float amount) {
		if (cursed || target.buff(MagicImmune.class) != null || amount <= 0f || charge >= chargeCap) return;
		partialCharge += 0.1f * amount;
		while (partialCharge >= 1f && charge < chargeCap){
			partialCharge -= 1f;
			charge++;
		}
		if (charge >= chargeCap){
			charge = chargeCap;
			partialCharge = 0f;
		}
		updateQuickslot();
	}

	public class BlastRecharger extends ArtifactBuff {

		@Override
		public void detach() {
			lift((Hero) target);
			super.detach();
		}

		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			KindOfWeapon worn = hero.belongings.weapon;
			if (!cursed) lift(hero);
			else if (!(worn instanceof Weapon) || ((Weapon) worn).gilding == null || ((Weapon) worn).gilding.curse == null){
				lift(hero);
				if (worn instanceof Weapon) Gilding.of((Weapon) worn).curse = new Fragile();
			}
			LockedFloor lock = target.buff(LockedFloor.class);
			if (charge < chargeCap && !cursed && target.buff(MagicImmune.class) == null
					&& (lock == null || lock.regenOn())){
				double lost = chargeCap - charge;
				float gain = 1f / Math.max(1f, 80f - (float) (lost * lost));
				partialCharge += gain * RingOfEnergy.artifactChargeMultiplier(target);
				while (partialCharge >= 1f && charge < chargeCap){
					partialCharge -= 1f;
					charge++;
				}
				if (charge >= chargeCap) partialCharge = 0f;
			}
			updateQuickslot();
			spend(TICK);
			return true;
		}
	}

	//takes the crystal curse off every weapon of the hero
	private static void lift(Hero hero){
		for (Weapon w : hero.belongings.getAllItems(Weapon.class)) if (w.gilding != null) w.gilding.curse = null;
	}

	//breaks the defense of an enemy, and leaves it exposed from +6 on
	private void crush(Char ch){
		if (ch.buff(ZeroDefense.class) == null) Buff.affect(ch, ZeroDefense.class, (level() >= 10 ? 2f : 1.5f) * level());
		if (level() >= 6) Buff.affect(ch, Expose.class).add(level() / 2);
	}

	//4 charges: a random improvement for a weapon
	public boolean gild(Hero hero, Weapon weapon){
		if (!isEquipped(hero) || cursed || charge < GILD_COST) return false;
		if (weapon.gilding != null && weapon.gilding.count >= Gilding.MAX){
			GLog.w(Messages.get(this, "gild_max", Gilding.MAX));
			return false;
		}
		GLog.p(Gilding.forge(weapon, level() >= 10));
		GLog.p(Messages.get(this, "gild_success", weapon.name(), weapon.gilding.count, Gilding.MAX));
		charge -= GILD_COST;
		learn(GILD_COST);
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		hero.sprite.operate(hero.pos);
		updateQuickslot();
		hero.spendAndNext(1f);
		return true;
	}

	private void learn(int amount){
		exp += amount;
		if (level() < levelCap && exp >= 5 + 3 * level()){
			exp = 0;
			upgrade();
			GLog.p(Messages.get(this, "levelup"));
		}
	}

	private final WndBag.ItemSelector gilder = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(GoldIronHammer.this, "gild_prompt");
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item instanceof Weapon;
		}

		@Override
		public void onSelect(Item item) {
			if (item instanceof Weapon) gild(Dungeon.hero(), (Weapon) item);
		}
	};

	private final CellSelector.Listener blaster = new CellSelector.Listener() {

		@Override
		public void onSelect(Integer target) {
			if (target == null) return;
			Hero hero = Dungeon.hero();
			Char enemy = Actor.findChar(target);
			int reach = level() >= 10 ? 7 : 4 + (level() >= 4 ? 2 : 0);
			if (Dungeon.level.distance(hero.pos, target) > reach){
				GLog.w(Messages.get(GoldIronHammer.this, "cant_long_distance", reach));
				return;
			}
			if (charge < 1){
				GLog.w(Messages.get(GoldIronHammer.this, "cant_no_charge"));
				return;
			}
			if (!(enemy instanceof Mob) || enemy.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[target]){
				GLog.w(Messages.get(GoldIronHammer.this, "ability_no_target"));
				return;
			}
			QuickSlotButton.target(enemy);
			int base = (level() >= 8 ? 20 : 10) + buffedLvl();
			base = Random.NormalIntRange(base, Math.round(base * (level() >= 8 ? 2.5f : 2f)));
			if (level() >= 10){
				//125% in the middle, 100% next to it, 75% at the rim
				for (Char ch : Actor.chars().toArray(new Char[0])){
					int dist = Dungeon.level.distance(target, ch.pos);
					if (dist > 2 || !(ch instanceof Mob) || ch.alignment != Char.Alignment.ENEMY) continue;
					WandOfBlastWave.BlastWave.blast(ch.pos, 3);
					ch.damage(Math.round(base * (1.25f - 0.25f * dist)), GoldIronHammer.this);
					if (ch.isAlive()) crush(ch);
				}
				Camera.main.shake(0.75f, 1f);
			} else if (level() >= 4){
				for (int i : PathFinder.NEIGHBOURS9){
					Char ch = Actor.findChar(target + i);
					if (ch instanceof Mob && ch.alignment == Char.Alignment.ENEMY){
						WandOfBlastWave.BlastWave.blast(ch.pos, 3);
						ch.damage(ch.pos == target ? base : base / 2, GoldIronHammer.this);
						if (ch.isAlive()) crush(ch);
					}
				}
				Camera.main.shake(0.75f, 1f);
			} else if (level() >= 2){
				crush(enemy);
			} else {
				WandOfBlastWave.BlastWave.blast(target, 3);
				enemy.damage(base, GoldIronHammer.this);
				Camera.main.shake(0.75f, 1f);
			}
			charge--;
			learn(1);
			hero.sprite.turnTo(hero.pos, target);
			hero.sprite.zap(hero.pos);
			updateQuickslot();
			hero.spendAndNext(1f);
		}

		@Override
		public String prompt() {
			return Messages.get(GoldIronHammer.this, "blast");
		}
	};
}

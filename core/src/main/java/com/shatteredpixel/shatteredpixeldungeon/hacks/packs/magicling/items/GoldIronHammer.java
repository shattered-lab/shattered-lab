/*
 * Shattered Lab, content pack "Magic Ling: items".
 * GoldIronHammer: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//a hammer blow at an enemy within reach. At +2 it only exposes the target, at +4 it smashes everything around
//it. Changes from the fork: it has no level-up of its own there, so blows give experience here; and the
//fork's "zero defense" debuff (a hook in the combat code) is Vulnerable instead
public class GoldIronHammer extends Artifact {

	public static final String AC_BLAST = "BLAST";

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
		public boolean act() {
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

	private void expose(Char ch){
		Buff.prolong(ch, Vulnerable.class, 1.5f * Math.max(1, level()));
	}

	private final CellSelector.Listener blaster = new CellSelector.Listener() {

		@Override
		public void onSelect(Integer target) {
			if (target == null) return;
			Hero hero = Dungeon.hero();
			Char enemy = Actor.findChar(target);
			int reach = 4 + (level() >= 4 ? 2 : 0);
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
			int base = Random.NormalIntRange(10 + level(), (10 + level()) * 2);
			if (level() >= 4){
				for (int i : PathFinder.NEIGHBOURS9){
					Char ch = Actor.findChar(target + i);
					if (ch instanceof Mob && ch.alignment == Char.Alignment.ENEMY){
						WandOfBlastWave.BlastWave.blast(ch.pos, 3);
						ch.damage(ch.pos == target ? base : base / 2, GoldIronHammer.this);
						if (ch.isAlive()) expose(ch);
					}
				}
				Camera.main.shake(0.75f, 1f);
			} else if (level() >= 2){
				expose(enemy);
			} else {
				WandOfBlastWave.BlastWave.blast(target, 3);
				enemy.damage(base, GoldIronHammer.this);
				Camera.main.shake(0.75f, 1f);
			}
			charge--;
			exp++;
			if (level() < levelCap && exp >= 5 + 3 * level()){
				exp = 0;
				upgrade();
				GLog.p(Messages.get(GoldIronHammer.this, "levelup"));
			}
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

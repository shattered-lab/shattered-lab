/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/Staff.java; the rank actions and rank window come from the fork's Item and
 * Tierable).
 *
 * A summoning staff: a weapon that is never wielded. SUMMON calls its minion next to the hero for one charge;
 * the charge comes back in chargeTurns (three times slower while a minion of the same kind lives). A staff has
 * three ranks (I, II, III: level 0..2); MinionBalanceTable gives the minion's HP, damage and attunement cost per
 * rank. The minion takes the staff's enchantment and augment. A hero short of the staff's strength, or holding
 * a cursed staff, may fail to summon. COMMAND sends all minions on the floor to a cell (defend it), at an enemy
 * (attack it) or back to the hero (follow).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.HackCheats;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.StationaryMinion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.MinionStats;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Summon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public abstract class Staff extends Weapon {

	public static final String AC_SUMMON    = "SUMMON";
	public static final String AC_COMMAND   = "COMMAND";
	public static final String AC_DOWNGRADE = "DOWNGRADE";
	public static final String AC_TIERINFO  = "TIERINFO";

	//what it summons: a Minion or a StationaryMinion
	public Class<? extends Mob> minionType;
	public Minion.MinionClass minionClass = Minion.MinionClass.MELEE;
	//tank minions draw the enemies' attacks; the hero can have one at a time
	public boolean isTanky = false;
	public int tier = 1;
	public MinionBalanceTable table;
	protected int chargeTurns = 400;

	public int curCharges = 1;
	public float partialCharge = 0f;
	protected Charger charger;

	{
		defaultAction = AC_SUMMON;
		usesTargeting = false;
	}

	//rank 0, 1, 2 = I, II, III
	public int rank(){
		return clampRank(level());
	}

	public static int clampRank(int rank){
		return Math.max(0, Math.min(2, rank));
	}

	public int hp(int rank){
		return table.hp[clampRank(rank)];
	}

	public int minionMin(int rank){
		return table.min[clampRank(rank)];
	}

	public int minionMax(int rank){
		return table.max[clampRank(rank)];
	}

	public float requiredAttunement(int rank){
		return table.att[clampRank(rank)];
	}

	public float requiredAttunement(){
		return requiredAttunement(rank());
	}

	public int getChargeTurns(int rank){
		return chargeTurns;
	}

	//the minion's armor at a rank, after customizeMinion
	public int armor(int rank){
		Mob m = Reflection.newInstance(minionType);
		if (!(m instanceof Summon)) return 0;
		customizeMinion((Summon) m, rank);
		return ((Summon) m).stats().baseDefense;
	}

	//per staff: armor and other rank-dependent traits of its minion
	protected void customizeMinion(Summon minion, int rank){
	}

	@Override
	public int STRReq(int lvl){
		int req = 8 + tier * 2;
		if (masteryPotionBonus) req -= 2;
		return shdStrReq > 0 ? shdStrReq : req; //SHD workshop
	}

	//the first floor where a staff of this tier can lie in the dungeon (pack loot): tiers 1 and 2 anywhere,
	//tier 3 from floor 3, tier 4 from floor 6, tier 5 from floor 11
	public static int minDepth(int tier){
		switch (tier){
			case 3: return 3;
			case 4: return 6;
			case 5: return 11;
			default: return 1;
		}
	}

	//a blow with the staff itself (it is never wielded; these only show on unidentified staffs)
	@Override
	public int min(int lvl){
		return tier + lvl / 2;
	}

	@Override
	public int max(int lvl){
		return 3 * (tier + 1) + (lvl * (tier + 1)) / 2;
	}

	@Override
	public boolean isUpgradable(){
		return level() < 2;
	}

	@Override
	public Item upgrade(){
		if (isUpgradable()) super.upgrade();
		curCharges = 1;
		updateQuickslot();
		return this;
	}

	@Override
	public boolean doEquip(Hero hero){
		return false;
	}

	@Override
	public String name(){
		return super.name() + " " + MinionStats.rankNumeral(rank());
	}

	//the rank is in the name, not a "+1" on the item
	@Override
	public int visiblyUpgraded(){
		return 0;
	}

	@Override
	public int buffedVisiblyUpgraded(){
		return 0;
	}

	@Override
	public boolean collect(Bag container){
		if (super.collect(container)){
			if (container.owner instanceof Hero){
				charge(container.owner);
				identify(false);
				Attunement.affect((Hero) container.owner);
			}
			return true;
		}
		return false;
	}

	public void charge(Char owner){
		if (charger == null) charger = new Charger();
		charger.attachTo(owner);
	}

	@Override
	public void onDetach(){
		stopCharging();
	}

	public void stopCharging(){
		if (charger != null){
			charger.detach();
			charger = null;
		}
	}

	@Override
	public String status(){
		if (!levelKnown) return null;
		return curCharges > 0 ? "100%" : Messages.format("%d%%", (int)(partialCharge * 100));
	}

	@Override
	public ArrayList<String> actions(Hero hero){
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_EQUIP);
		actions.remove(AC_UNEQUIP);
		actions.add(AC_SUMMON);
		if (minionsOnFloor() > 0) actions.add(AC_COMMAND);
		if (trueLevel() > 0) actions.add(AC_DOWNGRADE);
		actions.add(AC_TIERINFO);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action){
		super.execute(hero, action);

		switch (action){
			case AC_SUMMON:
				if (hero.buff(MagicImmune.class) != null){
					GLog.w(Messages.get(Wand.class, "no_magic"));
				} else if (curCharges <= 0){
					GLog.w(Messages.get(Staff.class, "no_charge"));
				} else {
					summonNear(hero);
				}
				break;
			case AC_COMMAND:
				GameScene.selectCell(commander);
				break;
			case AC_DOWNGRADE:
				if (trueLevel() > 0){
					level(trueLevel() - 1);
					Sample.INSTANCE.play(Assets.Sounds.DEGRADE);
					GLog.w(Messages.get(Staff.class, "lower_tier", name()));
					updateQuickslot();
				}
				break;
			case AC_TIERINFO:
				GameScene.show(new WndTierInfo(this));
				break;
		}
	}

	//a free cell next to the hero, or -1
	protected int spawnCell(Hero hero){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8){
			int c = hero.pos + n;
			if (Dungeon.level.passable[c] && !Dungeon.level.avoid[c] && Actor.findChar(c) == null){
				cells.add(c);
			}
		}
		return cells.isEmpty() ? -1 : Random.element(cells);
	}

	protected void summonNear(Hero hero){
		int cell = spawnCell(hero);
		if (cell == -1){
			GLog.i(Messages.get(Staff.class, "no_space"));
			return;
		}
		if (trySummon(hero, cell)) used(hero);
	}

	//attunement and tank checks with their messages
	public boolean canSummon(Hero hero){
		float need = requiredAttunement();
		float free = Attunement.free(hero);
		if (need > free + 0.001f){
			GLog.w(Messages.get(Staff.class, "too_low_attunement",
					Attunement.format(need), Attunement.format(Math.max(0, free)), Attunement.format(Attunement.max(hero))));
			return false;
		}
		if (isTanky){
			for (Mob m : Dungeon.level.mobs){
				if (m instanceof Minion && ((Minion) m).isTanky && m.isAlive()){
					GLog.w(Messages.get(Staff.class, "cant_summon_tank"));
					return false;
				}
			}
		}
		return true;
	}

	//the strength roll: a hero short of the staff's strength (or holding a cursed staff) can fail.
	//Draws a random number only in that case.
	public boolean strengthRoll(Hero hero){
		int strength = 1;
		if (STRReq() > hero.STR()) strength += STRReq() - hero.STR();
		if (cursed) strength *= 4;
		if (strength > 1) cursedKnown = true;
		return strength == 1 || Random.Float() < 1f / (strength * 2);
	}

	//returns whether a charge is spent: a failed strength roll spends it too, as in the fork
	public boolean trySummon(Hero hero, int cell){
		if (!canSummon(hero)) return false;
		if (!strengthRoll(hero)){
			GLog.w(Messages.get(Staff.class, "fizzles"));
			return true;
		}
		Mob minion = makeMinion(rank());
		if (minion == null) return false;
		minion.pos = cell;
		GameScene.add(minion);
		ScrollOfTeleportation.appear(minion, cell);
		Attunement a = hero.buff(Attunement.class);
		if (a == null) a = Attunement.affect(hero);
		a.refresh();
		return true;
	}

	//a minion with this staff's stats at a rank (not placed anywhere)
	public Mob makeMinion(int rank){
		Mob minion = Reflection.newInstance(minionType);
		if (!(minion instanceof Summon)) return null;
		MinionStats s = ((Summon) minion).stats();
		s.minDamage = minionMin(rank);
		s.maxDamage = minionMax(rank);
		s.strength = STRReq();
		s.attunement = requiredAttunement(rank);
		s.lvl = rank;
		s.minionClass = minionClass;
		s.enchantment = MinionStats.copy(enchantment);
		s.augment = augment;
		customizeMinion((Summon) minion, rank);
		minion.HP = minion.HT = hp(rank);
		return minion;
	}

	protected void used(Hero hero){
		curCharges--;
		partialCharge = 0;
		updateQuickslot();
		hero.spendAndNext(Actor.TICK);
	}

	//minions and sentries on the hero's floor
	public static int minionsOnFloor(){
		if (Dungeon.level == null) return 0;
		int n = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if ((m instanceof Minion || m instanceof StationaryMinion) && m.isAlive()) n++;
		}
		return n;
	}

	//COMMAND: every minion on the floor goes to the cell, attacks the enemy there, or follows the hero;
	//sentries can't move, but shoot at the enemy (and drop that order for any other cell).
	//Returns how many summons got the order. Free, like the hero's other orders to allies.
	public static int command(int cell){
		Char ch = Actor.findChar(cell);
		boolean attack = ch != null && ch.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[cell];
		int n = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (!m.isAlive()) continue;
			if (m instanceof Minion){
				((Minion) m).directTocell(cell);
				n++;
			} else if (m instanceof StationaryMinion){
				if (attack) ((StationaryMinion) m).targetChar(ch);
				else ((StationaryMinion) m).clearOrder();
				n++;
			}
		}
		if (n == 0) return 0;
		if (Party.isHero(ch)){
			GLog.i(Messages.get(Staff.class, "command_follow"));
		} else if (attack){
			GLog.i(Messages.get(Staff.class, "command_attack"));
		} else {
			GLog.i(Messages.get(Staff.class, "command_defend"));
		}
		return n;
	}

	protected static CellSelector.Listener commander = new CellSelector.Listener(){
		@Override
		public void onSelect(Integer cell){
			if (cell != null) command(cell);
		}

		@Override
		public String prompt(){
			return Messages.get(Staff.class, "command_prompt");
		}
	};

	@Override
	public Item random(){
		//I: 75%, II: 25%
		level(Random.Int(4) == 0 ? 1 : 0);

		//separate generator, as Weapon.random does
		Random.pushGenerator(Random.Long());
			//30% cursed, 25% enchanted
			float effectRoll = Random.Float();
			if (effectRoll < 0.3f){
				enchant(Enchantment.randomCurse());
				cursed = true;
			} else if (effectRoll >= 0.75f){
				enchant();
			}
		Random.popGenerator();

		return this;
	}

	@Override
	public int value(){
		int price = 30 * tier;
		if (hasGoodEnchant()) price *= 1.5;
		if (cursedKnown && (cursed || hasCurseEnchant())) price /= 2;
		if (levelKnown && rank() > 0) price *= Math.pow(2, rank());
		return Math.max(1, price);
	}

	//rank window: the numbers of one rank
	public String rankInfo(int rank){
		String s = Messages.get(Staff.class, "rank_stats",
				hp(rank), minionMin(rank), minionMax(rank), armor(rank),
				Attunement.format(requiredAttunement(rank)), getChargeTurns(rank));
		String extra = rankExtra(rank);
		if (extra != null && !extra.isEmpty()) s += "\n" + extra;
		return s;
	}

	//per staff: rank-dependent traits beyond the table, one line each
	protected String rankExtra(int rank){
		return "";
	}

	//per staff: what its minion does beyond hitting things
	protected String statsDesc(){
		return "";
	}

	@Override
	public String info(){
		String info = desc();
		int r = rank();

		info += "\n\n" + Messages.get(Staff.class, "stats_known", tier, MinionStats.rankNumeral(r), STRReq(),
				hp(r), augment.damageFactor(minionMin(r)), augment.damageFactor(minionMax(r)),
				augment.damageFactor(armor(r)), Attunement.format(requiredAttunement(r)));
		if (Dungeon.hero() != null && STRReq() > Dungeon.hero().STR()){
			info += " " + Messages.get(Staff.class, "too_heavy");
		}
		if (Dungeon.hero() != null){
			info += "\n\n" + Messages.get(Staff.class, "attunement_now",
					Attunement.format(Attunement.used()), Attunement.format(Attunement.max(Dungeon.hero())));
		}

		String special = statsDesc();
		if (special != null && !special.isEmpty()) info += "\n\n" + special;
		String extra = rankExtra(r);
		if (extra != null && !extra.isEmpty()) info += "\n\n" + extra;

		info += "\n\n" + Messages.get(Staff.class, "class", Messages.get(Minion.class, "class_" + minionClass.name().toLowerCase()));
		info += " " + Messages.get(Staff.class, slowedByLivingMinion() ? "recharge" : "recharge_plain", getChargeTurns(r));
		info += " " + Messages.get(Staff.class, "found_from", minDepth(tier));
		if (isTanky) info += "\n\n" + Messages.get(Staff.class, "tanky");

		switch (augment){
			case SPEED:
				info += "\n\n" + Messages.get(Staff.class, "faster");
				break;
			case DAMAGE:
				info += "\n\n" + Messages.get(Staff.class, "stronger");
				break;
			case NONE:
		}

		if (enchantment != null && (cursedKnown || !enchantment.curse())){
			info += "\n\n" + Messages.get(Staff.class, "enchanted", enchantment.name());
			info += " " + enchantment.desc();
		}

		if (cursedKnown && cursed){
			info += "\n\n" + Messages.get(Staff.class, "cursed");
		} else if (!isIdentified() && cursedKnown){
			info += "\n\n" + Messages.get(Weapon.class, "not_cursed");
		}

		return info;
	}

	public class Charger extends Buff {

		private static final float CHARGE_BUFF_BONUS = 0.1f;
		//nobody is the fork's Conjurer here: every hero recharges at its other classes' rate
		private static final float RATE = 0.9f;

		@Override
		public boolean act(){
			if (HackCheats.infCharges(target)){
				if (curCharges < 1) updateQuickslot();
				curCharges = 1;
				partialCharge = 0;
			}

			if (curCharges < 1) recharge();

			while (partialCharge >= 1 && curCharges < 1){
				partialCharge--;
				curCharges++;
			}
			if (curCharges >= 1){
				curCharges = 1;
				partialCharge = 0;
			}

			spend(TICK);
			return true;
		}

		private void recharge(){
			float mod = 1f;
			//three times slower while a minion of this kind lives (chickens excepted, in Chicken's staff)
			if (slowedByLivingMinion()){
				for (Mob mob : Dungeon.level.mobs){
					if (mob.getClass() == minionType && mob.isAlive()){
						mod = 0.33f;
						break;
					}
				}
			}

			LockedFloor lock = target.buff(LockedFloor.class);
			if (lock == null || lock.regenOn()){
				partialCharge += (1f / getChargeTurns(rank())) * RATE * mod;
			}

			for (Recharging bonus : target.buffs(Recharging.class)){
				if (bonus != null && bonus.remainder() > 0f){
					partialCharge += CHARGE_BUFF_BONUS * bonus.remainder();
				}
			}
			updateQuickslot();
		}

		public Staff staff(){
			return Staff.this;
		}
	}

	protected boolean slowedByLivingMinion(){
		return true;
	}

	public void gainCharge(float amount){
		partialCharge += amount;
		while (partialCharge >= 1f && curCharges < 1){
			curCharges++;
			partialCharge--;
		}
		if (curCharges >= 1) partialCharge = 0;
		updateQuickslot();
	}

	private static final String CUR_CHARGES    = "cur_charges";
	private static final String PARTIAL_CHARGE = "partial_charge";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(CUR_CHARGES, curCharges);
		bundle.put(PARTIAL_CHARGE, partialCharge);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		curCharges = bundle.contains(CUR_CHARGES) ? bundle.getInt(CUR_CHARGES) : 1;
		partialCharge = bundle.getFloat(PARTIAL_CHARGE);
	}
}

// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.FireDragon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon.PirahaKing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.Rebel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen.DemonLord;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider.SpiderQueen;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic.BlackMimic;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.EndlessCycles;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class BossRush extends ModRule {

	public static final String ID = "magicling_boss_rush";

	public static final int DIFF_EASY      = 1;
	public static final int DIFF_NORMAL    = 2;
	public static final int DIFF_HARD      = 3;
	public static final int DIFF_NIGHTMARE = 4;

	public static final int START_RUSHGOLD = 16;

	private static final String SETTING_DIFF = "shd_boss_rush_diff";

	private static final String KEY_DIFF = "boss_rush_diff";
	private static final String KEY_GOLD = "boss_rush_gold";
	private static final String KEY_HINT = "boss_rush_hint";
	private static final String KEY_LM   = "boss_rush_lm";

	public static int difficulty = DIFF_NORMAL;
	public static int rushGold = 0;
	public static boolean hintShown = false;
	public static boolean liquidMetalSold = false;

	@Override
	public String id() {
		return ID;
	}

	@Override
	public String[] conflicts() {
		return new String[]{AltBosses.ID, EndlessCycles.ID, "toocruel_boss_rush", "toocruel_prison_express"};
	}

	public static boolean active() {
		return ModRules.on(ID);
	}

	public static int difficulty() {
		return Math.max(DIFF_EASY, Math.min(DIFF_NIGHTMARE, difficulty));
	}

	public static int chosenDifficulty() {
		int d = SPDSettings.getInt(SETTING_DIFF, DIFF_NORMAL);
		return Math.max(DIFF_EASY, Math.min(DIFF_NIGHTMARE, d));
	}

	public static void chooseDifficulty(int diff) {
		int clamped = Math.max(DIFF_EASY, Math.min(DIFF_NIGHTMARE, diff));
		SPDSettings.put(SETTING_DIFF, clamped);
	}

	public static String difficultyName(int diff) {
		int clamped = Math.max(DIFF_EASY, Math.min(DIFF_NIGHTMARE, diff));
		return Messages.get(BossRush.class, "diff_" + clamped);
	}

	public static void showDifficultyPicker(final Runnable onDone) {
		ShatteredPixelDungeon.scene().addToFront(new WndOptions(
				Icons.get(Icons.SKULL),
				Messages.get(BossRush.class, "diff_title"),
				Messages.get(BossRush.class, "diff_prompt"),
				Messages.get(BossRush.class, "diff_opt_1"),
				Messages.get(BossRush.class, "diff_opt_2"),
				Messages.get(BossRush.class, "diff_opt_3"),
				Messages.get(BossRush.class, "diff_opt_4")
		) {
			@Override
			protected void onSelect(int index) {
				if (index >= 0 && index <= 3) {
					chooseDifficulty(index + 1);
					if (onDone != null) onDone.run();
				}
			}
		});
	}

	public static void startRun() {
		//fork GameRules.BossRush(): the run starts with no gold and 16 coupons
		Dungeon.gold = 0;
		difficulty = chosenDifficulty();
		rushGold = START_RUSHGOLD;
		hintShown = false;
		liquidMetalSold = false;
	}

	@Override
	public void store(Bundle bundle) {
		bundle.put(KEY_DIFF, difficulty());
		bundle.put(KEY_GOLD, rushGold);
		bundle.put(KEY_HINT, hintShown);
		bundle.put(KEY_LM, liquidMetalSold);
	}

	@Override
	public void restore(Bundle bundle) {
		difficulty = bundle.contains(KEY_DIFF)
				? Math.max(DIFF_EASY, Math.min(DIFF_NIGHTMARE, bundle.getInt(KEY_DIFF)))
				: DIFF_NORMAL;
		rushGold = bundle.contains(KEY_GOLD) ? bundle.getInt(KEY_GOLD) : 0;
		hintShown = bundle.getBoolean(KEY_HINT);
		liquidMetalSold = bundle.getBoolean(KEY_LM);
	}

	// ---------------------------------------------------------- Floor table (1..25, 26 is vanilla LastLevel)

	public static boolean isSupplyDepth(int depth) {
		switch (depth) {
			case 2: case 4: case 6:
			case 9: case 12:
			case 16: case 19:
			case 22:
				return true;
			case 14:
				//Fork LevelRules.java:80: the SkyGoo floor becomes a supply floor on Easy
				return difficulty() < DIFF_NORMAL;
			default:
				return false;
		}
	}

	public static boolean isBossDepth(int depth) {
		return depth >= 1 && depth <= 25 && !isSupplyDepth(depth);
	}

	//a floor of the rush itself: the rule is on and the hero is on floors 1 to 25 of the main dungeon.
	//Rush stats, rolls and drops apply only here, never in the branches behind the Library gates.
	public static boolean rushFloor() {
		return ModRules.on(ID) && Dungeon.branch == 0 && Dungeon.depth >= 1 && Dungeon.depth <= 25;
	}

	//The fork's rush is 42 floors long and ours is 25, so every formula of the fork that scales with the depth
	//uses the fork floor that holds the same boss or supply tier.
	private static final int[] FORK_DEPTH = {
			0,
			3,  8,  4,  8,  5,     // 1 Goo, 2 supply T1, 3 Spider Queen, 4 supply T1, 5 Qliphoth
			10, 7,  9,  12, 11,    // 6 supply T1, 7 Crivus, 8 Tengu, 9 supply T2, 10 FireDragon
			12, 14, 13, 15, 21,    // 11 Goo, 12 supply T2, 13 King of Mimicry, 14 SkyGoo, 15 PirahaKing
			20, 23, 29, 20, 33,    // 16 supply T2+, 17 DM-300, 18 DM-720, 19 supply T2+, 20 Dwarf King
			35, 30, 37, 38, 39     // 21 Demon Lord, 22 supply T3+, 23 Black Mimic, 24 Rebel, 25 Yog-Dzewa
	};

	public static int forkDepth(int depth) {
		if (depth >= 1 && depth < FORK_DEPTH.length) return FORK_DEPTH[depth];
		return depth;
	}

	public static int forkDepth() {
		return forkDepth(Dungeon.depth);
	}

	//Single vanilla hook: Dungeon.bossLevel(int depth)
	//Must draw no Random and return vanilla when the rule is off or off branch 0.
	public static boolean bossLevel(int depth, boolean vanilla) {
		if (!ModRules.on(ID) || Dungeon.branch != 0) return vanilla;
		return isBossDepth(depth);
	}

	//Called from AltBosses.pick (Dungeon.newLevel, branch 0). The fork order is kept: Goo 3, Qliphoth 5,
	//Crivus 7, Tengu 9, FireDragon 11, King of Mimicry 13, SkyGoo 15, PirahaKing 21, DM-300 23, DM-720 29, Yog 39.
	public static Level pick(int depth, Level vanilla) {
		if (!ModRules.on(ID)) return vanilla;
		switch (depth) {
			case 1:  return new SewerBossLevel();          //Goo (fork 3)
			case 2:  return new RushSupplyLevel();         //supply T1
			case 3:  return new RushQueenLevel();          //Spider Queen
			case 4:  return new RushSupplyLevel();         //supply T1
			case 5:  return new ForestPoisonBossLevel();   //Qliphoth (fork 5)
			case 6:  return new RushSupplyLevel();         //supply T1
			case 7:  return new ForestHardBossLevel();     //Crivus Star Fruits (fork 7)
			case 8:  return new PrisonBossLevel();         //Tengu (fork 9)
			case 9:  return new RushSupplyLevel();         //supply T2
			case 10: return new RushDragonLevel();         //FireDragon (fork 11)
			case 11: return new SewerBossLevel();          //Goo
			case 12: return new RushSupplyLevel();         //supply T2
			case 13: return new ColdChestBossLevel();      //King of Mimicry (fork 13)
			case 14: return difficulty() >= DIFF_NORMAL    //SkyGoo (fork 15; supply on Easy)
					? new SkyGooBossLevel() : new RushSupplyLevel();
			case 15: return new RushFestivalLevel();       //PirahaKing (fork 21)
			case 16: return new RushSupplyLevel();         //supply T2+
			case 17: return new CavesBossLevel();          //DM-300 (fork 23)
			case 18: return new CaveTwoBossLevel();        //DM-720 (fork 29)
			case 19: return new RushSupplyLevel();         //supply T2+
			case 20: return new CityBossLevel();           //Dwarf King (fork 33 slot)
			case 21: return new RushIceLevel();            //Demon Lord (fork 35 slot)
			case 22: return new RushSupplyLevel();         //supply T3+
			case 23: return new RushMimicLevel();          //Black Mimic (late superboss slot)
			case 24: return new RushLabLevel();            //Rebel
			case 25: return new HallsBossLevel();          //Yog-Dzewa (fork 39)
			default: return vanilla;                       //26 = vanilla LastLevel, >26 = DeadEndLevel
		}
	}

	// ---------------------------------------------------------- Which bosses count as the fork's Boss class

	//Bosses that extend the fork's Boss class: they drop KingGold (Boss.die) and are immune to Terror on Nightmare
	//(the Boss initializer). Goo, Yog's fists and DM-720 are plain mobs in the fork and get neither. Spider Queen,
	//Demon Lord, the Black Mimic and the Rebel have no fork class: they stand in a fork boss slot and count as Boss.
	public static boolean forkBoss(Mob m) {
		if (m == null) return false;
		if (m instanceof BlackMimic) return !((BlackMimic) m).isCopy;
		return m instanceof Tengu || m instanceof DM300 || m instanceof DwarfKing || m instanceof YogDzewa
				|| m instanceof Qliphoth || m instanceof CrivusStarFruits
				|| m instanceof FireDragon || m instanceof DiamondKnight || m instanceof SkyGoo
				|| m instanceof PirahaKing || m instanceof MoloHR
				|| m instanceof SpiderQueen || m instanceof DemonLord || m instanceof Rebel;
	}

	//Bosses that roll champion buffs when they notice the hero (fork Boss.notice, or CrivusStarFruits.notice).
	//DM300 and YogDzewa override notice() without calling super in the fork, so they never roll.
	public static boolean rollsOnNotice(Mob m) {
		return forkBoss(m) && !(m instanceof DM300) && !(m instanceof YogDzewa);
	}

	//Bosses whose rush death calls the fork's Mob.GetBossLoot
	public static boolean dropsBossLoot(Mob m) {
		return m instanceof Qliphoth || m instanceof CrivusStarFruits || m instanceof FireDragon;
	}

	// ---------------------------------------------------------- Rush hooks (piggybacking on existing mod hooks)

	public static void onLevelSwitch(Level level) {
		if (!active() || Dungeon.hero() == null) return;
		if (difficulty() == DIFF_EASY && Dungeon.hero().buff(RushBuffs.BlessBossRushLow.class) == null) {
			Buff.affect(Dungeon.hero(), RushBuffs.BlessBossRushLow.class);
		}
		if (!hintShown && Dungeon.branch == 0 && Dungeon.depth == 1) {
			hintShown = true;
			GLog.i(Messages.get(BossRush.class, "hint", difficultyName(difficulty()), rushGold));
		}
		markBosses(level);
	}

	public static void onHeroAct(Hero hero) {
		if (!active() || hero == null) return;
		if (difficulty() == DIFF_EASY && hero.buff(RushBuffs.BlessBossRushLow.class) == null) {
			Buff.affect(hero, RushBuffs.BlessBossRushLow.class);
		}
		markBosses(Dungeon.level);
	}

	//gives every rush boss its marker (Nightmare Terror immunity) and rolls the champion buffs of the bosses
	//that have noticed the hero, once each
	public static void markBosses(Level level) {
		if (!rushFloor() || level == null || level.mobs == null || level != Dungeon.level) return;
		for (Mob m : level.mobs.toArray(new Mob[0])) {
			if (!m.isAlive() || !forkBoss(m)) continue;
			RushBuffs.RushBoosted mark = m.buff(RushBuffs.RushBoosted.class);
			if (mark == null) {
				mark = Buff.affect(m, RushBuffs.RushBoosted.class);
				mark.terrorImmune = difficulty() >= DIFF_NIGHTMARE;
			}
			if (!mark.rolled && m.state == m.HUNTING && rollsOnNotice(m)) {
				mark.rolled = true;
				if (difficulty() >= DIFF_HARD) {
					rollEX(m);
					rollCS(m);
				} else if (difficulty() == DIFF_NORMAL) {
					rollCS(m);
				}
			}
		}
	}

	//Fork Boss.RollCS(): Blazing, Projecting, Blessed, Halo
	private static void rollCS(Mob m) {
		Class<? extends ChampionEnemy> cls;
		switch (Random.Int(4)) {
			case 0: default: cls = ChampionEnemy.Blazing.class; break;
			case 1:          cls = ChampionEnemy.Projecting.class; break;
			case 2:          cls = ChampionEnemy.Blessed.class; break;
			case 3:          cls = RushBuffs.Halo.class; break;
		}
		Buff.affect(m, cls);
	}

	//Fork Boss.RollEX(): 5% Sider, else an even split of Middle, LongSider and Big
	private static void rollEX(Mob m) {
		Class<? extends ChampionEnemy> cls;
		if (Random.Float() < 0.05f) {
			cls = RushBuffs.Sider.class;
		} else {
			switch (Random.Int(3)) {
				case 0: default: cls = RushBuffs.Middle.class; break;
				case 1:          cls = RushBuffs.LongSider.class; break;
				case 2:          cls = RushBuffs.Big.class; break;
			}
		}
		Buff.affect(m, cls);
	}

	//Fork Boss.die() KingGold drop, and Mob.GetBossLoot(pos) for the bosses that call it in rush
	public static void onMobDie(Mob mob) {
		if (!rushFloor() || mob == null || Dungeon.level == null) return;
		if (!forkBoss(mob)) return;

		int fd = forkDepth();
		dropSafely(new KingGold(Random.NormalIntRange(3 + fd / 5, 5 + fd / 5)), mob.pos);

		if (dropsBossLoot(mob) && !(mob instanceof FireDragon)) {
			bossLoot(mob.pos);
		}
	}

	//Fork Mob.GetBossLoot(pos): 2 to 4 random items around the boss
	public static void bossLoot(int pos) {
		if (Dungeon.level == null) return;
		int flakes = Random.chances(new float[]{0, 0, 6, 3, 1});
		for (int i = 0; i < flakes; i++) {
			int dropPos = pos;
			int attempts = 0;
			while (attempts < 20) {
				int tryPos = pos + PathFinder.NEIGHBOURS8[Random.Int(8)];
				if (Dungeon.level.insideMap(tryPos) && Dungeon.level.passable[tryPos] && Actor.findChar(tryPos) == null) {
					dropPos = tryPos;
					break;
				}
				attempts++;
			}
			if (attempts >= 20 && Dungeon.hero() != null) {
				dropPos = Dungeon.hero().pos;
			}
			Item loot;
			switch (Random.Int(5)) {
				case 0:  loot = Generator.random(Generator.Category.POTION); break;
				case 1:  loot = Generator.randomMissile(); break;
				case 2:  loot = Generator.randomArmor(); break;
				case 3:  loot = Generator.randomWeapon(); break;
				default: loot = Generator.random(Generator.Category.RING); break;
			}
			dropSafely(loot, dropPos);
		}
	}

	private static void dropSafely(Item item, int pos) {
		if (Dungeon.level == null || item == null) return;
		int cell = pos;
		if (!Dungeon.level.insideMap(cell) || Dungeon.level.pit[cell] || Dungeon.level.solid[cell]) {
			cell = Dungeon.hero() != null && Dungeon.level.insideMap(Dungeon.hero().pos)
					? Dungeon.hero().pos : Dungeon.level.entrance();
		}
		if (!Dungeon.level.insideMap(cell)) return;
		Heap h = Dungeon.level.drop(item, cell);
		if (h != null && h.sprite != null) h.sprite.drop();
	}

	//Fork Gold.doPickUp: in rush a pickup of 50 gold or more becomes quantity/50 coupons, the rest is lost.
	//Called by a //SHD line in Gold.doPickUp; returns false (vanilla pickup) everywhere else.
	public static boolean pickUpGold(Gold gold, Hero hero, int pos) {
		if (!rushFloor() || gold.quantity() < 50) return false;
		int coupons = gold.quantity() / 50;
		rushGold += coupons;
		GameScene.pickUp(gold, pos);
		hero.spendAndNext(gold.pickupDelay());
		if (hero.sprite != null) {
			hero.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(BossRush.class, "gold_ling", coupons));
		}
		Sample.INSTANCE.play(Assets.Sounds.GOLD, 1, 1, Random.Float(0.9f, 1.1f));
		return true;
	}

	//Fork Item.RushValue()
	public static int rushValue(Item item) {
		if (item == null) return 1;
		return Math.max(1, (item.quantity() + item.level()) + forkDepth() / 10);
	}
}

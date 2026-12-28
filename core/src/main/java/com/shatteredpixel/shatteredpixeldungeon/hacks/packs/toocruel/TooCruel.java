// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The hub every Too Cruel hook in vanilla code calls (the fork's hooks/*.kt and its edits of vanilla files).
// Each method gives the vanilla value at once and draws no Random when no Too Cruel rule is on in the run.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SuperNovaTracker;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blobs.PatronSaintsBlob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.BrimstoneNeutralizer;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.DelayedBeckon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.Exterminating;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.HoldingHeap;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.RacingTheDeath;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.ControlledRandomness;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.FullSceneUpdater;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.Pandemonium;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.RetieredBuff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level.ApproachingInfinity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.CasualApproach;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.CrystalShield;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.GrassIgniter;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.HydraBuff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.Resizing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.TargetedResistance;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.GoldenBody;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.Insomnia;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.Intoxication;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.InvisibleResting;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.PerfectInformation;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.PermaBlind;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.SteelBody;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.thoughtless.Thoughtless;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcLevels;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SaltCube;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Delayer;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.TrainingDummy;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.BlackjackShopLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.BlackjackTracker;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.TokenPurse;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.WndBlackjackBuy;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.Arrowhead;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.BlessingWorthyBuff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.BloodbagBleeding;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.BossRush;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.ForcedPacifismBuff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.PrisonExpress;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.ProtectedGoodsTracker;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.RevengeFury;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.RevengeRage;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.SafetyBuffer;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.SimplifiedProgressionBuff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.TcApplied;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.TcBuffs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.TemporalWound;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.UninspiredToLearnBuff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level.TcLevelGen;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcChars;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcItems;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.RatSkull;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class TooCruel {

	private TooCruel(){}

	//which modifiers the current run has (by Tc ordinal); hooks in hot paths test this, not ModRules
	public static final boolean[] on = new boolean[Tc.COUNT];
	public static boolean any = false;

	//rebuilt when a run starts or is loaded (ModRules)
	public static synchronized void refresh(){
		Arrays.fill(on, false);
		boolean a = false;
		for (String id : ModRules.active()){
			Tc t = Tc.byRuleId(id);
			if (t != null && t.ported() && !t.vanilla()){
				on[t.ordinal()] = true;
				a = true;
			}
		}
		any = a;
		Thoughtless.reset();
		//CROOKED_DIE: the engine's normal rolls give their max (the Library turns it off again, onLevelSwitch)
		Random.crooked_die = a && on[Tc.CROOKED_DIE.ordinal()];
	}

	public static boolean any(){
		return any;
	}

	public static boolean on(Tc t){
		return any && on[t.ordinal()];
	}

	//the Library (floor 0 of the main dungeon): no modifier touches it, also while it is being built, and the run's
	//modifiers rest while the hero is there
	public static boolean paused(){
		return Dungeon.level instanceof LibraryLevel || (Dungeon.depth == 0 && Dungeon.branch == 0);
	}

	public static boolean libraryLevel(Level l){
		return l instanceof LibraryLevel;
	}

	//the fork's isLevelBossOrSpecial(): most level modifiers leave these alone
	public static boolean isSpecial(){
		return Dungeon.bossLevel() || Dungeon.depth == 26 || Dungeon.branch != 0;
	}

	// ------------------------------------------------------------------ level generation

	//H1, Level.create: the fork's post-create pipeline
	public static void postCreate(Level level){
		if (!any) return;
		TcLevelGen.postCreate(level);
	}

	//the items Level.create and the rooms add with addItemToSpawn, for Second Try (the fork's Level.guaranteedItems)
	private static Level guaranteedOwner;
	private static final ArrayList<Item> guaranteedItems = new ArrayList<>();

	//H18, Level.addItemToSpawn
	public static void guaranteed(Level level, Item item){
		if (!any || item == null) return;
		if (guaranteedOwner != level){
			guaranteedOwner = level;
			guaranteedItems.clear();
		}
		guaranteedItems.add(item);
	}

	public static List<Item> guaranteedOf(Level level){
		return guaranteedOwner == level ? guaranteedItems : Collections.<Item>emptyList();
	}

	public static void clearGuaranteed(){
		guaranteedOwner = null;
		guaranteedItems.clear();
	}

	// ------------------------------------------------------------------ dungeon flow

	//set while a modifier itself moves the hero (the fork's bypassTransitionLimitations)
	private static boolean bypass = false;
	//set while the Lab's own travel (floor lift, library card) asks Dungeon.interfloorTeleportAllowed
	public static boolean labTravel = false;

	//the fork's Level.transitionNow: takes a transition of the level at once, past the stair rules when forced. False
	//if the level has no such transition (getTransition would give the entrance then) or it can't be taken now.
	public static boolean transitionNow(Level level, LevelTransition.Type type, boolean force){
		LevelTransition t = level.getTransition(type);
		if (t == null || t.type != type) return false;
		if (force) bypass = true;
		try {
			return level.activateTransition(Dungeon.hero(), t);
		} finally {
			bypass = false;
		}
	}

	//H12, Level.activateTransition: the stairs that CRUMBLED_STAIRS, PRISON_EXPRESS and BOSS_RUSH close. Also the
	//stairs from floor 1 up to the Library, until the Amulet is found.
	//THOUGHTLESS asks last, while items that would be destroyed are in the backpack or in sight (not on a locked
	//floor, which the game refuses anyway: the fork asked after that test).
	public static boolean transitionAllowed(Level level, Hero hero, LevelTransition t){
		if (!any || bypass || paused()) return true;
		//EXTERMINATION first, as in the fork; the stairs up to the Library are a trip there, as with the Library card
		if (on[Tc.EXTERMINATION.ordinal()] && !libraryStairs(t) && !Exterminating.exterminationDone(level)) return false;
		if (!stairsOpen(t)) return false;
		if (on[Tc.THOUGHTLESS.ordinal()] && !level.locked) return Thoughtless.confirm(hero);
		return true;
	}

	private static boolean libraryStairs(LevelTransition t){
		return t.type == LevelTransition.Type.SURFACE && Dungeon.branch == 0 && Dungeon.depth == 1 && !Statistics.amuletObtained;
	}

	//H25, Chasm.heroFall: EXTERMINATION, a fall from a sealed floor lands somewhere else on it
	public static boolean heroFall(Hero hero){
		if (!any || !on[Tc.EXTERMINATION.ordinal()] || paused() || hero == null || Dungeon.level == null) return false;
		if (!Exterminating.exterminationDone(Dungeon.level) && hero.isAlive()){
			Exterminating.fallIntoPit(hero);
			return true;
		}
		return false;
	}

	private static boolean stairsOpen(LevelTransition t){
		boolean crumbling = on[Tc.CRUMBLED_STAIRS.ordinal()];
		boolean prison = on[Tc.PRISON_EXPRESS.ordinal()];
		boolean rush = on[Tc.BOSS_RUSH.ordinal()];
		if (!crumbling && !prison && !rush) return true;
		if (Statistics.amuletObtained){
			if (crumbling && t.destDepth >= Dungeon.depth){
				message(Messages.get(Tc.class, "crumbled_stairs_no_distractions"));
				return false;
			}
		} else {
			boolean up = t.type == LevelTransition.Type.REGULAR_ENTRANCE;
			boolean toLibrary = t.type == LevelTransition.Type.SURFACE && Dungeon.branch == 0;
			if ((up && (crumbling || (prison && Dungeon.depth <= 6) || (rush && Dungeon.depth % 5 == 0)))
					|| toLibrary){
				message(Messages.get(Hero.class, "leave"));
				return false;
			}
		}
		return true;
	}

	private static void message(final String text){
		if (Game.scene() instanceof GameScene) Game.runOnRenderThread(() -> GameScene.show(new WndMessage(text)));
	}

	//H11b, Dungeon.interfloorTeleportAllowed: CRUMBLED_STAIRS bars the game's teleports between floors. The Lab's own
	//travel stays allowed.
	public static boolean noTeleport(){
		return any && on[Tc.CRUMBLED_STAIRS.ordinal()] && !labTravel && !paused();
	}

	// ------------------------------------------------------------------ the run starts

	//HackStart.onNewHero (the end of HeroClass.initHero), before the Lab's own gear: CURSED curses the starting gear,
	//and the hero gets the buffs of the run. The fork added the buffs in Hero.live(), which the vault (and leaving
	//it) calls again: Prison Express then landed in the vault, crippling the hero, and Boss Rush started again.
	public static void initHero(Hero hero){
		if (!any) return;
		//the fork's initHeroHook order: the ankh comes before Cursed
		if (on[Tc.SECOND_CHANCE.ordinal()]){
			Ankh ankh = new Ankh();
			ankh.bless();
			ankh.collect(hero.belongings.backpack);
		}
		if (on[Tc.CURSED.ordinal()]){
			for (Item item : hero.belongings) TcItems.curseIfAllowed(item, true);
		}
		if (on[Tc.PRISON_EXPRESS.ordinal()]) Buff.affect(hero, PrisonExpress.class);
		if (on[Tc.BOSS_RUSH.ordinal()]) Buff.affect(hero, BossRush.class);
		if (on[Tc.BLACKJACK.ordinal()]){
			if (hero == Party.keeper() || Party.keeper() == null) Buff.affect(hero, BlackjackTracker.class);
			Buff.affect(hero, TokenPurse.class);
		}
		//the fork's heroLiveHook order
		if (on[Tc.RACING_THE_DEATH.ordinal()]) Buff.affect(hero, RacingTheDeath.class);
		if (on[Tc.THUNDERSTRUCK.ordinal()]) Buff.affect(hero, Arrowhead.class).set(9001);
		if (on[Tc.SAFETY_BUFFER.ordinal()]) Buff.affect(hero, SafetyBuffer.class);
		if (on[Tc.UNINSPIRED_TO_LEARN.ordinal()]) Buff.affect(hero, UninspiredToLearnBuff.class);
		if (on[Tc.SIMPLIFIED_PROGRESSION.ordinal()]) Buff.affect(hero, SimplifiedProgressionBuff.class);
		if (on[Tc.BLESSING_FOR_THE_WORTHY.ordinal()]) Buff.affect(hero, BlessingWorthyBuff.class);
		if (on[Tc.BLINDNESS.ordinal()]) Buff.affect(hero, PermaBlind.class);
		if (on[Tc.TOXIC_WATER.ordinal()]) Buff.affect(hero, Intoxication.ToxicWaterTracker.class);
		if (on[Tc.CERTAINTY_OF_STEEL.ordinal()]){
			if (on[Tc.GOLDEN_COLOSSUS.ordinal()]) Buff.affect(hero, GoldenBody.class);
			else Buff.affect(hero, SteelBody.class);
		}
		if (on[Tc.RETIERED.ordinal()]) Buff.affect(hero, RetieredBuff.class);
		if (on[Tc.UNSTABLE_ACCESSORIES.ordinal()]) Buff.affect(hero, ControlledRandomness.class);
		if (on[Tc.PANDEMONIUM.ordinal()]) Buff.affect(hero, Pandemonium.class);
		if (on[Tc.INSOMNIA.ordinal()]) Buff.affect(hero, Insomnia.class);
		if (on[Tc.CASUAL_APPROACH.ordinal()]) Buff.affect(hero, CasualApproach.class);
		if (on[Tc.LET_THEM_REST.ordinal()]) Buff.affect(hero, InvisibleResting.class);
		if (on[Tc.PERFECT_INFORMATION.ordinal()]) Buff.affect(hero, PerfectInformation.class).pushBackInTime();
		if (on[Tc.DOMAIN_OF_HELL.ordinal()]){
			Buff.affect(hero, BrimstoneNeutralizer.class);
			Buff.affect(hero, GrassIgniter.class);
		}
	}

	//HackCheats.onLevelSwitch (Dungeon.switchLevel): the hero buffs that act on arriving (Simplified Progression)
	//CROOKED_DIE rests in the Library
	public static void onLevelSwitch(Level level){
		Random.crooked_die = any && on[Tc.CROOKED_DIE.ordinal()] && !paused();
		if (!any || Dungeon.hero() == null || paused()) return;
		Party.forEach(h -> {
			for (Buff b : h.buffs()){
				if (b instanceof TcBuffs.SwitchLevel) ((TcBuffs.SwitchLevel) b).onSwitchLevel();
			}
		});
	}

	//H56, GameScene.bossSlain: the hero buffs that wait for bosses act, Protected Goods pays out, the Blackjack keeper comes
	public static void bossSlain(){
		if (!any || Dungeon.hero() == null || paused()) return; //a boss summoned in the Library gives no Too Cruel reward at all (the fork has no Library)
		//Uninspired to Learn, Blessing for the Worthy
		if (!paused()){
			Party.forEach(h -> {
				for (Buff b : h.buffs()){
					if (b instanceof TcBuffs.OnBossSlain) ((TcBuffs.OnBossSlain) b).onBossSlain();
				}
			});
		}
		ProtectedGoodsTracker p = Party.keeper().buff(ProtectedGoodsTracker.class);
		if (p != null){
			p.onBossSlain();
		} else if (on[Tc.BLACKJACK.ordinal()]){
			BlackjackTracker t = Party.keeper().buff(BlackjackTracker.class);
			if (t != null && t.hasPending()) t.summonKeeper(new ArrayList<Item>());
		}
	}

	//H2, H3: RegularLevel.mobLimit and the 8 mobs of floor 1 (HORDE, SKELETON_CREW, ABANDONED_SHIP)
	public static int mobCount(int vanilla){
		if (!any) return vanilla;
		float mult = 1f;
		if (on[Tc.HORDE.ordinal()]) mult *= 2f;
		if (on[Tc.SKELETON_CREW.ordinal()]) mult *= 0.5f;
		if (on[Tc.ABANDONED_SHIP.ordinal()]) mult *= 0f;
		return (int) (vanilla * mult);
	}

	//H4, RegularPainter.setWater (DROUGHT, SLIDING)
	public static float waterFill(float fill){
		if (!any) return fill;
		if (on[Tc.DROUGHT.ordinal()]) fill *= 0.5f;
		if (on[Tc.SLIDING.ordinal()]) fill *= 1.5f;
		return fill;
	}

	//H5, RegularPainter.setGrass (DROUGHT)
	public static float grassFill(float fill){
		if (!any) return fill;
		if (on[Tc.DROUGHT.ordinal()]) fill *= 0.5f;
		return fill;
	}

	//H6, RegularPainter.setTraps (EXTREME_CAUTION)
	public static int trapCount(int num){
		if (!any) return num;
		float mult = 1f;
		if (on[Tc.EXTREME_CAUTION.ordinal()]) mult *= 4f;
		return Math.round(num * mult);
	}

	// ------------------------------------------------------------------ spawning

	//H7, MobSpawner.getMobRotation (INVASION, GREAT_MIGRATION); branch levels keep their own monsters
	public static int rotationDepth(int depth){
		if (!any || !on[Tc.INVASION.ordinal()] || Dungeon.branch != 0) return depth;
		if (on[Tc.GREAT_MIGRATION.ordinal()] && depth != 1){
			depth += 5;
			if (depth > 26) depth = 26;
		} else {
			if (depth == 2) depth = 3;
			else if (depth != 1 && depth < 25) depth += 2;
		}
		return depth;
	}

	//H8, MobSpawner.act: INFERTILITY switches respawning off
	public static boolean noRespawn(){
		return any && on[Tc.INFERTILITY.ordinal()] && !paused();
	}

	//H8, MobSpawner.act: FRACTAL_HIVE has no mob cap
	public static boolean noMobCap(){
		return any && on[Tc.FRACTAL_HIVE.ordinal()] && !paused();
	}

	//H9, Level.respawnCooldown (REPOPULATION, RESURRECTION, FRACTAL_HIVE)
	public static float respawnCooldown(Level level, float cooldown){
		if (!any || paused()) return cooldown;
		if (on[Tc.RESURRECTION.ordinal()]){
			return 1f;
		} else if (on[Tc.REPOPULATION.ordinal()]){
			cooldown *= repopulationFactor(level.mobCount(), level.mobLimit());
			if (on[Tc.FRACTAL_HIVE.ordinal()]){
				cooldown = Math.min(cooldown, TIME_TO_RESPAWN / 2f);
			}
		}
		return cooldown;
	}

	//Level.TIME_TO_RESPAWN (protected there)
	private static final float TIME_TO_RESPAWN = 50;

	//the fork's gate(0, 1.1 x count/limit - 0.1, 1); a level with no mob limit (floor 1, Abandoned Ship) counts as
	//full instead of giving NaN, which stopped the fork's spawner for good
	public static float repopulationFactor(int count, int limit){
		if (limit <= 0) return 1f;
		return GameMath.gate(0f, 1.1f * count / limit - 0.1f, 1f);
	}

	//H31a, H31b, ChampionEnemy.rollForChampion: COLOSSEUM, every enemy that can be a champion is one
	public static boolean colosseum(){
		return any && on[Tc.COLOSSEUM.ordinal()] && !paused();
	}

	//H11, RatSkull.exoticChanceMultiplier: MUTAGEN 12.5 (a quarter of the regular monsters), EVOLUTION all of them
	public static float ratSkull(float vanilla){
		if (!any || paused()) return vanilla;
		if (on[Tc.EVOLUTION.ordinal()]) return 1e6f;
		if (on[Tc.MUTAGEN.ordinal()]) return 50f / 4f;
		return vanilla;
	}

	//H10, Dungeon.scalingDepth: DEEPER_DANGER
	public static int depthBonus(){
		if (!any || paused()) return 0;
		return on[Tc.DEEPER_DANGER.ordinal()] ? 10 : 0;
	}

	// ------------------------------------------------------------------ hero

	//H54, Hero.earnExp: the hero buffs that change experience (Uninspired to Learn, Simplified Progression), then
	//SKELETON_CREW doubles it; the change is shown over the hero as in the fork
	public static int earnExp(Hero hero, int exp, Class<?> source){
		if (!any || paused()) return exp;
		float f = exp;
		for (Buff b : hero.buffs()){
			if (b instanceof TcBuffs.XpMultiplier) f *= ((TcBuffs.XpMultiplier) b).xpMultiplier(source);
		}
		if (on[Tc.SKELETON_CREW.ordinal()]) f *= 2f;
		int out = (int) f;
		if (source == null || !AscensionChallenge.class.isAssignableFrom(source)){
			int diff = out - exp;
			if (hero.sprite != null && diff != 0){
				hero.sprite.showStatusWithIcon(diff > 0 ? CharSprite.POSITIVE : CharSprite.NEGATIVE,
						Integer.toString(diff), FloatingText.EXPERIENCE);
			}
		}
		return out;
	}

	// ------------------------------------------------------------------ items

	//H76, Challenges.isItemBlocked: EVOLUTION bans the Rat Skull, EXOTIC_GOODS the Exotic Crystals,
	//CERTAINTY_OF_STEEL the Salt Cube, GOLDEN_COLOSSUS the Master Thieves' Armband, COMPLETE_KNOWLEDGE the Shard of
	//Oblivion (Library items are never blocked)
	public static boolean itemBlocked(Item item){
		if (!any || paused()) return false;
		if (on[Tc.EVOLUTION.ordinal()] && item instanceof RatSkull) return true;
		if (on[Tc.CERTAINTY_OF_STEEL.ordinal()] && item instanceof SaltCube) return true;
		if (on[Tc.GOLDEN_COLOSSUS.ordinal()] && item instanceof MasterThievesArmband) return true;
		if (on[Tc.COMPLETE_KNOWLEDGE.ordinal()] && item instanceof ShardOfOblivion) return true;
		return on[Tc.EXOTIC_GOODS.ordinal()] && item instanceof ExoticCrystals;
	}

	//H12x, ExoticCrystals.consumableExoticChance: EXOTIC_GOODS makes every potion and scroll exotic that can be
	public static boolean exoticGoods(){
		return any && on[Tc.EXOTIC_GOODS.ordinal()] && !paused();
	}

	//H61, Item.execute and H62, WndUseItem: CURSE_MAGNET keeps cursed items from being dropped or thrown
	public static boolean actionBanned(Item item, String action){
		if (!any || !on[Tc.CURSE_MAGNET.ordinal()] || item == null || !item.cursed) return false;
		return Item.AC_DROP.equals(action) || Item.AC_THROW.equals(action);
	}

	//Heap.title: in the Blackjack shop the price is in tokens (the fork showed the game's gold price there)
	public static boolean tokenSale(Heap heap){
		return any && heap.size() == 1 && Dungeon.level instanceof BlackjackShopLevel;
	}

	public static String saleTitle(Heap heap){
		Item i = heap.peek();
		return Messages.get(WndBlackjackBuy.class, "for_sale", WndBlackjackBuy.price(i), i.title());
	}

	//H52, Hero.actBuy: in the Blackjack shop, items are bought with tokens
	public static boolean buy(Hero hero, Heap heap){
		if (!any || !(Dungeon.level instanceof BlackjackShopLevel)) return false;
		Game.runOnRenderThread(() -> GameScene.show(new WndBlackjackBuy(heap)));
		return true;
	}

	// ------------------------------------------------------------------ combat (the fork's CharHooks.kt)

	//the fork's sourceIgnored(): the Dwarf King's own damage to himself is left alone
	private static boolean ignored(Object src){
		return src instanceof DwarfKing.KingDamager;
	}

	//H30, Char.attack, after the last damage multiplier: the attacker's buffs multiply the damage, then add flat
	//damage (Revenge Rage, Revenge Fury)
	public static float attackDamage(Char attacker, Char enemy, float dmg){
		if (!any || paused()) return dmg;
		float mult = 1f;
		float bonus = 0f;
		for (Buff b : attacker.buffs()){
			if (b instanceof TcBuffs.AttackAmplification){
				mult *= ((TcBuffs.AttackAmplification) b).attackMultiplier();
				bonus += ((TcBuffs.AttackAmplification) b).flatAttackBonusPostMult();
			}
		}
		return dmg * mult + bonus;
	}

	//H36, Char.damage, after the resistances: the damage the char takes is multiplied by its buffs (Arrowhead, Revenge
	//Fury, Forced Pacifism)
	public static float damageFactor(Char ch, Object src){
		if (!any || paused() || ignored(src)) return 1f;
		float f = 1f;
		for (Buff b : ch.buffs()){
			if (b instanceof TcBuffs.DamageAmplification) f *= ((TcBuffs.DamageAmplification) b).damageMultiplier(src);
		}
		return f;
	}

	//H37, Char.damage, before shields and the warrior's seal: the damage that reaches the char, or -1 when a modifier
	//takes it instead (a crystal layer takes it, Timeless Body delays it, Bloodbag turns it into bleeding)
	public static int beforeShield(Char ch, int dmg, Object src){
		if (!any || paused() || ignored(src)) return dmg;
		//Crystalline Shelter, Crystalline Blood: a layer of the barrier takes the hit
		if (CrystalShield.blockIncomingDamage(ch, dmg)) return -1;
		if (on[Tc.TIMELESS_BODY.ordinal()] && !(src instanceof TemporalWound) && !(src instanceof Viscosity.DeferedDamage)){
			Buff.append(ch, TemporalWound.class).setAndDelay(dmg);
			return -1;
		}
		if (ch instanceof Hero && on[Tc.BLOODBAG.ordinal()] && !(src instanceof Bleeding)){
			Buff.affect(ch, BloodbagBleeding.class).add(Math.max(dmg / 2f, 1f));
			return -1;
		}
		//a monster about to die looks around once more, for Revenge
		if ((on[Tc.REVENGE.ordinal()] || on[Tc.REVENGE_FURY.ordinal()]) && ch instanceof Mob && ch.HP + ch.shielding() <= dmg){
			TcChars.updateFov(ch);
		}
		return dmg;
	}

	//H38, Char.damage, once HP is lowered: Crystalline Blood keeps a dying enemy up; a dead enemy angers the enemies it
	//saw (Revenge, Revenge Fury); Whiplash throws whoever took the damage
	public static void damageTaken(Char ch, int dmg, int shielded, Object src){
		if (!any || paused()) return;
		if (ch instanceof Mob){
			//CRYSTAL_BLOOD: a dying enemy stands up again with five crystal layers, once; not a boss. The fork did it for
			//every monster, the hero's allies too; the rule says enemies.
			if (ch.HP <= 0 && on[Tc.CRYSTAL_BLOOD.ordinal()] && ch.buff(CrystalShield.DeathMarker.class) == null
					&& !ch.properties().contains(Char.Property.BOSS) && ch.alignment != Char.Alignment.ALLY && !(ch instanceof NPC)){
				ch.HP = 1;
				CrystalShield.applyShieldingLayers(ch, 5, Messages.get(CrystalShield.class, "barrier", 5));
				Buff.affect(ch, CrystalShield.DeathMarker.class);
			}
			if (!ch.isAlive() && ch.alignment != Char.Alignment.ALLY){
				boolean fury = on[Tc.REVENGE_FURY.ordinal()];
				boolean rage = on[Tc.REVENGE.ordinal()];
				if ((ch.HP < 0 && rage) || fury){
					boolean[] fov = TcChars.fov(ch, Dungeon.level);
					for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
						if (!fov[mob.pos]) continue;
						if (mob instanceof NPC) continue;
						if (mob == ch) continue;
						if (mob.alignment == Char.Alignment.ALLY) continue;
						if (rage && ch.HP < 0) Buff.affect(mob, RevengeRage.class).add(-ch.HP);
						if (fury) Buff.append(mob, RevengeFury.class, RevengeFury.DURATION);
						if (mob.sprite != null){
							Emitter e = mob.sprite.emitter();
							if (e != null) e.start(Speck.factory(Speck.UP), 0.2f, 3);
						}
					}
				}
			}
		} else if (ch instanceof Hero && on[Tc.PLAGUE.ordinal()] && dmg > 0 && !Intoxication.ignored(src)){
			//PLAGUE: the fork only attached the buff here, at level 0, so it did nothing
			Buff.affect(ch, Intoxication.class).processHit(dmg, src);
		}
		if (on[Tc.WHIPLASH.ordinal()]) TcChars.whiplash(ch, src);

		//the char's buffs that answer to harm (the waiting monsters of In Your Face wake those around them)
		if (dmg > 0){
			for (Buff b : ch.buffs().toArray(new Buff[0])){
				if (b instanceof TcBuffs.OnDamageTaken) ((TcBuffs.OnDamageTaken) b).onDamageTaken(dmg, src);
			}
		}
	}

	//H39, Char.die, in the fork's order: the char's death buffs (Hydra), then for a monster Bombermob and Body Traps,
	//then for an enemy Arrowhead and the saints. The fork also blew up and trapped the hero's allies (mirror images,
	//wards, summons and monsters turned to his side): here what an ally leaves is nothing, as with its other deaths.
	public static void onDeath(Char ch, Object src){
		if (!any) return;
		//what a holder keeps comes out even in the Library: they are items and monsters, not a rule
		if (paused()){
			for (HoldingHeap h : ch.buffs(HoldingHeap.class)) h.onDeathProc();
			return;
		}
		for (Buff b : ch.buffs().toArray(new Buff[0])){
			if (b instanceof TcBuffs.OnDeathEffect) ((TcBuffs.OnDeathEffect) b).onDeathProc();
		}
		if (!(ch instanceof Mob) || ch instanceof NPC || ch.alignment == Char.Alignment.ALLY) return;
		Level level = Dungeon.level;
		if (level == null || ch.pos < 0 || ch.pos >= level.length()) return;
		if (on[Tc.BOMBERMOB.ordinal()]){
			if ((on[Tc.CONSTELLATION.ordinal()] || Random.Float() < 0.01f) && !isSpecial() && Dungeon.hero() != null){
				SuperNovaTracker nova = Buff.append(Dungeon.hero(), SuperNovaTracker.class);
				nova.pos = ch.pos;
				nova.harmsAllies = true;
				GLog.w(Messages.get(CursedWand.class, "supernova"));
			} else {
				TcItems.igniteAt(TcItems.bombermobBomb(), ch.pos);
			}
		}
		if (on[Tc.BODY_TRAPS.ordinal()] && bodyTrapCell(level, ch.pos)){
			TcLevels.placeRevealedTrap(level, ch.pos, Reflection.newInstance(TcLevels.randomTrap(level)));
		}
		if (on[Tc.ARROWHEAD.ordinal()] && Dungeon.hero() != null) Buff.affect(Dungeon.hero(), Arrowhead.class).addStack();
		if (on[Tc.PATRON_SAINTS.ordinal()]){
			GameScene.add(Blob.seed(ch.pos, PatronSaintsBlob.SEED_SOUL, PatronSaintsBlob.class));
			if (on[Tc.PERSISTENT_SAINTS.ordinal()] && Dungeon.hero() != null){
				GameScene.add(Blob.seed(Dungeon.hero().pos, PatronSaintsBlob.SEED_SOUL, PatronSaintsBlob.class));
			}
		}
	}

	// ------------------------------------------------------------------ enemies and environment (batch 5)

	//A Farewell Gift: the fork put the trap wherever the monster died. Not here on stairs, a chasm, a wall (a monster
	//can die in a wall it passes through), a door (it would be gone), a pedestal or a well.
	public static boolean bodyTrapCell(Level level, int pos){
		if (level.getTransition(pos) != null || level.pit[pos] || level.solid[pos]) return false;
		switch (level.map[pos]){
			case Terrain.DOOR: case Terrain.OPEN_DOOR: case Terrain.PEDESTAL: case Terrain.WELL: case Terrain.EMPTY_WELL:
				return false;
			default:
				return true;
		}
	}

	//Char.hit, after the Ferret Tuft: the defender's buffs scale its defense roll (a crystal layer makes it 0, Crowd
	//Diversity's size scales it)
	public static float defRoll(Char attacker, Char defender, float defRoll){
		if (!any || paused()) return defRoll;
		for (Buff b : defender.buffs()){
			if (b instanceof TcBuffs.DefSkillChange) defRoll *= ((TcBuffs.DefSkillChange) b).defRollMultiplier(attacker);
		}
		return defRoll;
	}

	private static boolean drRolling = false;

	//Char.drRoll: the char's buffs add to its damage reduction roll, or scale the whole roll (Crowd Diversity). The
	//fork's way: the roll is made once more for the scale, without this bonus.
	public static int drBonus(Char ch){
		if (!any || drRolling || paused()) return 0;
		int bonus = 0;
		float mult = 1f;
		for (Buff b : ch.buffs()){
			if (b instanceof TcBuffs.DrRoll){
				bonus += ((TcBuffs.DrRoll) b).drRollBonus();
				mult *= ((TcBuffs.DrRoll) b).verySketchyDrMultBonus();
			}
		}
		int baseRoll = 0;
		if (mult != 1f){
			drRolling = true;
			try {
				baseRoll = ch.drRoll();
			} finally {
				drRolling = false;
			}
		}
		return bonus + Math.round(baseRoll * (mult - 1));
	}

	//Char.resist: the char's buffs scale the damage of an effect (Domain of Hell: monsters take a tenth of burning)
	public static float resist(Char ch, Class<?> effect){
		if (!any || paused()) return 1f;
		float r = 1f;
		for (Buff b : ch.buffs()){
			if (b instanceof TcBuffs.Resistance) r *= ((TcBuffs.Resistance) b).resist(effect);
		}
		return r;
	}

	//Trap.disarm: DUPLICATOR shows two more traps of its kind; REPEATER keeps it armed (true: the trap stays)
	public static boolean trapDisarm(Trap trap){
		if (!any || paused() || Dungeon.level == null) return false;
		if (on[Tc.DUPLICATOR.ordinal()]) TcLevels.placeDuplicatorTraps(Dungeon.level, trap.getClass());
		return on[Tc.REPEATER.ordinal()];
	}

	//Fire.evolve: ETERNAL_FLAMES, fire never dies down or spreads
	public static boolean eternalFlames(){
		return any && on[Tc.ETERNAL_FLAMES.ordinal()] && !paused();
	}

	//Bomb.doPickUp, with a lit fuse: BOMBERMOB, the hero can't pick up a lit bomb (true: refused, with a message)
	public static boolean litBombLocked(){
		if (!any || !on[Tc.BOMBERMOB.ordinal()] || paused()) return false;
		GLog.n(Messages.get(Tc.class, "bombermob_fuse"));
		return true;
	}

	//SuperNovaTracker: a Constellation supernova from a monster's death lays elemental bombs, not plain ones
	public static Bomb novaBomb(boolean harmsAllies){
		if (any && on[Tc.CONSTELLATION.ordinal()] && harmsAllies && !paused()) return TcItems.constellationsBomb();
		return new Bomb.ConjuredBomb();
	}

	//monsters that get the run's modifiers: not NPCs (the fork skipped them when they were added, though they got
	//them anyway when they acted), not the Library's training dummies; and only in a run with a modifier that changes
	//monsters (the fork marked every monster, also when there was nothing to give)
	private static boolean modifiable(Mob mob){
		return (on[Tc.ARROWHEAD.ordinal()] || on[Tc.PREPARED_ENEMIES.ordinal()] || on[Tc.FORCED_PACIFISM.ordinal()]
				|| on[Tc.INSOMNIA.ordinal()] || on[Tc.CRYSTAL_SHELTER.ordinal()] || on[Tc.DOMAIN_OF_HELL.ordinal()]
				|| on[Tc.CROWD_DIVERSITY.ordinal()] || on[Tc.HYDRA.ordinal()] || on[Tc.JACK_IN_A_BOX.ordinal()]
				|| (on[Tc.LOFT.ordinal()] && on[Tc.MOLES.ordinal()]))
				&& !(mob instanceof NPC) && !(mob instanceof TrainingDummy);
	}

	//DOMAIN_OF_HELL: the share of burning damage a monster takes. The fork's code gave x0.9, its text says "highly
	//resistant"; the rule here takes it at its word.
	public static final float DOMAIN_OF_HELL_BURNING = 0.1f;

	//the fork's Mob.applyModifiers: once per monster
	private static void applyModifiers(Mob mob){
		if (mob.buff(TcApplied.class) != null) return;
		Buff.affect(mob, TcApplied.class);
		//the buff was refused (a duelist's challenge freezes onlookers): try again when the monster acts
		if (mob.buff(TcApplied.class) == null) return;

		if (on[Tc.ARROWHEAD.ordinal()]) Buff.affect(mob, Arrowhead.MobArrowhead.class);
		if (on[Tc.CRYSTAL_SHELTER.ordinal()]){
			Buff.affect(mob, CrystalShield.class);
			Buff.append(mob, CrystalShield.Layer.class);
		}
		if (on[Tc.PREPARED_ENEMIES.ordinal()] && mob instanceof Snake){
			mob.HP *= 4;
			mob.HT *= 4;
			mob.defenseSkill = 0;
		}
		//LOFT and MOLES: every monster flies
		if (on[Tc.LOFT.ordinal()] && on[Tc.MOLES.ordinal()]) Buff.affect(mob, Levitation.class, 2e9f);
		if (on[Tc.INSOMNIA.ordinal()]) Buff.affect(mob, Insomnia.Speed.class);
		if (on[Tc.DOMAIN_OF_HELL.ordinal()]) Buff.affect(mob, TargetedResistance.class).set(Burning.class, DOMAIN_OF_HELL_BURNING);
		//JACK_IN_A_BOX: mimics wake 2 turns after the hero comes near
		if (on[Tc.JACK_IN_A_BOX.ordinal()] && mob instanceof Mimic) Buff.affect(mob, DelayedBeckon.class);
		if (on[Tc.CROWD_DIVERSITY.ordinal()] && mob.buff(Resizing.class) == null){
			Resizing r = Buff.affect(mob, Resizing.class);
			//bosses and minibosses refuse it
			if (r != null && r.target == mob) r.multiplyRandom();
		}
		if (on[Tc.HYDRA.ordinal()]) Buff.affect(mob, HydraBuff.EnemyTracker.class);
		if (on[Tc.FORCED_PACIFISM.ordinal()]) Buff.affect(mob, ForcedPacifismBuff.class);
	}

	//H42, Mob.onAdd, the first time a monster is added
	public static void mobAdded(Mob mob){
		if (!any || paused() || !modifiable(mob)) return;
		applyModifiers(mob);
	}

	//H43, Mob.act, before the monster's AI state acts: monsters that missed their modifiers get them now. INSOMNIA
	//slows a monster that sees an enemy for 5 turns.
	public static void mobAct(Mob mob, boolean enemyInFOV, boolean justAlerted){
		if (!any || paused() || !modifiable(mob)) return;
		applyModifiers(mob);
		if (enemyInFOV && on[Tc.INSOMNIA.ordinal()]) Buff.prolong(mob, Insomnia.Slowdown.class, Insomnia.Slowdown.DURATION);
	}

	//H47, Mob.damage: CARDINAL_DISABILITY, enemies take no damage unless they stand in the hero's row or column
	public static boolean cardinalImmune(Mob mob){
		if (!any || !on[Tc.CARDINAL_DISABILITY.ordinal()] || paused()) return false;
		if (mob.alignment != Char.Alignment.ENEMY || Dungeon.hero() == null) return false;
		int w = Dungeon.level.width();
		int hero = Dungeon.hero().pos;
		return mob.pos % w != hero % w && mob.pos / w != hero / w;
	}

	//H49, Hero.heroDamageIntRange: ROTTEN_LUCK
	public static boolean rottenLuck(){
		return any && on[Tc.ROTTEN_LUCK.ordinal()] && !paused();
	}

	//the lower of two rolls; a result at or above the average is rolled a third time (the Thirteen Leaf Clover is
	//left out)
	public static int rottenRoll(int min, int max){
		int dmg = Math.min(Random.IntRange(min, max), Random.IntRange(min, max));
		if (dmg >= (max + min) / 2){
			dmg = Math.min(dmg, Random.IntRange(min, max));
		}
		return dmg;
	}

	//H50, Hero.canSurpriseAttack: PREPARED_ENEMIES
	public static boolean noSurprise(){
		return any && on[Tc.PREPARED_ENEMIES.ordinal()] && !paused();
	}

	//H75, PotionOfShielding.apply: THUNDERSTRUCK also makes the hero invulnerable for 3 turns
	public static void shieldPotion(Hero hero){
		if (!any || !on[Tc.THUNDERSTRUCK.ordinal()] || paused()) return;
		Buff.prolong(hero, Invulnerability.class, 3f);
	}

	// ------------------------------------------------------------------ hero conditions (batch 4)

	//H35, Char.speed: the char's buffs scale its speed (INSOMNIA, CROWD_DIVERSITY)
	public static float speed(Char ch, float speed){
		if (!any || !(on[Tc.INSOMNIA.ordinal()] || on[Tc.CROWD_DIVERSITY.ordinal()])) return speed;
		for (Buff b : ch.buffs()){
			if (b instanceof TcBuffs.Timescale) speed *= ((TcBuffs.Timescale) b).speedFactor();
		}
		return speed;
	}

	//H41, Char.isInvulnerable: the char's buffs keep it from harm (the wraiths of INSOMNIA, the unseen boxes of BOXED)
	public static boolean invulnerable(Char ch, Class<?> effect){
		if (!any || !(on[Tc.INSOMNIA.ordinal()] || on[Tc.BOXED.ordinal()])) return false;
		for (Buff b : ch.buffs()){
			if (b instanceof TcBuffs.Invulnerability && ((TcBuffs.Invulnerability) b).isInvulnerable(effect)) return true;
		}
		return false;
	}

	//H40, Char.move, before the char takes the cell: BARRIER_BREAKER, the hero walks through a door and it is gone,
	//for one more turn. MOLES, a monster digs through the wall it steps into (a large one also through the walls
	//around the cell).
	public static void onMove(Char ch, int step, boolean travelling){
		if (!any || paused()) return;
		if (ch instanceof Hero){
			if (on[Tc.BARRIER_BREAKER.ordinal()]) barrierBreaker((Hero) ch, step);
		} else if (ch instanceof Mob && on[Tc.MOLES.ordinal()]){
			moles((Mob) ch, step);
		}
	}

	private static void moles(Mob mob, int step){
		Level l = Dungeon.level;
		boolean destruction = false;
		if (Char.hasProp(mob, Char.Property.LARGE) && !l.openSpace[step]){
			boolean visible = false;
			for (int o : PathFinder.NEIGHBOURS8){
				int n = step + o;
				if (l.solid[n]){
					TcLevels.destroyWall(l, n);
					destruction = true;
					if (l.heroFOV[step]){
						CellEmitter.center(mob.pos).burst(SmokeParticle.FACTORY, 5);
						visible = true;
					}
				}
			}
			if (visible) Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.25f, 1.5f);
		}
		int terrain = l.map[step];
		if (l.solid[step] && terrain != Terrain.DOOR && terrain != Terrain.OPEN_DOOR){
			destruction = true;
			TcLevels.destroyWall(l, step);
			if (l.heroFOV[step]){
				Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.25f, 1.5f);
				CellEmitter.center(mob.pos).burst(SmokeParticle.FACTORY, 5);
			}
		}
		if (destruction) FullSceneUpdater.requestFull();
	}

	private static void barrierBreaker(Hero ch, int step){
		int terrain = Dungeon.level.map[step];
		if (terrain == Terrain.OPEN_DOOR || terrain == Terrain.DOOR){
			TcLevels.strongDestroy(Dungeon.level, step);
			GameScene.updateMap(step);

			Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.25f, 1.5f);
			Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.25f, 1.5f);
			CellEmitter.center(ch.pos).burst(SmokeParticle.FACTORY, 5);

			ch.spendConstant(1f);
		}
	}

	//H53, Hero.actMove: SLIDING, a step onto water slides on in the same direction until the water ends (or a char or
	//a wall stops it); each cell slid over dries up at 20%
	public static int heroStep(final Hero hero, int step){
		if (!any || !on[Tc.SLIDING.ordinal()] || paused()) return step;
		int move = step - hero.pos;
		int tilesSlid = 0;
		while (true){
			final int curStep = step;
			int nextStep = step + move;
			if (!Dungeon.level.water[step]) break;
			if (Actor.findChar(nextStep) != null) break;
			if (!Dungeon.level.passable[nextStep] && !Dungeon.level.avoid[nextStep]) break;
			final boolean clearWater = Random.Float() < .20f;
			if (clearWater){
				Level.set(curStep, Terrain.EMPTY);
			}
			if (hero.sprite != null && hero.sprite.parent != null){
				Delayer d = new Delayer((Dungeon.level.distance(hero.pos, nextStep) - 1) * CharSprite.DEFAULT_MOVE_INTERVAL);
				d.listener = tweener -> {
					if (clearWater){
						GameScene.updateMap(curStep);
						CellEmitter.get(curStep).burst(Speck.factory(Speck.STEAM), 5);
					}
					GameScene.ripple(curStep);
				};
				hero.sprite.parent.add(d);
			}
			step = nextStep;
			tilesSlid++;
		}
		if (tilesSlid > 0){
			hero.interrupt();
			if (tilesSlid >= Dungeon.level.viewDistance / 2){
				Dungeon.observe();
				GameScene.updateFog();
			}
		}
		return step;
	}

	//H57, Hunger.act and Hunger.affectHunger; H58, Regeneration.act: CERTAINTY_OF_STEEL turns both off (also in the
	//Library: the hero would starve at 1 HP there, or heal up for a free shield)
	public static boolean noHunger(){
		return any && on[Tc.CERTAINTY_OF_STEEL.ordinal()];
	}

	public static boolean noRegen(){
		return any && on[Tc.CERTAINTY_OF_STEEL.ordinal()];
	}

	//H60, Item.doPickUp: COMPLETE_KNOWLEDGE identifies what the hero picks up
	public static void pickedUp(Item item){
		if (!any || !on[Tc.COMPLETE_KNOWLEDGE.ordinal()] || paused()) return;
		item.identify();
	}

	//H74, Potion.drink: INTOXICATION, each potion adds 55, an exotic one 80
	public static void drank(Potion potion, Hero hero){
		if (!any || !on[Tc.INTOXICATION.ordinal()] || paused()) return;
		Buff.affect(hero, Intoxication.class).extend(potion instanceof ExoticPotion
				? Intoxication.EXOTIC_INTOXICATION : Intoxication.POTION_INTOXICATION);
	}

	//H65, WndChooseSubclass: MULTICLASSING, Tengu's mask offers 3 subclasses of the other first classes, one of each,
	//the same for the whole run (the run's seed). Only the 6 classes of the game: a pack class hero gets 3 of their
	//subclasses, the Rat King keeps his own choice.
	public static HeroSubClass[] subclassChoice(Hero hero){
		if (!any || !on[Tc.MULTICLASSING.ordinal()] || paused() || hero.heroClass == HeroClass.RAT_KING){
			return hero.heroClass.subClasses();
		}
		ArrayList<HeroSubClass> classes = new ArrayList<>();
		Random.pushGenerator(Dungeon.seed);
		try {
			for (HeroClass cl : VANILLA_CLASSES){
				if (cl == hero.heroClass) continue;
				classes.add(Random.element(cl.subClasses()));
			}
			Random.shuffle(classes);
		} finally {
			Random.popGenerator();
		}
		return classes.subList(0, 3).toArray(new HeroSubClass[0]);
	}

	private static final HeroClass[] VANILLA_CLASSES = {
			HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS, HeroClass.DUELIST, HeroClass.CLERIC
	};

	//H66, TengusMask.choose: a subclass of another class drops that class's own item at the hero's feet (the
	//Duelist's gives nothing, as in the fork)
	public static void subclassPicked(Hero hero){
		if (!any || !on[Tc.MULTICLASSING.ordinal()] || paused()) return;
		if (hero.subClass == HeroSubClass.NONE || Arrays.asList(hero.heroClass.subClasses()).contains(hero.subClass)) return;
		for (HeroClass cl : VANILLA_CLASSES){
			if (!Arrays.asList(cl.subClasses()).contains(hero.subClass)) continue;
			Item item = null;
			switch (cl){
				case WARRIOR: item = new BrokenSeal(); break;
				case MAGE: item = new MagesStaff(); break;
				case ROGUE: item = new CloakOfShadows(); break;
				case HUNTRESS: item = new SpiritBow(); break;
				case CLERIC: item = new HolyTome(); break;
				default: break;
			}
			if (item != null){
				Heap h = Dungeon.level.drop(item.identify(), hero.pos);
				if (h.sprite != null) h.sprite.drop();
			}
			break;
		}
	}

	//H13, Level.beforeTransition: THOUGHTLESS destroys the listed items in the backpack and on the floor left behind
	//set by the Library card and the lift just before a trip to the Library: Thoughtless leaves the items alone then
	//(the Library pauses the run and the trip comes back to the same floor; the fork has no Library)
	public static boolean toLibrary = false;

	public static void beforeTransition(){
		boolean library = toLibrary;
		toLibrary = false;
		//CROOKED_DIE shapes the floor the hero goes to (onLevelSwitch turns it off again in the Library)
		Random.crooked_die = any && on[Tc.CROOKED_DIE.ordinal()];
		if (!any || !on[Tc.THOUGHTLESS.ordinal()] || paused() || library || Dungeon.hero() == null || Dungeon.level == null) return;
		for (Hero h : Party.heroes) Thoughtless.clear(h, Dungeon.level);
	}

	//H17, Level.drop into a chasm: THOUGHTLESS burns a listed item instead of letting it fall
	public static boolean chasmDrop(Level level, Heap heap, Item item){
		if (!any || !on[Tc.THOUGHTLESS.ordinal()] || paused()) return false;
		return Thoughtless.chasmDrop(level, heap, item);
	}

	// ------------------------------------------------------------------ level shape, gear rolls, dice (batch 6)

	//H14, Level.fallCell: APPROACHING_INFINITY, the game's search for a free cell would never end on a level full of
	//monsters
	public static Integer fallCell(Level level, boolean fallIntoPit){
		if (!any || !on[Tc.APPROACHING_INFINITY.ordinal()] || paused()) return null;
		return ApproachingInfinity.fallCell(level);
	}

	//H15, Level.updateFieldOfView: what the hero and allies can't see through. LOFT, chasms; BULKY_FRAME, the cells of
	//monsters; SHROUDING_PRESENCE, also the 8 cells around them.
	public static boolean[] blocking(Level level, Char c, boolean[] modifiable, boolean[] blocking){
		if (!any || !(on[Tc.LOFT.ordinal()] || on[Tc.BULKY_FRAME.ordinal()]) || paused()) return blocking;
		if (!(c instanceof Hero) && c.alignment != Char.Alignment.ALLY) return blocking;
		if (on[Tc.LOFT.ordinal()]){
			if (blocking == null) blocking = initBlocking(level, modifiable);
			for (int i = 0; i < blocking.length; i++){
				if (!blocking[i] && level.pit[i]) blocking[i] = true;
			}
		}
		if (on[Tc.BULKY_FRAME.ordinal()]){
			boolean shrouding = on[Tc.SHROUDING_PRESENCE.ordinal()];
			if (blocking == null) blocking = initBlocking(level, modifiable);
			for (Mob mob : level.mobs){
				if (mob.alignment == Char.Alignment.ALLY) continue;
				int pos = mob.pos;
				blocking[pos] = true;
				if (shrouding){
					for (int o : PathFinder.NEIGHBOURS8){
						int n = pos + o;
						if (n >= 0 && n < blocking.length) blocking[n] = true;
					}
				}
			}
		}
		return blocking;
	}

	private static boolean[] initBlocking(Level level, boolean[] modifiable){
		System.arraycopy(level.losBlocking, 0, modifiable, 0, modifiable.length);
		return modifiable;
	}

	//H20, H21, StandardRoom and ConnectionRoom.createRoom: PARADOX_LEVELGEN, every room class equally likely
	public static boolean paradox(){
		return any && on[Tc.PARADOX_LEVELGEN.ordinal()] && !paused();
	}

	//H44, Mob.cellIsPathable: MOLES, walls can be walked into (and are dug out on the way, onMove); null keeps the game's
	//answer
	public static Boolean molesPathable(Mob mob, int cell){
		if (!any || !on[Tc.MOLES.ordinal()] || paused()) return null;
		Level l = Dungeon.level;
		if (!l.insideMap(cell)) return null;
		if (!l.passable[cell] && !l.solid[cell]){
			if (mob.flying || mob.buff(Amok.class) != null){
				if (!l.avoid[cell]) return false;
			} else {
				return false;
			}
		}
		return Actor.findChar(cell) == null;
	}

	//H45, H46 (and the other two path searches of Mob): MOLES, monsters find their way through walls
	public static boolean[] passable(boolean[] passable){
		if (!any || !on[Tc.MOLES.ordinal()] || paused()) return passable;
		Level l = Dungeon.level;
		boolean[] cells = BArray.or(l.solid, l.passable, null);
		BArray.and(cells, TcLevels.insideLevel(l), cells);
		return cells;
	}

	//H33, Char.attackProc: the attacker's buffs that act on a hit (PANDEMONIUM)
	public static void attackProc(Char ch, Char enemy, int damage){
		if (!any || !on[Tc.PANDEMONIUM.ordinal()] || paused()) return;
		for (Buff b : ch.buffs().toArray(new Buff[0])){
			if (b instanceof TcBuffs.AttackProc && b.target == ch) ((TcBuffs.AttackProc) b).attackProc(enemy, damage);
		}
	}

	//H34, Char.defenseProc: the defender's buffs that act when it is hit (UNSTABLE_ACCESSORIES)
	public static void defenseProc(Char ch, Char enemy, int damage){
		if (!any || !on[Tc.UNSTABLE_ACCESSORIES.ordinal()] || paused()) return;
		for (Buff b : ch.buffs().toArray(new Buff[0])){
			if (b instanceof TcBuffs.DefenseProc && b.target == ch) ((TcBuffs.DefenseProc) b).defenseProc(enemy, damage);
		}
	}

	//H68, Wand.wandUsed: PANDEMONIUM may transmute the wand
	public static void wandUsed(Char user, Wand wand){
		if (!any || !on[Tc.PANDEMONIUM.ordinal()] || paused() || !(user instanceof Hero)) return;
		Pandemonium p = user.buff(Pandemonium.class);
		if (p != null) p.wandUsed(wand);
	}

	//H69, H71, MissileWeapon.rangedHit and HeavyBoomerang.rangedHit: PANDEMONIUM may transmute a thrown weapon that hit
	//before it drops or sticks
	public static MissileWeapon rerollMissile(MissileWeapon missile){
		if (!any || !on[Tc.PANDEMONIUM.ordinal()] || paused() || Dungeon.hero() == null) return missile;
		Pandemonium p = Dungeon.hero().buff(Pandemonium.class);
		return p == null ? missile : p.missileUsed(missile);
	}

	//H70, SpiritBow.proc (an arrow hit): PANDEMONIUM may turn the bow into a thrown weapon
	public static void spiritBowUsed(SpiritBow bow){
		if (!any || !on[Tc.PANDEMONIUM.ordinal()] || paused() || Dungeon.hero() == null) return;
		Pandemonium p = Dungeon.hero().buff(Pandemonium.class);
		if (p != null) p.spiritBowUsed(bow);
	}

	//the tier a weapon got from RETIERED, saved with the weapon
	public static final String TIER = "tcpd_tier";

	//H72, Item.storeInBundle: RETIERED saves each weapon's tier (the game doesn't)
	public static void storeItem(Item item, Bundle bundle){
		if (!any || !on[Tc.RETIERED.ordinal()]) return;
		if (item instanceof MeleeWeapon) bundle.put(TIER, ((MeleeWeapon) item).tier);
		else if (item instanceof MissileWeapon) bundle.put(TIER, ((MissileWeapon) item).tier);
	}

	//H73, Item.restoreFromBundle: the saved tier comes back (only a weapon saved with RETIERED has one)
	public static void restoreItem(Item item, Bundle bundle){
		if (!bundle.contains(TIER)) return;
		if (item instanceof MeleeWeapon) ((MeleeWeapon) item).tier = bundle.getInt(TIER);
		else if (item instanceof MissileWeapon) ((MissileWeapon) item).tier = bundle.getInt(TIER);
	}

	//ScrollOfTransmutation.changeWeapon: the weapon tables of the game go from tier 1 to 5; RETIERED and TIER_UP make
	//higher tiers, which take the tier 5 table (as in the fork)
	public static int tierIndex(int tier){
		//clamped with no rule on too: a tier 6 pack weapon (Warped, Re-ARranged, Antiworld) has no tier table and threw
		//ArrayIndexOutOfBounds in the scroll of transmutation; it now transmutes as tier 5 (tiers 1 to 5 are unchanged)
		return (int) GameMath.gate(1, tier, 5) - 1;
	}

	//H96, Bleeding.desc: CROOKED_DIE, bleeding never weakens
	public static String bleedingDesc(String desc){
		if (!any || !on[Tc.CROOKED_DIE.ordinal()] || paused()) return desc;
		return Messages.get(Tc.class, "crooked_die_bleeding", desc);
	}

	// ------------------------------------------------------------------ mimics, extermination, the rest (batch 7)

	//H63, H64, ScrollOfUpgrade.usableOnItem and the upgrade window's next scroll: YET_ANOTHER_UPGRADE, nothing goes
	//past +3 (the fork's canBeUpgraded: the item's real level, also when it is unknown)
	public static boolean canUpgrade(Item item){
		if (!any || !on[Tc.YET_ANOTHER_UPGRADE.ordinal()] || paused()) return true;
		return item.level() < 3;
	}

	//PackClasses.onSpend (Hero.spendConstant, the fork's heroSpendConstantHook): RACING_THE_DEATH moves its trail with
	//each action that takes time
	public static void heroSpent(Hero hero, float time){
		if (!any || time <= 0 || !on[Tc.RACING_THE_DEATH.ordinal()] || paused()) return;
		RacingTheDeath r = hero.buff(RacingTheDeath.class);
		if (r != null) r.tick();
	}
}

// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.CoopLevels;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RatKing;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal.ClearElemental;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.List;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CHASM;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CRYSTAL_DOOR;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY_SP;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.ENTRANCE;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EXIT;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.LOCKED_DOOR;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.PEDESTAL;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WALL;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WATER;

public class ForestHardBossLevel extends Level {
	boolean stage2, stage3;
	int teleports;
	private boolean movingBoss;

	public void storeInBundle(com.watabou.utils.Bundle b) {
		super.storeInBundle(b);
		b.put("second", stage2);
		b.put("third", stage3);
		b.put("moves", teleports);
	}
	public void restoreFromBundle(com.watabou.utils.Bundle b) {
		super.restoreFromBundle(b);
		stage2 = b.getBoolean("second");
		stage3 = b.getBoolean("third");
		teleports = b.getInt("moves");
	}
	private void changeMap(int[] data) {
		map = data.clone();
		buildFlagMaps();
		cleanWalls();
		java.util.Arrays.fill(visited, false);
		java.util.Arrays.fill(mapped, false);
		GameScene.resetMap();
	}
	private static final int WIDTH = 33;
	private static final int HEIGHT = 32;
	public String tilesTex() { return Assets.Environment.TILES_SEWERS; }

	public String waterTex() { return Assets.Environment.WATER_SEWERS; }

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.SEWERS_1, true);
	}

	public void playBossMusic() { Music.INSTANCE.play(Assets.Music.SEWERS_BOSS, true); }

	{
		color1 = 0x801500;
		color2 = 0xa68521;
	}

	@Override
	public int randomRespawnCell(Char ch) {
		return ForestPoisonBossLevel.forestSpawn(this, ch, HOME);
	}

	@Override
	public int fallCell(boolean fallIntoPit) {
		if (!locked) return super.fallCell(fallIntoPit);
		for (int cell = LDBossDoor; cell < 26 * WIDTH; cell++) {
			if (passable[cell] && !pit[cell] && traps.get(cell) == null && findMob(cell) == null)
				return cell;
		}
		return LDBossDoor;
	}

	public int recoverPosition(int pos) {
		return locked && (pos < LDBossDoor || pos >= 27 * WIDTH) ? fallCell(false) : pos;
	}

	private static final int getBossDoor = 214;
	private static final int LDBossDoor = 247;

	private static final int HOME = 82;

	@Override
	public void occupyCell(Char ch) {
		super.occupyCell(ch);
		boolean isTrue = ch.pos == LDBossDoor && Party.isHero(ch) && Dungeon.level.distance(ch.pos, entrance()) >= 2;
		CrivusStarFruits boss = null;
		boolean guarded = false;
		for (Mob m : mobs) {
			if (m instanceof CrivusStarFruits)
				boss = (CrivusStarFruits) m;
			if (m instanceof CrivusStarFruitsLasher || m instanceof ClearElemental)
				guarded = true;
		}
		if (boss != null && !guarded && !stage2) {
			stage2 = true;
			boss.HP = 200;
			boss.alignment = Char.Alignment.ENEMY;
			GLog.n(Messages.get(CrivusStarFruits.class, "anargy"));
			GameScene.flash(0x808c8c8c);

			changeMap(boss_CHASM_Map);

			List<Item> removed = new ArrayList<>();
			for (Heap heap : Dungeon.level.heaps.valueList()) {
				for (Item item : heap.items)
					if (!(item instanceof Purity))
						removed.add(item);
				heap.destroy();
			}
			for (Item item : removed)
				if (!item.collect())
					drop(item, 247);

			for (int i : TPos) {
				Heap s = drop(new Bomb(), i);
				s.type = Heap.Type.SKELETON;
				s.sprite.view(s);
			}

			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
			boss.sprite.showStatus(CharSprite.NEGATIVE, "!!!");
			if (Party.isCoop()) CoopLevels.moveAll(247);
			else ScrollOfTeleportation.teleportToLocation(Dungeon.hero(), 247);
			for (Buff b : boss.buffs()) {
				b.detach();
			}
			for (int i : ForestHardBossLasherTWOPos) {
				ClearElemental csp = new ClearElemental();
				csp.HT = csp.HP = 30;
				csp.pos = i;
				GameScene.add(csp);
				csp.state = csp.WANDERING;
				Buff.affect(csp, Barrier.class).setShield(30);
			}
			for (int i : MobPos) {
				CrivusStarFruitsLasher csp = new CrivusStarFruitsLasher();
				csp.pos = i;
				csp.state = csp.WANDERING;
				GameScene.add(csp);
			}
		} else if (boss != null && !guarded && !stage3 && stage2 && boss.HP == 160) {
			stage3 = true;
			boss.HP = 60;
		}
		if (movingBoss && ch == boss) return;
		if (teleports > 16 && !stage3 && stage2) {
			if (boss != null) {
				int pos;
				switch (Random.Int(9)) {
					case 0:
					default:
						pos = 346;
						break;
					case 1:
						pos = 709;
						break;
					case 2:
						pos = 339;
						break;
					case 3:
						pos = 353;
						break;
					case 4:
						pos = 721;
						break;
					case 5:
						pos = 697;
						break;
					case 6:
						pos = 596;
						break;
					case 7:
						pos = 624;
						break;
					case 8:
						pos = 577;
						break;
				}
				teleports = 0;
				movingBoss = true;
				try {
					ScrollOfTeleportation.teleportToLocation(boss, pos);
				} finally {
					movingBoss = false;
				}
				CellEmitter.get(boss.pos).burst(Speck.factory(Speck.LIGHT), 10);
			}
		} else {
			teleports++;
		}

		if ((map[getBossDoor] == EMPTY_SP || map[getBossDoor] == WATER) && isTrue) {
			seal();
		}
	}

	public static int[] ForestBossLasherPos = new int[] {474, 482, 647, 639, 568, 586, 738, 746, 383, 375, 511, 643};

	public static int[] ChestPos = new int[] {137, 141, 73, 205};

	@Override
	public void seal() {
		if (locked || stage2)
			return;
		playBossMusic();
		super.seal();

		for (int i : ForestBossLasherPos) {
			CrivusStarFruitsLasher csp = new CrivusStarFruitsLasher();
			csp.pos = i;
			Buff.affect(csp, Blindness.class, 10f);
			GameScene.add(csp);
		}

		for (int i : TombPos) {
			Heap s = drop(new Purity().identify(), i);
			s.type = Heap.Type.REMAINS;
			s.sprite.view(s);
		}

		set(getBossDoor, WALL);
		GameScene.updateMap(getBossDoor);

		set(HOME, Terrain.EMPTY);
		GameScene.updateMap(HOME);
		Dungeon.observe();

		CrivusStarFruits boss = new CrivusStarFruits();
		boss.HP = boss.HT = 280;
		boss.alignment = Char.Alignment.NEUTRAL;
		boss.state = boss.WANDERING;
		boss.pos = 577;
		boss.notice();
		GameScene.add(boss);
	}

	@Override
	public void unseal() {
		super.unseal();

		drop((Generator.randomUsingDefaults(Generator.Category.POTION)), 935);

		drop((Generator.randomUsingDefaults(Generator.Category.SCROLL)), 945);

		set(getBossDoor, Terrain.EMPTY);
		GameScene.updateMap(getBossDoor);

		set(HOME, Terrain.ENTRANCE);
		GameScene.updateMap(HOME);

		RatKing king = new RatKing();
		king.pos = 139;
		GameScene.add(king);
		for (int i : ChestPos) {
			//drop(new Gold( Random.IntRange( 10, 25 )),i).type = Heap.Type.CHEST;
			Heap droppedGold = Dungeon.level.drop(new Gold(Random.IntRange(50, 125)), i);
			droppedGold.type = Heap.Type.CHEST;

			droppedGold.sprite.view(droppedGold);
		}

		Heap droppedB = Dungeon.level.drop(Generator.randomUsingDefaults(Generator.Category.RING), 156);
		droppedB.type = Heap.Type.CRYSTAL_CHEST;
		droppedB.sprite.view(droppedB);

		playLevelMusic();
	}

	private static final int S = CHASM;
	private static final int L = WALL;
	private static final int D = EMPTY_SP;
	private static final int W = EMPTY;
	private static final int X = LOCKED_DOOR;
	private static final int Z = EXIT;
	private static final int Q = ENTRANCE;
	private static final int C = CRYSTAL_DOOR;
	private static final int N = PEDESTAL;
	private static final int M = WATER;

	private static final int K = DOOR;

	private static final int J = EMPTY;

	private static final int[] bossMap = {
		S,S,S,S,S,S,S,S,S,S,S,S,S,S,L,L,L,L,L,S,S,S,S,S,S,S,S,S,S,S,S,S,S,
		S,S,L,L,L,L,L,L,L,L,L,L,S,S,L,J,J,J,L,S,S,L,L,L,L,L,L,L,L,L,L,S,S,
		S,L,L,M,J,J,J,J,J,J,J,L,L,L,J,J,Q,J,J,L,L,L,J,J,J,J,J,J,J,M,L,L,S,
		S,L,S,M,M,J,J,J,J,J,J,J,L,J,J,J,J,J,J,J,L,J,J,J,J,J,J,J,M,M,S,L,S,
		S,L,S,S,M,J,J,J,J,J,J,J,C,J,J,J,J,J,J,J,C,J,J,J,J,J,J,J,M,S,S,L,S,
		S,L,S,S,M,J,J,J,J,J,J,J,L,J,J,L,M,L,J,J,L,J,J,J,J,J,J,J,M,S,S,L,S,
		S,L,S,S,M,M,J,J,J,J,J,J,L,L,J,L,M,L,J,L,L,J,J,J,J,J,J,M,M,S,S,L,S,
		S,L,S,S,M,J,J,J,L,L,L,L,L,L,L,L,K,L,L,L,L,L,L,L,L,J,J,J,M,S,S,L,S,
		L,L,S,L,L,L,L,L,L,W,W,W,W,W,W,W,D,W,W,W,W,W,W,W,L,L,L,L,L,L,S,L,S,
		L,L,L,L,M,M,M,M,M,S,S,S,S,S,S,D,D,D,S,S,S,S,S,S,M,M,M,M,M,L,L,L,L,
		L,L,D,M,M,S,S,S,S,D,D,D,D,D,D,D,W,D,D,D,D,D,D,D,S,S,S,S,M,M,D,L,L,
		L,D,M,S,S,S,D,D,D,D,S,S,D,L,S,D,D,D,S,L,D,S,S,D,D,D,D,S,S,M,M,D,L,
		L,M,S,S,D,D,D,S,D,S,S,S,S,L,S,S,D,S,S,L,S,S,S,S,D,S,D,D,D,S,S,M,L,
		L,M,S,D,D,D,W,S,D,D,S,S,S,L,D,D,D,D,D,L,S,S,S,D,D,S,W,D,D,D,S,M,L,
		L,M,W,S,D,S,W,W,W,D,S,S,D,D,D,L,D,L,D,D,D,S,S,D,W,W,W,S,D,S,W,M,L,
		L,M,S,S,D,W,W,W,D,D,D,D,D,L,L,L,D,L,L,L,D,D,D,D,D,W,W,W,D,S,S,M,L,
		L,S,D,D,D,D,W,W,W,D,S,S,D,D,L,D,D,D,L,D,D,S,S,D,W,S,W,D,D,D,D,S,L,
		L,D,D,W,W,D,S,D,D,D,S,S,S,D,D,D,N,D,D,D,S,S,S,D,D,D,S,D,W,W,D,D,L,
		L,S,D,W,D,D,W,S,W,D,S,S,D,D,L,D,D,D,L,D,D,S,S,D,W,W,W,D,D,W,D,S,L,
		L,S,W,W,D,W,W,W,D,D,D,D,D,L,L,L,D,L,L,L,D,D,D,D,D,W,W,W,D,W,W,S,L,
		L,S,W,W,D,W,W,W,W,D,S,L,D,L,L,L,D,L,L,L,D,L,S,D,W,W,W,W,D,W,W,S,L,
		L,S,W,D,D,D,D,W,D,D,L,L,D,L,D,D,D,D,D,L,D,L,L,D,D,W,D,D,D,D,W,S,L,
		L,S,W,W,D,W,D,W,D,W,L,D,D,D,D,L,D,L,D,D,D,D,L,W,D,W,D,W,D,W,W,S,L,
		L,S,W,W,S,W,D,D,D,W,L,W,D,W,W,S,D,S,W,W,D,W,L,W,D,D,D,W,S,W,W,S,L,
		L,S,W,W,S,W,W,W,W,W,L,W,S,W,W,S,D,S,W,W,S,W,L,W,W,W,W,W,S,W,W,S,L,
		L,L,W,W,S,W,W,W,W,W,S,W,W,W,W,S,D,S,W,W,W,W,S,W,W,W,W,W,S,W,W,L,L,
		S,L,L,W,S,W,W,W,L,L,L,L,L,L,L,L,X,L,L,L,L,L,L,L,L,W,W,W,S,W,L,L,S,
		S,S,L,L,L,L,L,L,L,J,J,J,J,J,L,J,J,J,L,J,J,J,J,J,L,L,L,L,L,L,L,S,S,
		S,S,S,S,S,S,S,S,L,J,J,J,J,J,X,J,J,J,X,J,J,J,J,J,L,S,S,S,S,S,S,S,S,
		S,S,S,S,S,S,S,S,L,J,J,J,J,J,L,J,Z,J,L,J,J,J,J,J,L,S,S,S,S,S,S,S,S,
		S,S,S,S,S,S,S,S,L,J,J,L,L,L,L,J,J,J,L,L,L,L,J,J,L,S,S,S,S,S,S,S,S,
		S,S,S,S,S,S,S,S,L,L,L,L,S,S,L,L,L,L,L,S,S,L,L,L,L,S,S,S,S,S,S,S,S,
	};

	public static final int[] boss_CHASM_Map = {
		S,S,S,S,S,S,S,S,S,S,S,S,S,S,L,L,L,L,L,S,S,S,S,S,S,S,S,S,S,S,S,S,S,
		S,S,L,L,L,L,L,L,L,L,L,L,S,S,L,J,J,J,L,S,S,L,L,L,L,L,L,L,L,L,L,S,S,
		S,L,L,M,J,J,J,J,J,J,J,L,L,L,J,J,Q,J,J,L,L,L,J,J,J,J,J,J,J,M,L,L,S,
		S,L,S,M,M,J,J,J,J,J,J,J,L,J,J,J,J,J,J,J,L,J,J,J,J,J,J,J,M,M,S,L,S,
		S,L,S,S,M,J,J,J,J,J,J,J,C,J,J,J,J,J,J,J,C,J,J,J,J,J,J,J,M,S,S,L,S,
		S,L,S,S,M,J,J,J,J,J,J,J,L,J,J,L,M,L,J,J,L,J,J,J,J,J,J,J,M,S,S,L,S,
		S,L,S,S,M,M,J,J,J,J,J,J,L,L,J,L,L,L,J,L,L,J,J,J,J,J,J,M,M,S,S,L,S,
		S,L,S,S,M,J,J,J,L,L,L,L,L,L,L,L,K,L,L,L,L,L,L,L,L,J,J,J,M,S,S,L,S,
		L,L,S,L,L,L,L,L,L,W,W,W,W,W,W,W,D,W,W,W,W,W,W,W,L,L,L,L,L,L,S,L,S,
		L,L,L,L,M,M,M,M,M,S,S,S,S,S,S,D,D,D,S,S,S,S,S,S,M,M,M,M,M,L,L,L,L,
		L,L,D,M,M,S,S,S,S,D,D,D,D,D,D,D,W,D,D,D,D,D,D,D,S,S,S,S,M,M,D,L,L,
		L,D,M,S,S,S,D,D,D,D,S,S,D,L,S,D,D,D,S,L,D,S,S,D,D,D,D,S,S,M,M,D,L,
		L,M,S,S,D,D,D,S,D,S,S,S,S,L,S,S,D,S,S,L,S,S,S,S,D,S,D,D,D,S,S,M,L,
		L,M,S,D,D,D,W,S,D,D,S,S,S,L,D,D,D,D,D,L,S,S,S,D,D,S,W,D,D,D,S,M,L,
		L,M,W,S,D,S,W,W,W,D,S,S,D,D,D,L,D,L,D,D,D,S,S,D,W,W,W,S,D,S,W,M,L,
		L,M,S,S,D,W,W,W,D,D,D,D,D,L,L,L,D,L,L,L,D,D,D,D,D,W,W,W,D,S,S,M,L,
		L,S,D,D,D,D,W,W,W,D,S,S,D,D,L,D,D,D,L,D,D,S,S,D,W,S,W,D,D,D,D,S,L,
		L,D,D,S,S,D,S,D,D,D,S,S,S,D,D,D,N,D,D,D,S,S,S,D,D,D,S,D,S,S,D,D,L,
		L,S,D,S,D,D,S,S,S,D,S,S,D,D,L,D,D,D,L,D,D,S,S,D,S,S,S,D,D,S,D,S,L,
		L,S,S,S,D,S,S,S,D,D,D,D,D,L,L,L,D,L,L,L,D,D,D,D,D,S,S,S,D,S,S,S,L,
		L,S,S,S,D,S,S,S,S,D,S,L,D,L,L,L,D,L,L,L,D,L,S,D,S,S,S,S,D,S,S,S,L,
		L,S,S,D,D,D,D,S,D,D,L,L,D,L,D,D,D,D,D,L,D,L,L,D,D,S,D,D,D,D,S,S,L,
		L,S,S,S,D,S,D,S,D,S,L,D,D,D,D,L,D,L,D,D,D,D,L,S,D,S,D,S,D,S,S,S,L,
		L,S,W,W,S,W,D,D,D,W,L,W,D,W,W,S,D,S,W,W,D,W,L,W,D,D,D,W,S,W,W,S,L,
		L,S,W,W,S,W,W,W,W,W,L,W,S,W,W,S,D,S,W,W,S,W,L,W,W,W,W,W,S,W,W,S,L,
		L,L,W,W,S,W,W,W,W,W,S,W,W,W,W,S,D,S,W,W,W,W,S,W,W,W,W,W,S,W,W,L,L,
		S,L,L,W,S,W,W,W,L,L,L,L,L,L,L,L,X,L,L,L,L,L,L,L,L,W,W,W,S,W,L,L,S,
		S,S,L,L,L,L,L,L,L,J,J,J,J,J,L,J,J,J,L,J,J,J,J,J,L,L,L,L,L,L,L,S,S,
		S,S,S,S,S,S,S,S,L,J,J,J,J,J,X,J,J,J,X,J,J,J,J,J,L,S,S,S,S,S,S,S,S,
		S,S,S,S,S,S,S,S,L,J,J,J,J,J,L,J,Z,J,L,J,J,J,J,J,L,S,S,S,S,S,S,S,S,
		S,S,S,S,S,S,S,S,L,J,J,L,L,L,L,J,J,J,L,L,L,L,J,J,L,S,S,S,S,S,S,S,S,
		S,S,S,S,S,S,S,S,L,L,L,L,S,S,L,L,L,L,L,S,S,L,L,L,L,S,S,S,S,S,S,S,S,
	};

	public static int[] TombPos = new int[] {535, 619, 562, 592};

	public static int[] TPos = new int[] {535, 592};

	public static int[] MobPos = new int[] {383, 375, 639, 648, 570, 584};

	protected boolean build() {
		setSize(WIDTH, HEIGHT);
		map = bossMap.clone();

		int entranceCell = 82;
		int exitCell = 973;

		LevelTransition enter = new LevelTransition(this, entranceCell, LevelTransition.Type.REGULAR_ENTRANCE);
		transitions.add(enter);

		LevelTransition exit = new LevelTransition(this, exitCell, LevelTransition.Type.REGULAR_EXIT);
		transitions.add(exit);

		return true;
	}

	public static int[] ForestHardBossLasherTWOPos = new int[] {507, 515};

	@Override
	protected void createMobs() {}

	@Override
	protected void createItems() {}
}

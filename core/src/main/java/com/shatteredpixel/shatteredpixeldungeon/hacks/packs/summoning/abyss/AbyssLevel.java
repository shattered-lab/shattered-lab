/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * AbyssLevel: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (levels/AbyssLevel.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.FloorFeelings;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.LevelSize;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.MutatedCreatures;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.PrisonPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.LaboratoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.TrapsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.WeakFloorRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.AquariumRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.BurnedRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CaveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CavesFissureRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CellBlockRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ChasmRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CircleBasinRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CirclePitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.FissureRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.GrassyGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.HallwayRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.MinefieldRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PillarsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PlantsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PlatformRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RingRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RuinsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SegmentedLibraryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SegmentedRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SewerPipeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SkullsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StatuesRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StripedRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StudyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SuspiciousChestRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CorrosionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CursingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisarmingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DistortionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlashingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WarpingTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.HashMap;

public class AbyssLevel extends RegularLevel {

	{
		color1 = 0x232424;
		color2 = 0x3e4040;
		viewDistance = 2;
	}

	private static final HashMap<Class<? extends StandardRoom>, Float> CHAOS_SET = new HashMap<>();
	static {
		CHAOS_SET.put(EmptyRoom.class, 1f);
		CHAOS_SET.put(CircleRoom.class, 1f);
		CHAOS_SET.put(SewerPipeRoom.class, 1f);
		CHAOS_SET.put(RingRoom.class, 1f);
		CHAOS_SET.put(CircleBasinRoom.class, 1f);
		CHAOS_SET.put(SegmentedRoom.class, 1f);
		CHAOS_SET.put(PillarsRoom.class, 1f);
		CHAOS_SET.put(CellBlockRoom.class, 1f);
		CHAOS_SET.put(CaveRoom.class, 1f);
		CHAOS_SET.put(BarricadeRoom.class, 1f);
		CHAOS_SET.put(CavesFissureRoom.class, 1f);
		CHAOS_SET.put(CirclePitRoom.class, 1f);
		CHAOS_SET.put(HallwayRoom.class, 1f);
		CHAOS_SET.put(StatuesRoom.class, 1f);
		CHAOS_SET.put(SegmentedLibraryRoom.class, 1f);
		CHAOS_SET.put(RuinsRoom.class, 1f);
		CHAOS_SET.put(ChasmRoom.class, 1f);
		CHAOS_SET.put(SkullsRoom.class, 1f);
		CHAOS_SET.put(BoomRoom.class, 1f);
		CHAOS_SET.put(PlantsRoom.class, 1f);
		CHAOS_SET.put(AquariumRoom.class, 1f);
		CHAOS_SET.put(PlatformRoom.class, 1f);
		CHAOS_SET.put(BurnedRoom.class, 1f);
		CHAOS_SET.put(FissureRoom.class, 1f);
		CHAOS_SET.put(GrassyGraveRoom.class, 1f);
		CHAOS_SET.put(StripedRoom.class, 1f);
		CHAOS_SET.put(StudyRoom.class, 1f);
		CHAOS_SET.put(SuspiciousChestRoom.class, 1f);
		CHAOS_SET.put(MinefieldRoom.class, 1f);
	}

	private ArrayList<Class<? extends Mob>> abyssMobsToSpawn = new ArrayList<>();

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.HALLS_1, Assets.Music.HALLS_2, Assets.Music.HALLS_2},
				new float[]{1, 1, 0.5f},
				false);
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();

		int savedDepth = Dungeon.depth;
		try {
			Dungeon.depth = 26;
			initRooms.add(roomEntrance = EntranceRoom.createEntrance());
			initRooms.add(roomExit = ExitRoom.createExit());
		} finally {
			Dungeon.depth = savedDepth;
		}

		int standards = standardRooms(feeling == Feeling.LARGE || LevelSize.forceMax());
		if (feeling == Feeling.LARGE) {
			standards = (int) Math.ceil(standards * 1.5f);
		}
		standards = LevelSize.standards(standards);
		boolean hasBoom = false;
		for (int i = 0; i < standards; i++) {
			StandardRoom s;
			do {
				Class<? extends StandardRoom> cls = Random.chances(CHAOS_SET);
				if (hasBoom && cls == BoomRoom.class) cls = EmptyRoom.class;
				s = Reflection.newInstance(cls);
			} while (!LevelSize.setSizeCat(s, standards, i));
			if (s instanceof BoomRoom) hasBoom = true;
			i += s.sizeFactor() - 1;
			initRooms.add(s);
		}

		if (Dungeon.depth % 5 == 1) {
			initRooms.add(new ShopRoom());
		}

		int specials = specialRooms(feeling == Feeling.LARGE || LevelSize.forceMax());
		if (feeling == Feeling.LARGE) {
			specials++;
		}
		SpecialRoom.initForFloor();
		for (int i = 0; i < specials; i++) {
			SpecialRoom s = SpecialRoom.createRoom();
			if (s instanceof PitRoom) specials++;
			int tries = 10;
			while (tries-- > 0 && (s instanceof TrapsRoom || s instanceof WeakFloorRoom || s instanceof LaboratoryRoom)) {
				if (s instanceof WeakFloorRoom) SpecialRoom.resetPitRoom(Dungeon.depth + 1);
				if (s instanceof LaboratoryRoom && Dungeon.LimitedDrops.LAB_ROOM.count > 0) Dungeon.LimitedDrops.LAB_ROOM.count--;
				s = SpecialRoom.createRoom();
				if (s instanceof PitRoom) specials++;
			}
			if (s instanceof WeakFloorRoom) {
				SpecialRoom.resetPitRoom(Dungeon.depth + 1);
				continue;
			}
			if (s instanceof LaboratoryRoom) {
				if (Dungeon.LimitedDrops.LAB_ROOM.count > 0) Dungeon.LimitedDrops.LAB_ROOM.count--;
				continue;
			}
			if (s instanceof TrapsRoom) continue;
			initRooms.add(s);
		}

		initRooms.add(new AbyssalSpawnerRoom());
		return initRooms;
	}

	@Override
	public void create() {
		Random.pushGenerator(Dungeon.seedCurDepth());
		try {
			addItemToSpawn(Generator.random(Generator.Category.FOOD));
			addItemToSpawn(new com.shatteredpixel.shatteredpixeldungeon.items.Torch());
			int loops = (int) GameMath.gate(1, Dungeon.depth / 5 - 5 - (Dungeon.depth % 5 == 0 ? 1 : 0), Integer.MAX_VALUE);
			for (int i = 0; i < loops; i++) {
				addItemToSpawn(new Chaosstone());
				if (Random.Int(2) == 0) addItemToSpawn(new Chaosstone());
			}

			if (!AbyssBranch.bossFloor(Dungeon.depth)) {
				//the fork's Level.create runs on abyss floors too: one more food and a floor feeling (our Level.create keeps it to branch 0)
				addItemToSpawn(Generator.random(Generator.Category.FOOD));
				rollFeeling();
			}

			AbyssBranch.AbyssDrops drops = AbyssBranch.drops();
			if (drops != null && !AbyssBranch.bossFloor(Dungeon.depth)) {
				if (drops.posNeeded(Dungeon.depth)) {
					drops.posCount++;
					addItemToSpawn(new PotionOfStrength());
				}
				if (drops.souNeeded(Dungeon.depth)) {
					drops.souCount++;
					if (!Dungeon.isChallenged(Challenges.NO_SCROLLS) || drops.souCount % 2 != 0) {
						addItemToSpawn(new ScrollOfUpgrade());
					}
				}
				if (drops.asNeeded(Dungeon.depth)) {
					drops.asCount++;
					addItemToSpawn(new Stylus());
				}
			}
		} finally {
			Random.popGenerator();
		}

		super.create();
	}

	//4.0.2's feeling roll from Level.create (50%: chasm, water, grass, dark, large, traps or secrets, then the trinket and rule overrides)
	public void rollFeeling() {
		switch (Random.Int(14)) {
			case 0:
				feeling = Feeling.CHASM;
				break;
			case 1:
				feeling = Feeling.WATER;
				break;
			case 2:
				feeling = Feeling.GRASS;
				break;
			case 3:
				feeling = Feeling.DARK;
				viewDistance = Math.round(5 * viewDistance / 8f);
				break;
			case 4:
				feeling = Feeling.LARGE;
				addItemToSpawn(Generator.random(Generator.Category.FOOD));
				break;
			case 5:
				feeling = Feeling.TRAPS;
				break;
			case 6:
				feeling = Feeling.SECRETS;
				break;
			default:
				float mossyChance = Random.Float();
				float trapMechChance = Random.Float();
				if (mossyChance < com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MossyClump.overrideNormalLevelChance()) {
					feeling = com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MossyClump.getNextFeeling();
				} else if (trapMechChance < com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrapMechanism.overrideNormalLevelChance()) {
					feeling = com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrapMechanism.getNextFeeling();
				} else {
					feeling = Feeling.NONE;
				}
		}
		feeling = FloorFeelings.roll(feeling);
		if (FloorFeelings.bonusItem(feeling)) addItemToSpawn(Generator.random());
	}

	private static final String MOBS_TO_SPAWN = "abyss_mobs_to_spawn";

	//the mob queue (with the minibosses a 5th floor adds) survives a reload, as vanilla's and the fork's mobs_to_spawn do
	@Override
	public void storeInBundle(com.watabou.utils.Bundle bundle) {
		super.storeInBundle(bundle);
		if (abyssMobsToSpawn != null) bundle.put(MOBS_TO_SPAWN, abyssMobsToSpawn.toArray(new Class[0]));
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		abyssMobsToSpawn = new ArrayList<>();
		if (bundle.contains(MOBS_TO_SPAWN)) {
			for (Class c : bundle.getClassArray(MOBS_TO_SPAWN)) {
				if (c != null && Mob.class.isAssignableFrom(c)) abyssMobsToSpawn.add((Class<? extends Mob>) c);
			}
		}
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		if (forceMax) return 36;
		return 14 + Random.chances(new float[]{3, 2, 1, 1, 1});
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		if (forceMax) return 3;
		return 2 + Random.chances(new float[]{1, 1});
	}

	@Override
	protected int nTraps() {
		return Random.NormalIntRange(3, 5 + Dungeon.depth / 3);
	}

	@Override
	public int mobLimit() {
		int mobs = 4 + Dungeon.depth % 5 + Random.Int(4);
		if (feeling == Feeling.LARGE) {
			mobs *= 2;
		}
		mobs = FloorFeelings.mobs(feeling, mobs);
		return mobs;
	}

	@Override
	public Mob createMob() {
		if (abyssMobsToSpawn == null || abyssMobsToSpawn.isEmpty()) {
			abyssMobsToSpawn = MobSpawner.getMobRotation(Dungeon.depth);
		}

		Mob m = Reflection.newInstance(abyssMobsToSpawn.remove(0));
		ChampionEnemy.rollForChampion(m);
		MutatedCreatures.roll(m);

		if (AbyssBranch.bossFloor(Dungeon.depth)) {
			int bossAmount = Random.Int(2, 3 + 2 * (Dungeon.depth - 25) / 5);
			for (int i = 0; i < bossAmount; i++) {
				abyssMobsToSpawn.add(Random.oneOf(
						AbyssalNightmare.class,
						Dragon.class,
						LostSpirit.class
				));
			}
		}
		return m;
	}

	@Override
	public Actor addRespawner() {
		AbyssBranch.arrived();
		return null;
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (Dungeon.depth == AbyssBranch.FIRST
				&& transition.type == LevelTransition.Type.REGULAR_ENTRANCE) {
			return AbyssBranch.leave(this);
		}
		return super.activateTransition(hero, transition);
	}

	@Override
	protected Painter painter() {
		return new PrisonPainter()
				.setWater(feeling == Feeling.WATER ? 0.90f : 0.30f, 4)
				.setGrass(feeling == Feeling.GRASS ? 0.80f : 0.20f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	//the fork's sheet was drawn for the old tile layout (Summoning is based on SPD 1.2.5a); ours has the same
	//cells moved to the 4.0.2 DungeonTileSheet places. Cells 4.0.2 added take the nearest old cell: crystal
	//doors the locked door's, ENTRANCE_SP the entrance's, region deco (statue flags) the statues'.
	@Override
	public String tilesTex() {
		return SummoningAbyss.ENV_DIR + "tiles_abyss.png";
	}

	@Override
	public String waterTex() {
		return SummoningAbyss.ENV_DIR + "water5.png";
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class<?>[]{
				FrostTrap.class, StormTrap.class, CorrosionTrap.class, CalamityTrap.class, DisintegrationTrap.class,
				RockfallTrap.class, FlashingTrap.class, GuardianTrap.class, AbyssFlameTrap.class,
				DisarmingTrap.class, WraithTrap.class, WarpingTrap.class,
				CursingTrap.class, GrimTrap.class, PitfallTrap.class, DistortionTrap.class
		};
	}

	@Override
	protected float[] trapChances() {
		//Fork quirk: only 12 chances for 16 classes, so the last 4 never appear on the floor.
		return new float[]{
				2, 2, 2, 2, 2,
				2, 2, 2,
				1, 1, 1, 1
		};
	}

	@Override
	public String tileName(int tile) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get(AbyssLevel.class, "water_name");
			default:
				return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		return Messages.get(AbyssLevel.class, "not_recognizable");
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		addPrisonVisuals(this, visuals);
		AbyssBranch.showStoryIfNeeded();
		return visuals;
	}

	public static void addPrisonVisuals(Level level, Group group) {
		for (int i = 0; i < level.length(); i++) {
			if (level.map[i] == Terrain.WALL_DECO) {
				group.add(new Torch(i));
			}
		}
	}

	public static class Torch extends Emitter {

		private int pos;

		public Torch(int pos) {
			super();

			this.pos = pos;

			PointF p = DungeonTilemap.tileCenterToWorld(pos);
			pos(p.x - 1, p.y + 2, 2, 0);

			pour(ShadowParticle.UP, 0.15f);

			add(new Halo(12, 0x6b6b6b, 0.4f).point(p.x, p.y + 1));
		}

		@Override
		public void update() {
			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}
}

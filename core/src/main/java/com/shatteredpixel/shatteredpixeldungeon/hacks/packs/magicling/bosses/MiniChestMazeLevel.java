// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EbonyMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldenMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.TrapsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RingRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.WaterBridgeRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.Arrays;

public class MiniChestMazeLevel extends RegularLevel {
	public static class Gate extends com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch {
		public static final int ID = 7;
		public int id() { return ID; }
		public int entryDepth() { return 9; }
		public int lastDepth() { return 10; }
		public boolean libraryGate() { return false; }
		public boolean noTeleport() { return true; }
		public Level newLevel(int depth) { return new MiniChestMazeLevel(); }
		public void onEnemyDeath(Mob m, Object cause) {
			if (m instanceof Mimic)
				((MiniChestMazeLevel) Dungeon.level).defeated(m);
		}
	}
	boolean dust;
	private int kills;
	private void defeated(Mob dead) {
		Buff.affect(Party.keeper(), MazeTreasure.Score.class).kills++;
		if (++kills != 5)
			return;
		for (Mob m : mobs.toArray(new Mob[0]))
			if (m != dead && m instanceof Mimic) {
				m.maxLvl = -20;
				Buff.affect(m, Dread.class);
				Buff.affect(m, Invulnerability.class, 100f);
			}
		TPDoor door = new TPDoor();
		door.pos = entrance();
		if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(door.pos) != null)
			door.pos = randomRespawnCell(door);
		GameScene.add(door);
		for (com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h : Party.heroes) Buff.affect(h, MindVision.class, 4f);
		com.shatteredpixel.shatteredpixeldungeon.utils.GLog.n(Messages.get(door, "display"));
	}
	public boolean activateTransition(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h,
	    com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition t) {
		return false;
	}
	public void storeInBundle(com.watabou.utils.Bundle b) {
		super.storeInBundle(b);
		b.put("kills", kills);
	}
	public void restoreFromBundle(com.watabou.utils.Bundle b) {
		super.restoreFromBundle(b);
		kills = b.getInt("kills");
	}

	protected com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter painter() {
		return new com.shatteredpixel.shatteredpixeldungeon.levels.painters.PrisonPainter()
		    .setWater(.6f, 9)
		    .setGrass(.5f, 4)
		    .setTraps(nTraps(), new Class[] {com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap.class},
		        new float[] {1});
	}

	@Override
	public void playLevelMusic() {
		Game.runOnRenderThread(() -> Music.INSTANCE.play(Assets.Music.PRISON_BOSS, true));
	}

	public void playBossMusic() { Game.runOnRenderThread(() -> Music.INSTANCE.play(Assets.Music.PRISON_BOSS, true)); }

	@Override
	protected ArrayList<Room> initRooms() {
		dust = Random.NormalIntRange(0, 100) >= 45;
		ArrayList<Room> initRooms = new ArrayList<>();
		initRooms.add(roomEntrance = new Diamand_Boss_EntranceRoom());
		initRooms.add(roomExit = new Dimand_Boss_ExitRoom());

		StandardRoom s;
		s = new RingRoom();
		s.setSizeCat();
		initRooms.add(s);

		int rooms = Random.Int(4);
		for (int i = 0; i < rooms; i++) {
			TrapsRoom sd = new TrapsRoom();
			initRooms.add(sd);
		}

		SpecialRoom sx;
		sx = new ChestRoomMazeRoom_A();
		initRooms.add(sx);

		SpecialRoom x;
		x = new com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretLaboratoryRoom();
		initRooms.add(x);

		SpecialRoom xs;
		xs = new ChestRoomMazeRoom_B();
		initRooms.add(xs);

		int rooms2 = 2;
		for (int i = 1; i < rooms2; i++) {
			s = new WaterBridgeRoom();
			initRooms.add(s);
		}

		return initRooms;
	}

	public String tilesTex() { return "sprites/packs/magicling_bosses/tiles_coldchest.png"; }

	public String waterTex() { return Assets.Environment.WATER_PRISON; }
	@Override
	public Actor addRespawner() {
		return null;
	}
	@Override
	public Group addVisuals() {
		super.addVisuals();
		addPrisonVisuals(this, visuals);
		return visuals;
	}

	public static void addPrisonVisuals(Level level, Group group) {
		for (int i = 0; i < level.length(); i++) {
			if (level.map[i] == Terrain.WALL_DECO) {
				group.add(new PrisonLevel.Torch(i));
			}
		}
	}

	public static class Torch extends Emitter {
		private final int pos;

		public Torch(int pos) {
			super();

			this.pos = pos;

			PointF p = DungeonTilemap.tileCenterToWorld(pos);
			pos(p.x - 1, p.y + 2, 2, 0);

			pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle.FACTORY, 0.15f);

			add(new Halo(12, 0xFFFFCC, 0.4f).point(p.x, p.y + 1));
		}

		@Override
		public void update() {
			if (visible == (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}

	private final ArrayList<Generator.Category> prizeClasses =
	    new ArrayList<>(Arrays.asList(Generator.Category.ARTIFACT, Generator.Category.RING));

	private Item Prize() {
		Generator.Category cat = prizeClasses.remove(0);
		prizeClasses.add(cat);
		Item prize;
		do {
			prize = Generator.random(cat);
			prize.level(Random.NormalIntRange(0, 1));
			prize.cursed = false;
		} while (Challenges.isItemBlocked(prize));
		return prize;
	}

	@Override
	protected void createItems() {}

	protected void createMobs() {
		Mimic mimic = new Mimic();
		for (int i = 0; i < 2; i++) mobs.add(Mimic.spawnAt(randomRespawnCell(mimic), Mimic.class));
		for (Generator.Category category :
		    new Generator.Category[] {Generator.Category.POTION, Generator.Category.ARMOR}) {
			mobs.add(
			    Mimic.spawnAt(randomRespawnCell(mimic), GoldenMimic.class, Generator.randomUsingDefaults(category)));
		}
		for (int i = 0; i < 2; i++) mobs.add(Mimic.spawnAt(randomRespawnCell(mimic), Mimic.class));

		if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) {
			EbonyMimic ebonyMimic = new EbonyMimic();
			mobs.add(EbonyMimic.spawnAt(randomRespawnCell(ebonyMimic), EbonyMimic.class, (Prize())));

			DimandMimic King = new DimandMimic();
			King.pos = randomRespawnCell(King);
			King.state = King.HUNTING;
			mobs.add(King);
		}
	}
}

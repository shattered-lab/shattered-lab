// Shattered Lab. Practice rooms use their own branch saves.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic.BlackMimic;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic.BlackMimicLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.LabsBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.Rebel;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.ForestPoisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.*;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen.DemonLord;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen.FrozenBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider.SpiderNestLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider.SpiderQueen;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.CrabBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedGoo;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedGooLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.ClassicYog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.ClassicYogLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.InfestBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.CrabKing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SkeletonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.ShadowYog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.Zot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.ZotBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SkeletonKing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.ThiefBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.ThiefCatchLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.ThiefKing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedKing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedKingLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedDM300;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedDM300Level;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class BossArenas extends ContentPack {
	public static final int ID = 12;

	public String id(){ return "lab_arenas"; }
	public Image icon(){ return Icons.get(Icons.SKULL); }
	public ArrayList<LibraryCatalog.Section> sections(){ return new ArrayList<>(); }

	public ArrayList<Branch> branches(){
		ArrayList<Branch> list = new ArrayList<>();
		list.add(new Gate());
		return list;
	}

	// These depths are part of the save format. Never reuse a room number.
	private static final Room[] ROOMS = {
			new Room(5, "magicling_bosses", Qliphoth.class, Forest.class),
			new Room(10, "warped_spider", SpiderQueen.class, Nest.class),
			new Room(25, "warped_frozen", DemonLord.class, Ice.class),
			new Room(24, "rearranged_labs", Rebel.class, Lab.class),
			new Room(9, "magicling_bosses", DiamondKnight.class, Knight.class),
			new Room(15, "magicling_bosses", NewDM720.class, Cavern.class),
			new Room(2, "magicling_bosses", CrivusStarFruits.class, Fruit.class),
			new Room(4, "magicling_bosses", SkyGoo.class, Sky.class),
			new Room(27, "experienced_black_mimic", BlackMimic.class, Mimic.class),
			new Room(6, "antiworld_ratcity", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.Multirat.class, RatArena.class),
			new Room(SproutedGooLevel.ROOM, "sprouted_bosses", SproutedGoo.class, SproutedGooLevel.class),
			new Room(16, "sprouted_bosses", SkeletonKing.class, SkeletonBossLevel.class),
			new Room(17, "sprouted_bosses", CrabKing.class, CrabBossLevel.class),
			new Room(18, "sprouted_bosses", ThiefKing.class, ThiefBossLevel.class),
			new Room(ZotBossLevel.ROOM, "sprouted_bosses", Zot.class, ZotBossLevel.class),
			new Room(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedTenguLevel.ROOM, "sprouted_bosses", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedTengu.class, com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedTenguLevel.class),
			new Room(SproutedKingLevel.ROOM, "sprouted_bosses", SproutedKing.class, SproutedKingLevel.class),
			new Room(ClassicYogLevel.ROOM, "sprouted_bosses", ClassicYog.class, ClassicYogLevel.class),
			new Room(SproutedDM300Level.ROOM, "sprouted_bosses", SproutedDM300.class, SproutedDM300Level.class),
			new Room(12, "antiworld_regions", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.IceGolem.class, com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.IceGolemLevel.Arena.class),
			new Room(30, "antiworld_regions", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur.BreedingMachine.class, com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur.DinosaurBossLevel.Arena.class),
			new Room(31, "antiworld_regions", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna.Harikoto.class, com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna.GehennaBossLevel.Arena.class),
			new Room(32, "antiworld_regions", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server.DwarvenServer.class, com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server.ServerBossLevel.Arena.class),
			new Room(29, "antiworld_jasg", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.jasg.JasgMobs.Player.class, JasgArena.class),
			new Room(21, "antiworld_mirror", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror.YouBoss.class, YouArena.class),
			new Room(14, "antiworld_gnomes", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes.GnomeMobs.Wizard.class, GnomeArena.class),
			new Room(20, "sprouted_bosses", ShadowYog.class, InfestBossLevel.class),
			new Room(7, "antiworld_forge", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge.IndorBoss.class, ForgeArena.class),
			new Room(11, "sprouted_bosses", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.TenguDen.class, com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.TenguDenLevel.class),
			new Room(35, "magicling_bzmdr", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.BZMDR.class, BzmdrArena.class),
			new Room(8, "antiworld_barber", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber.BarberBoss.class, BarberArena.class),
			new Room(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court.RatKingCourt.Arena.ROOM, "warped_rat_king", com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court.RatKingBoss.class, com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court.RatKingCourt.Arena.class)
	};

	// Sprouted: where a fall through the Thief King's floor lands. No menu row.
	private static final int THIEF_CATCH = ThiefBossLevel.CATCH_ROOM;

	private static class Room {
		final int depth;
		final String pack;
		final Class<? extends Mob> boss;
		final Class<? extends Level> level;

		Room(int depth, String pack, Class<? extends Mob> boss, Class<? extends Level> level){
			this.depth = depth;
			this.pack = pack;
			this.boss = boss;
			this.level = level;
		}

		String name(){ return Messages.titleCase(Messages.get(boss, "name")); }

		LevelTransition transition(int cell){
			return new LevelTransition(Dungeon.level, cell, LevelTransition.Type.BRANCH_EXIT,
					depth, ID, LevelTransition.Type.REGULAR_ENTRANCE);
		}
	}

	public static class Gate extends Branch {
		public int id(){ return ID; }
		public int entryDepth(){ return 5; }
		public int lastDepth(){ return 35; }
		public boolean noTeleport(){ return true; }

		public Level newLevel(int depth){
			for (Room r : ROOMS) if (depth == r.depth) return Reflection.newInstance(r.level);
			if (depth == THIEF_CATCH) return new ThiefCatchLevel();
			return null;
		}

		public void enterFromLibrary(Hero hero, LevelTransition gate){
			Game.runOnRenderThread(() -> {
				ArrayList<Room> active = new ArrayList<>();
				for (Room r : ROOMS) if (Packs.enabled(Packs.byId(r.pack))) active.add(r);
				GameScene.show(new Menu(this, gate.cell(), active));
			});
		}
	}

	private static String text(String key){ return Messages.get(BossArenas.class,key); }

	public static class Menu extends WndOptions {
		private final Gate gate;
		private final int cell;
		private final ArrayList<Room> rooms;

		private final int offset;
		private static final int PAGE=3;

		private static String[] names(ArrayList<Room> rooms,int offset){
			ArrayList<String> choices=new ArrayList<>();
			for(int n=offset;n<Math.min(offset+PAGE,rooms.size());n++) choices.add(rooms.get(n).name());
			if(rooms.size()>PAGE) choices.add(text("more"));
			choices.add(text("stay"));
			return choices.toArray(new String[0]);
		}

		private Menu(Gate gate,int cell,ArrayList<Room> rooms){this(gate,cell,rooms,0);}

		private Menu(Gate gate,int cell,ArrayList<Room> rooms,int offset){
			super(gate.icon(),gate.title(),rooms.isEmpty()?text("empty"):gate.desc(),names(rooms,offset));
			this.gate=gate;
			this.cell=cell;
			this.rooms=rooms;
			this.offset=offset;
		}

		public int count(){ return rooms.size(); }

		public void choose(int i){
			hide();
			onSelect(i);
		}

		protected void onSelect(int i){
			int length=Math.min(PAGE,rooms.size()-offset);
			if(i==length && rooms.size()>PAGE){
				GameScene.show(new Menu(gate,cell,rooms,offset+PAGE>=rooms.size()?0:offset+PAGE));
				return;
			}
			if(i<0 || i>=length) return;
			i+=offset;
			Room room = rooms.get(i);
			LevelTransition dest = room.transition(cell);
			if (!Dungeon.levelHasBeenGenerated(room.depth, ID)){
				Branches.enter(gate, dest);
				return;
			}
			GameScene.show(new Replay(gate,room,dest));
		}
	}

	public static class Replay extends WndOptions {
		private final Gate gate;
		private final LevelTransition dest;

		private Replay(Gate gate, Room room, LevelTransition dest){
			super(room.name(),text("again"),text("resume"),text("reset"),text("stay"));
			this.gate = gate;
			this.dest = dest;
		}

		public void choose(int i){
			hide();
			onSelect(i);
		}

		protected void onSelect(int choice){
			if (choice == 1) Dungeon.generatedLevels.remove(Integer.valueOf(ID*1000 + dest.destDepth));
			if (choice == 0 || choice == 1) Branches.enter(gate, dest);
		}
	}

	private static boolean leave(Level level){
		if (level.locked) return false;
		Branches.toLibrary(Branches.byId(ID));
		return true;
	}

	public static class Forest extends ForestPoisonBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
		protected void createItems(){}
	}

	public static class Nest extends SpiderNestLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
		public int mobLimit(){ return 0; }
		public Actor addRespawner(){ return null; }
		protected void createItems(){}
	}

	public static class Lab extends LabsBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class Ice extends FrozenBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class Knight extends ColdChestBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class Cavern extends CaveTwoBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class Fruit extends ForestHardBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class King extends com.shatteredpixel.shatteredpixeldungeon.levels.SewerBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class Sky extends SkyGooBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class Mimic extends BlackMimicLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class RatArena extends com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.RatCityBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class YouArena extends com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror.MirrorBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class GnomeArena extends com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes.GnomeBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class ForgeArena extends com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge.ForgeBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class BarberArena extends com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber.BarberBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class BzmdrArena extends com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.BzmdrLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}

	public static class JasgArena extends com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.jasg.JasgBossLevel {
		public boolean activateTransition(Hero h, LevelTransition t){ return leave(this); }
	}
}

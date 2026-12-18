// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.AquaBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BlizzardBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.CausticBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.InfernalBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfAntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CityPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.HallsPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.PrisonPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.SewerPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ChillingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlockTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.OozeTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.TeleportationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ToxicTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Fork: levels/BossRushItemLevel.java
//Supply floor between boss arenas: region tiles/music, tier loot tables, RushMerchant NPC,
//no chasms or PitfallTraps, no hostile mobs except on Nightmare difficulty (tier 4).
public class RushSupplyLevel extends RegularLevel {

	{
		//fork BossRushItemLevel colours
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	//The fork picks the tiles by its own floor number (its 42 floors): sewers below 11, prison below 21, its cold
	//caves below 31 (our caves), city below 40, then halls. Its music tracks are not verified, so each band
	//plays the vanilla music of the region its tiles show.
	private int region() {
		int fd = BossRush.forkDepth();
		if (fd >= 40) return 4;
		if (fd >= 31) return 3;
		if (fd >= 21) return 2;
		if (fd >= 11) return 1;
		return 0;
	}

	@Override
	public void playLevelMusic() {
		switch (region()) {
			case 0: Music.INSTANCE.playTracks(SewerLevel.SEWER_TRACK_LIST, SewerLevel.SEWER_TRACK_CHANCES, false); break;
			case 1: Music.INSTANCE.playTracks(PrisonLevel.PRISON_TRACK_LIST, PrisonLevel.PRISON_TRACK_CHANCES, false); break;
			case 2: Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false); break;
			case 3: Music.INSTANCE.playTracks(CityLevel.CITY_TRACK_LIST, CityLevel.CITY_TRACK_CHANCES, false); break;
			default: Music.INSTANCE.playTracks(HallsLevel.HALLS_TRACK_LIST, HallsLevel.HALLS_TRACK_CHANCES, false); break;
		}
	}

	@Override
	public String tilesTex() {
		switch (region()) {
			case 0: return Assets.Environment.TILES_SEWERS;
			case 1: return Assets.Environment.TILES_PRISON;
			case 2: return Assets.Environment.TILES_CAVES;
			case 3: return Assets.Environment.TILES_CITY;
			default: return Assets.Environment.TILES_HALLS;
		}
	}

	@Override
	public String waterTex() {
		switch (region()) {
			case 0: return Assets.Environment.WATER_SEWERS;
			case 1: return Assets.Environment.WATER_PRISON;
			case 2: return Assets.Environment.WATER_CAVES;
			case 3: return Assets.Environment.WATER_CITY;
			default: return Assets.Environment.WATER_HALLS;
		}
	}

	//fork room counts, by the fork floor. The fork returns 1 for a forced maximum (a large level), which would
	//shrink the level; the maximum of the formula is used instead.
	@Override
	protected int standardRooms(boolean forceMax) {
		int fd = BossRush.forkDepth();
		if (forceMax) return 1 + fd / 5 + 2;
		return 1 + fd / 5 + Random.chances(new float[]{1, 1, 1});
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		int fd = BossRush.forkDepth();
		if (fd >= 25) return 0;
		if (forceMax) return 1 + fd / 5 + 2;
		return 1 + fd / 5 + Random.chances(new float[]{1, 1, 1});
	}

	//fork painter: caves style, no painted traps
	@Override
	protected Painter painter() {
		return new CavesPainter()
				.setWater(feeling == Feeling.WATER ? 0.85f : 0.30f, 6)
				.setGrass(feeling == Feeling.GRASS ? 0.65f : 0.15f, 3);
	}

	@Override
	protected boolean build() {
		//Never allow a chasm feeling on a supply floor (cannot fall into the next boss arena)
		if (feeling == Feeling.CHASM) {
			feeling = Feeling.NONE;
		}
		if (!super.build()) return false;

		//Eliminate every chasm/pit tile painted by any standard/special room
		for (int i = 0; i < length; i++) {
			int t = map[i];
			if (t == Terrain.CHASM || (Terrain.flags[t] & Terrain.PIT) != 0) {
				int x = i % width;
				int y = i / width;
				if (x == 0 || y == 0 || x == width - 1 || y == height - 1) {
					map[i] = Terrain.WALL;
				} else {
					map[i] = Terrain.EMPTY_SP;
				}
			}
		}

		//Strip any PitfallTrap placed by special rooms
		ArrayList<Integer> pitTraps = new ArrayList<>();
		for (Trap tr : traps.valueList()) {
			if (tr instanceof PitfallTrap) {
				pitTraps.add(tr.pos);
			}
		}
		for (int pos : pitTraps) {
			traps.remove(pos);
			if (map[pos] == Terrain.TRAP || map[pos] == Terrain.SECRET_TRAP || map[pos] == Terrain.INACTIVE_TRAP) {
				map[pos] = Terrain.EMPTY;
			}
		}

		return true;
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int mobLimit() {
		return BossRush.difficulty() >= BossRush.DIFF_NIGHTMARE ? super.mobLimit() : 0;
	}

	@Override
	protected void createMobs() {
		if (BossRush.difficulty() >= BossRush.DIFF_NIGHTMARE) {
			//Fork BossRushItemLevel.java:235: Nightmare spawns normal dungeon mobs on supply floors
			super.createMobs();
		} else {
			//Remove any hostile mobs placed by special rooms (e.g. piranhas, statues, sentries)
			for (Mob m : mobs.toArray(new Mob[0])) {
				if (!(m instanceof NPC)) {
					mobs.remove(m);
				}
			}
		}

		spawnMerchant();
	}

	private void spawnMerchant() {
		int cell = -1;
		int enter = entrance();
		if (roomEntrance != null) {
			for (int attempt = 0; attempt < 40; attempt++) {
				Point p = roomEntrance.random();
				int c = pointToCell(p);
				if (c != enter && insideMap(c) && passable[c] && !solid[c] && !pit[c] && findMob(c) == null) {
					cell = c;
					break;
				}
			}
		}
		if (cell == -1 && insideMap(enter)) {
			for (int ofs : PathFinder.NEIGHBOURS8) {
				int c = enter + ofs;
				if (insideMap(c) && passable[c] && !solid[c] && !pit[c] && findMob(c) == null) {
					cell = c;
					break;
				}
			}
		}
		if (cell != -1) {
			RushMerchant merchant = new RushMerchant();
			merchant.reloadShop();
			merchant.pos = cell;
			mobs.add(merchant);
		}
	}

	//Fork BossRushItemLevel.createItems(): the tier of the fork floor this supply floor stands for.
	//T1 floors 2, 4, 6; T2 floors 9, 12 (and 14 on Easy); T2+ floors 16, 19; T3+ floor 22.
	//The fork's RandomChest (a box with one random item) is a Generator.random() item.
	@Override
	protected void createItems() {
		int fd = BossRush.forkDepth();
		if (fd <= 10) {
			//T1
			addItemToSpawn(new PotionOfStrength());
			addItemToSpawn(new PotionOfHealing());
			addItemToSpawn(new PotionOfHealing());
			addItemToSpawn(Generator.random());
			addItemToSpawn(new ScrollOfUpgrade());
			addItemToSpawn(new PotionOfExperience());
			addItemToSpawn(Generator.random(Generator.Category.FOOD));
			addItemToSpawn(Generator.random(Generator.Category.FOOD));
		} else if (fd <= 15) {
			//T2
			addItemToSpawn(new PotionOfExperience());
			addItemToSpawn(new PotionOfHealing());
			addItemToSpawn(Generator.random(Generator.Category.FOOD));
			addItemToSpawn(Generator.randomWeapon());
			addItemToSpawn(Generator.randomArmor());
			if (Random.Float() < 0.4f) {
				addItemToSpawn(Generator.random());
			}
			addItemToSpawn(new ScrollOfUpgrade());
			addItemToSpawn(Generator.random(Generator.Category.MIS_T2));
			addItemToSpawn(new ScrollOfTransmutation());
		} else if (fd <= 20) {
			//T2+
			addItemToSpawn(new PotionOfExperience());
			addItemToSpawn(new PotionOfHealing());
			addItemToSpawn(Generator.random(Generator.Category.FOOD));
			addItemToSpawn(Generator.randomWeapon());
			addItemToSpawn(Generator.randomArmor());
			addItemToSpawn(new ScrollOfUpgrade());
			if (Random.Float() < 0.4f) {
				addItemToSpawn(Generator.random());
			}
			addItemToSpawn(Generator.random(Generator.Category.MIS_T3));
			addItemToSpawn(new ScrollOfTransmutation());
			addItemToSpawn(Generator.random(Generator.Category.POTION));
		} else {
			//T3+
			addItemToSpawn(new PotionOfStrength());
			addItemToSpawn(new PotionOfHealing());
			addItemToSpawn(Generator.random(Generator.Category.FOOD));
			addItemToSpawn(Generator.randomWeapon());
			if (Random.Float() < 0.2f) {
				addItemToSpawn(Generator.random());
			}
			addItemToSpawn(Generator.randomArmor());
			Item brew;
			switch (Random.Int(5)) {
				case 1: brew = new AquaBrew(); break;
				case 2: brew = new CausticBrew(); break;
				case 3: brew = new InfernalBrew(); break;
				case 4: brew = new ShockingBrew(); break;
				default: brew = new BlizzardBrew(); break;
			}
			addItemToSpawn(brew);
			addItemToSpawn(new ScrollOfUpgrade());
			addItemToSpawn(new ScrollOfTransmutation());
			addItemToSpawn(new ScrollOfTransmutation());
			addItemToSpawn(Generator.random(Generator.Category.POTION));
		}

		super.createItems();

		//RegularLevel.createItems() can turn chests into Mimics; on non-Nightmare supply floors,
		//keep the loot as normal heaps and remove all hostile mobs.
		if (BossRush.difficulty() < BossRush.DIFF_NIGHTMARE) {
			for (Mob m : mobs.toArray(new Mob[0])) {
				if (!(m instanceof NPC)) {
					if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic) {
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic mimic =
								(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic) m;
						if (mimic.items != null) {
							for (Item it : mimic.items) {
								if (it != null) drop(it, mimic.pos);
							}
						}
					}
					mobs.remove(m);
				}
			}
		}
	}
}

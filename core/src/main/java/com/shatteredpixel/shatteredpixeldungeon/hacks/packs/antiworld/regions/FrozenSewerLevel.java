// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.MutatedCreatures;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.SewerPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class FrozenSewerLevel extends SewerLevel {
	{ color1 = 0x497d9a; color2 = 0x8ec9dd; }
	@Override public String tilesTex() { return ColdTerrain.TILES; }
	@Override public String waterTex() { return ColdTerrain.WATER; }
	@Override public String tileName(int tile) { return ColdTerrain.visual(tile) >= 0 ? ColdTerrain.name(tile) : super.tileName(tile); }
	@Override public String tileDesc(int tile) { return ColdTerrain.visual(tile) >= 0 ? ColdTerrain.desc(tile) : super.tileDesc(tile); }
	@Override public void playLevelMusic() { Music.INSTANCE.play(Statistics.amuletObtained && Dungeon.depth == 1 ? Assets.Music.THEME_FINALE : ColdTerrain.MUSIC, true); }
	@Override protected int standardRooms(boolean forceMax) { return 3; }
	@Override protected int specialRooms(boolean forceMax) { return 1; }
	@Override protected Painter painter() {
		return new SewerPainter().setWater(.15f, 4).setGrass(.08f, 3).setTraps(nTraps(), trapClasses(), trapChances());
	}
	@Override protected Class<?>[] trapClasses() { return new Class<?>[]{FrostTrap.class}; }
	@Override protected float[] trapChances() { return new float[]{1}; }

	@Override protected ArrayList<Room> initRooms() {
		ArrayList<Room> result = super.initRooms();
		if (Dungeon.depth == 3) result.add(new FreezerRoom());
		if (Dungeon.depth == 4 && Random.Int(2) == 0) result.add(new FrozenLaboratoryRoom());
		return result;
	}

	@Override protected boolean build() {
		if (!super.build()) return false;
		ColdTerrain.generate(this, true);
		return true;
	}

	@Override public int mobLimit() {
		int original = super.mobLimit();
		return original == 0 ? 0 : Math.max(2, (original*2+2)/3);
	}

	@Override public Mob createMob() {
		int weight = Random.Int(Dungeon.depth == 4 ? 180 : 140);
		if (weight < 100) return super.createMob();
		Mob cold = weight < 140 ? new ColdMobs.StiffGnoll() : new ColdMobs.FrozenSlime();
		ChampionEnemy.rollForChampion(cold);
		MutatedCreatures.roll(cold);
		return cold;
	}

	@Override protected int randomDropCell(Class<? extends Room> roomType) {
		int normal = super.randomDropCell(roomType);
		if (normal >= 0 || roomType != StandardRoom.class) return normal;
		ArrayList<Integer> cells = new ArrayList<>();
		for (Room r : rooms) if (r instanceof StandardRoom || r == roomEntrance) {
			for (int y = r.top+1; y < r.bottom; y++) for (int x = r.left+1; x < r.right; x++) {
				int p = x+y*width();
				if (passable[p] && !solid[p] && traps.get(p) == null && findMob(p) == null
						&& heaps.get(p) == null && p != exit() && r.canPlaceItem(cellToPoint(p),this)) cells.add(p);
			}
		}
		return cells.isEmpty() ? entrance() : Random.element(cells);
	}

	@Override protected void createMobs() {
		ChainedSkeleton.spawn(this, roomExit);
		ArrayList<Integer> distant = new ArrayList<>(), near = new ArrayList<>();
		for (Room r : rooms) if (r instanceof StandardRoom && r != roomEntrance && r != roomExit) {
			for (int y = r.top+1; y < r.bottom; y++) for (int x = r.left+1; x < r.right; x++) {
				int p = x+y*width();
				if (!passable[p] || solid[p] || findMob(p) != null || traps.get(p) != null
						|| plants.get(p) != null || heaps.get(p) != null || !r.canPlaceCharacter(cellToPoint(p),this)) continue;
				(distance(entrance(),p) >= 8 ? distant : near).add(p);
			}
		}
		Random.shuffle(distant);
		Random.shuffle(near);
		distant.addAll(near);
		int count = Dungeon.depth == 1 ? 5 : mobLimit();
		count = Math.min(count, Math.max(1, distant.size()-12));
		for (int n = 0; n < count && !distant.isEmpty(); n++) {
			Mob mob = createMob();
			int index = 0;
			while (index < distant.size() && mob.properties().contains(Char.Property.LARGE) && !openSpace[distant.get(index)]) index++;
			if (index == distant.size()) continue;
			mob.pos = distant.remove(index);
			mobs.add(mob);
			if (map[mob.pos] == Terrain.HIGH_GRASS || map[mob.pos] == Terrain.FURROWED_GRASS) set(mob.pos, Terrain.GRASS, this);
		}
	}
}

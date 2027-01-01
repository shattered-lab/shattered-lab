/*
 * Shattered Lab, content pack "Antiworld: Archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * ArchaeologyMemoryLevel: the memory of the Archaeologist's quest, a deserted misty hall with three golden statues.
 * No monsters, no items, no stairs: the way out is the third statue (or the Lab's own floor lift).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;

import java.util.Arrays;

public class ArchaeologyMemoryLevel extends Level {

	public static final int SIZE = 31;

	@Override public String tilesTex(){ return Assets.Environment.TILES_CAVES; }
	@Override public String waterTex(){ return Assets.Environment.WATER_CAVES; }
	@Override public void playLevelMusic(){ Music.INSTANCE.stop(); }

	@Override
	protected boolean build(){
		setSize(SIZE, SIZE);
		viewDistance = 3;
		Arrays.fill(map, Terrain.WALL);
		for (int y = 1; y < 30; y++) for (int x = 1; x < 30; x++) map[x + y * width()] = Terrain.EMPTY;
		//broken masonry and empty aisles; each statue can be reached from the middle
		for (int y = 5; y < 26; y += 5) for (int x = 5; x < 26; x += 5) if ((x + y) % 3 == 0) map[x + y * width()] = Terrain.WALL;
		int entry = 15 + 15 * width();
		map[entry] = Terrain.EMPTY;
		transitions.add(new LevelTransition(this, entry, LevelTransition.Type.REGULAR_ENTRANCE));
		for (int c : statues()) map[c] = Terrain.EMPTY;
		return true;
	}

	private int[] statues(){
		return new int[]{5 + 5 * width(), 25 + 8 * width(), 15 + 25 * width()};
	}

	@Override public boolean activateTransition(Hero h, LevelTransition t){ return false; }

	@Override
	public Group addVisuals(){
		Group group = super.addVisuals();
		for (int y = 1; y < 30; y += 4) for (int x = 1; x < 30; x += 4){
			Image mist = new Image(ArchaeologistSheet.MIST);
			mist.x = x * 16 - 8;
			mist.y = y * 16 - 8;
			mist.alpha(.48f);
			group.add(mist);
		}
		return group;
	}

	@Override public int mobLimit(){ return 0; }
	@Override public Mob createMob(){ return null; }
	@Override public Actor addRespawner(){ return null; }

	@Override
	protected void createMobs(){
		int[] statues = statues();
		for (int i = 0; i < 3; i++){
			LoreFixture f = new LoreFixture(LoreFixture.MEMORY_STATUE, i);
			f.pos = statues[i];
			mobs.add(f);
		}
	}

	@Override
	protected void createItems(){
		itemsToSpawn.clear();
	}
}

// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.Mutation;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;

public class DinosaurCavesLevel extends CavesLevel {
	public static final String TILES = "environment/packs/antiworld_regions/dinosaur/tiles_dinosaur_caves.png";


	@Override public String tilesTex() { return TILES; }
	@Override public void playLevelMusic() { Music.INSTANCE.playTracks(CAVES_TRACK_LIST,CAVES_TRACK_CHANCES,false); }

	@Override public Mob createMob() { return replace(super.createMob()); }

	public static Mob replace(Mob mob) {
		Mob dino;
		if (mob instanceof Spinner) dino = new DinosaurMob.Stegosaurus();
		else if (mob instanceof DM200) dino = new DinosaurMob.Incubator();
		else if (!(mob instanceof Bat) && !(mob instanceof Shaman) && Random.Int(40) == 0) dino = new DinosaurMob.FossilTyrannosaurus();
		else return mob;
		// Native createMob already rolled buffs on its unscheduled prototype. Move them, with no second draw.
		for (ChampionEnemy buff : mob.buffs(ChampionEnemy.class)) {
			mob.remove(buff); // Buff.detach is a death hook for Blazing.
			buff.attachTo(dino);
		}
		Mutation mutation = mob.buff(Mutation.class);
		if (mutation != null) {
			mob.remove(mutation);
			mutation.attachTo(dino);
		}
		return dino;
	}

	@Override
	protected void createMobs() {
		super.createMobs();
		ResinCaveLevel.placeQuest(this);
		for (int i = 0; i < 2; i++) {
			int p = randomRespawnCell(null);
			if (p >= 0) for (int j = 0; j < 3; j++) DinosaurMob.spawnNear(this,p,new DinosaurMob.Hatchling(),false);
		}
	}

	boolean hasPortal(int cell) {
		for (LevelTransition t : transitions) {
			if (t.inside(cellToPoint(cell))) return true;
		}
		return false;
	}

	@Override
	public LevelTransition getTransition(LevelTransition.Type type) {
		if (type == LevelTransition.Type.BRANCH_EXIT && transitions != null) {
			for (LevelTransition t : transitions) {
				if (t.type == type && t.destBranch == 1) return t;
			}
		}
		return super.getTransition(type);
	}

    @Override public boolean activateTransition(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero,
            com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition t){
        if (t.type == LevelTransition.Type.BRANCH_EXIT && t.destBranch == 1) {
            for(Mob m:mobs)if(m instanceof DwarfScientist&&!((DwarfScientist)m).given&&!((DwarfScientist)m).hostile){
                com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(DwarfScientist.class,"ask_first"));
                return false;
            }
        }
        return super.activateTransition(hero,t);
    }

	@Override
	protected void createItems() {
		super.createItems();
		for (int i = 0; i < 5; i++) {
			int p = randomRespawnCell(null);
			if (p >= 0) DinosaurMob.spawnNear(this,p,new DinosaurMob.Egg(),false);
		}
		boolean resin = false;
		for (int i = 0; i < 12; i++) {
			int p = randomRespawnCell(null);
			if (p >= 0 && !hasPortal(p)) resin |= DinosaurTerrain.place(this,p,DinosaurTerrain.Kind.RESIN,false);
		}
		if (!resin) {
			for (int p = 0; p < length(); p++) {
				if (map[p] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY && !hasPortal(p)
						&& DinosaurTerrain.place(this, p, DinosaurTerrain.Kind.RESIN, false)) break;
			}
		}
	}
}

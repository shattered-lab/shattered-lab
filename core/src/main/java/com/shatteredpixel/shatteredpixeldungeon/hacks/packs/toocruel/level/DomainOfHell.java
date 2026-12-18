// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// DOMAIN_OF_HELL, terrain step (tcpd/hooks/level/DomainOfHell.kt): an Aqua Brew next to the entrance, the burnable
// floor of the entrance room turns to water, and all grass is set on fire (the hero's GrassIgniter keeps it so).
// The fork placed two Aqua Brews, one through the list of items near the entrance and one more by itself; the rule
// says one, so only the first is kept. The Blackjack shop, made anew at each visit, gets none (else each visit would
// give a free brew); it has no grass or burnable floor.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.AquaBrew;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Point;

public final class DomainOfHell {

	private DomainOfHell(){}

	public static final int FIRE = 4;

	public static void apply(Level level){
		TcLevelGen.guaranteedNearEntrance.add(new AquaBrew());
		LevelTransition transition = level.getTransition(LevelTransition.Type.REGULAR_ENTRANCE);
		if (transition != null && level instanceof RegularLevel){
			int entrance = transition.cell();
			Room room = ((RegularLevel) level).room(entrance);
			if (room != null){
				for (Point p : room.getPoints()){
					int pos = level.pointToCell(p);
					if (pos != entrance && pos >= 0 && pos < level.length() && level.flamable[pos] && !level.solid[pos]){
						Level.set(pos, Terrain.WATER, level);
					}
				}
			}
		}
		igniteAllGrass(level);
	}

	//every grass cell that isn't burning yet catches fire. A fire made while the hero is on the level joins the
	//turns and the scene (the fork left a new fire out of both, so it waited for the next visit).
	public static void igniteAllGrass(Level level){
		Blob before = level.blobs.get(Fire.class);
		for (int i = 0; i < level.length(); i++){
			int t = level.map[i];
			if (t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS){
				Blob fire = level.blobs.get(Fire.class);
				if (fire == null || fire.cur == null || fire.cur[i] <= 0){
					Blob.seed(i, FIRE, Fire.class, level);
				}
			}
		}
		Blob after = level.blobs.get(Fire.class);
		if (before == null && after != null && level == Dungeon.level){
			GameScene.add(after);
		}
	}
}

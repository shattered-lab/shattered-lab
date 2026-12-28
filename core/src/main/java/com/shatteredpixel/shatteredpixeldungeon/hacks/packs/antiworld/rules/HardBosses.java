/* Adapted from Antiworld Pixel Dungeon by artstrnv-code (GPL-3.0-or-later). */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

public final class HardBosses {

	private HardBosses(){}

	public static class Cadence extends CounterBuff {}

	public static boolean step(Mob boss, int interval){
		if (!ModRules.on(AntiworldRules.HARD) || boss.paralysed > 0 || !boss.isAlive()
				|| boss.state != boss.HUNTING) return false;
		Cadence timer = Buff.count(boss, Cadence.class, 1);
		if (timer == null || timer.count() < interval) return false;
		timer.detach();
		return true;
	}

	public static boolean tengu(Tengu boss){
		return boss.getClass() == Tengu.class && Dungeon.level instanceof PrisonBossLevel && step(boss, 4);
	}

	public static boolean dm(DM300 boss){
		if (boss.getClass() != DM300.class || !(Dungeon.level instanceof CavesBossLevel)
				|| Dungeon.hero() == null || !Dungeon.hero().isAlive() || !step(boss, 5)) return false;
		if (Random.Int(2) == 0){
			if (Dungeon.hero().sprite != null) Dungeon.hero().sprite.burst(0xB8E8FF, 12);
			Dungeon.hero().damage(Random.NormalIntRange(12, 20), boss);
			if (!Dungeon.hero().isAlive()) Dungeon.fail(boss);
		} else if (boss.pos != Dungeon.hero().pos) {
			Ballistica ray = new Ballistica(boss.pos, Dungeon.hero().pos, Ballistica.STOP_TARGET);
			Level level = Dungeon.level;
			int destination = boss.pos;
			for (int cell : ray.subPath(1, Math.min(ray.dist, 5))){
				if (!level.insideMap(cell) || AntiworldRules.transitionAt(level, cell) || cell == level.entrance() || cell == level.exit()) break;
				int x = cell % level.width(), y = cell / level.width();
				if (x < 3 || y <= CavesBossLevel.gate.bottom || x >= level.width()-3 || y >= level.height()-3) break;
				if (level.map[cell] == Terrain.WALL || level.map[cell] == Terrain.WALL_DECO) {
					Level.set(cell, Terrain.EMPTY_DECO);
					GameScene.updateMap(cell);
				}
				if (level.solid[cell] || level.pit[cell]) break;
				Char character = Actor.findChar(cell);
				if (character != null) {
					if (Party.isHero(character)){
						character.damage(Random.NormalIntRange(15, 24), boss);
						if (!character.isAlive()) Dungeon.fail(boss);
					}
					break;
				}
				if (level.openSpace[cell]) destination = cell;
			}
			if (destination != boss.pos){
				if (boss.sprite != null) boss.sprite.move(boss.pos, destination);
				boss.move(destination, false);
			}
			Dungeon.observe();
		}
		return true;
	}
}

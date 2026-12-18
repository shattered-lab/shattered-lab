/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfSupernova: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: blows up every visible enemy and the ground under your feet, without hurting you. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfSupernova extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_SUPERNOVA;
	}

	@Override
	public void apply(Hero hero) {
		for (Mob mob : Pantry.visibleHostiles()) {
			explode(mob.pos, hero);
		}
		explode(hero.pos, hero);
		GLog.i(Messages.get(this, "boom"));
	}

	private void explode(int cell, Char immune) {
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.center(cell).burst(BlastParticle.FACTORY, 30);
		}
		ArrayList<Char> affected = new ArrayList<>();
		boolean terrainAffected = false;
		for (int n : PathFinder.NEIGHBOURS9) {
			int c = cell + n;
			if (c < 0 || c >= Dungeon.level.length()) continue;
			if (Dungeon.level.heroFOV[c]) {
				CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
			}
			if (Dungeon.level.flamable[c]) {
				Dungeon.level.destroy(c);
				com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateMap(c);
				terrainAffected = true;
			}
			Heap heap = Dungeon.level.heaps.get(c);
			if (heap != null) heap.explode();
			Char ch = Actor.findChar(c);
			if (ch != null) affected.add(ch);
		}
		for (Char ch : affected) {
			if (ch == immune || ch.alignment == Char.Alignment.ALLY) continue;
			int minDmg = ch.pos == cell ? Dungeon.scalingDepth() + 5 : 1;
			int maxDmg = 10 + Dungeon.scalingDepth() * 2;
			int dmg = Random.NormalIntRange(minDmg, maxDmg) - ch.drRoll();
			if (dmg > 0) {
				ch.damage(dmg, this);
			}
		}
		if (terrainAffected) Dungeon.observe();
	}

	@Override
	public int value() {
		return 60 * quantity;
	}

	@Override
	public int energyVal() {
		return 12 * quantity;
	}
}

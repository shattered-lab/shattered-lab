/*
 * Shattered Lab, content pack "Magic Ling: items".
 * Explosion: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//sometimes blows up under the attacker, hurting everything around it except the wearer
public class Explosion extends Armor.Glyph {

	private static ItemSprite.Glowing ORANGE_RED = new ItemSprite.Glowing(0xFF3300);

	@Override
	public int proc(Armor armor, Char attacker, Char defender, int damage) {
		int level = Math.max(0, armor.buffedLvl());
		if (Random.Int(level / 2 + 10) >= 9){
			explode(attacker.pos, defender);
		}
		return damage;
	}

	private void explode(int cell, Char defender){
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		if (Dungeon.level.heroFOV[cell]){
			CellEmitter.center(cell).burst(BlastParticle.FACTORY, 30);
		}
		boolean terrainAffected = false;
		for (int n : PathFinder.NEIGHBOURS9){
			int c = cell + n;
			if (c < 0 || c >= Dungeon.level.length()) continue;
			if (Dungeon.level.heroFOV[c]){
				CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
			}
			if (Dungeon.level.flamable[c]){
				Dungeon.level.destroy(c);
				GameScene.updateMap(c);
				terrainAffected = true;
			}
			Heap heap = Dungeon.level.heaps.get(c);
			if (heap != null) heap.explode();
			Char ch = Actor.findChar(c);
			if (ch != null && ch != defender){
				//those not at the center of the blast take damage less consistently
				int minDamage = c == cell ? Dungeon.depth + 5 : 1;
				int maxDamage = 10 + Dungeon.depth * 2;
				int dmg = Random.NormalIntRange(minDamage, maxDamage) - ch.drRoll();
				if (dmg > 0) ch.damage(dmg, this);
				if (Party.isHero(ch) && !ch.isAlive()) Dungeon.fail(Bomb.class);
			}
		}
		if (terrainAffected) Dungeon.observe();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return ORANGE_RED;
	}
}

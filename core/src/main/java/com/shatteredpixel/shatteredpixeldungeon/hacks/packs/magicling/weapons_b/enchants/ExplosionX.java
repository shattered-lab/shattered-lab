/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * ExplosionX: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3). A weapon enchantment that blows up the target's
 * surroundings without hurting the wielder. The fork's glyph combo is not ported.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b.enchants;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class ExplosionX extends Weapon.Enchantment {

	private static ItemSprite.Glowing ORANGERED = new ItemSprite.Glowing( 0xFF3300 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		//lvl 0 - 33%, lvl 1 - 50%, lvl 2 - 60%
		int level = Math.max( 0, weapon.buffedLvl() );
		if (Random.Float() < (level + 1f) / (level + 3f) * procChanceMultiplier( attacker )) {
			explode( defender.pos, attacker );
		}
		return damage;
	}

	public void explode( int cell, Char attacker ) {
		Sample.INSTANCE.play( Assets.Sounds.BLAST );
		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.center( cell ).burst( BlastParticle.FACTORY, 30 );
		}
		boolean terrainAffected = false;
		for (int n : PathFinder.NEIGHBOURS9) {
			int c = cell + n;
			if (c < 0 || c >= Dungeon.level.length()) continue;
			if (Dungeon.level.heroFOV[c]) {
				CellEmitter.get( c ).burst( SmokeParticle.FACTORY, 4 );
			}
			if (Dungeon.level.flamable[c]) {
				Dungeon.level.destroy( c );
				GameScene.updateMap( c );
				terrainAffected = true;
			}
			Heap heap = Dungeon.level.heaps.get( c );
			if (heap != null) heap.explode();
			Char ch = Actor.findChar( c );
			if (ch != null && ch != attacker) {
				//those not at the centre of the blast take damage less consistently
				int minDamage = c == cell ? Dungeon.depth + 5 : 1;
				int maxDamage = 10 + Dungeon.depth * 2;
				int dmg = Random.NormalIntRange( minDamage, maxDamage ) - ch.drRoll();
				if (dmg > 0) ch.damage( dmg, this );
			}
		}
		if (terrainAffected) Dungeon.observe();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return ORANGERED;
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * Artillerist: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//"Dwarven Gunner": marks a cell with a telegraphed mark, then shells it with a mortar
public class Artillerist extends Mob {

	{
		spriteClass = GoldSprites.ArtilleristSprite.class;

		HP = HT = 100;
		defenseSkill = 22;

		EXP = 9;
		maxLvl = 20;

		properties.add( Property.UNDEAD );

		loot = Generator.Category.SCROLL;
		lootChance = 0.1f;
	}

	private boolean targeting = false;
	private int targetingPos = -1;
	private int cellToFire = -1;

	@Override
	protected boolean canAttack( Char enemy ) {
		//moving cancels the aim
		if (targeting && targetingPos != pos) targeting = false;
		return new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 25, 45 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 26;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 4, 8 );
	}

	public void onZapComplete( int cell ) {
		zap( cell );
		next();
	}

	private void zap( int cell ) {
		spend( 1f );
		Invisibility.dispel( this );

		int dmg = Random.NormalIntRange( 25, 35 );
		dmg = Math.round( dmg * AscensionChallenge.statModifier( this ) );

		CellEmitter.get( cell ).burst( SmokeParticle.FACTORY, 4 );
		int[] area = new int[PathFinder.NEIGHBOURS4.length + 1];
		area[0] = cell;
		for (int i = 0; i < PathFinder.NEIGHBOURS4.length; i++) {
			area[i + 1] = cell + PathFinder.NEIGHBOURS4[i];
		}
		for (int c : area) {
			if (c < 0 || c >= Dungeon.level.length()) continue;
			if (c != cell) CellEmitter.get( c ).burst( BlastParticle.FACTORY, 20 );
			Char ch = Actor.findChar( c );
			if (ch != null && ch != this) {
				ch.damage( dmg, new Bomb() );
			}
		}
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )) {
			targeting = false;
			return super.doAttack( enemy );
		}

		if (!targeting) {
			//take aim: the mark shows where the shell will land
			targeting = true;
			targetingPos = pos;
			cellToFire = enemy.pos;
			GameScene.targetedCell( cellToFire, attackDelay() );
			for (int c : PathFinder.NEIGHBOURS4) {
				GameScene.targetedCell( cellToFire + c, attackDelay() );
			}
			if (sprite instanceof GoldSprites.ArtilleristSprite) {
				((GoldSprites.ArtilleristSprite) sprite).targeting( cellToFire );
			}
			spend( attackDelay() );
			return true;
		}

		//fire at the marked cell
		targeting = false;
		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( cellToFire );
			return false;
		} else {
			zap( cellToFire );
			return true;
		}
	}
}

/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/ImpQueen.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;

//tier 5 tank: its magic bolt turns an enemy (not a boss) into an imp loyal to her, then she needs a long
//rest (MorphTimer) and fights in melee meanwhile. Rank III makes no imps, the enemy just vanishes.
public class ImpQueen extends Minion {

	{
		spriteClass = MinionSprites.ImpQueenSprite.class;
		isTanky = true;
		flying = true;

		properties.add(Property.DEMONIC);
	}

	//per rank: turns before the next transformation; the imp's damage and HP (ranks I and II)
	public static final int[] COOLDOWN = {300, 200, 150};
	public static final int[][] IMP_DAMAGE = {{25, 35}, {5, 20}};
	public static final int[] IMP_HP = {50, 20};

	static int r(int lvl){
		return Math.max(0, Math.min(2, lvl));
	}

	@Override
	protected boolean canAttack(Char enemy){
		if (buff(MorphTimer.class) == null) return AllyBolt.clearShot(this, enemy);
		return super.canAttack(enemy);
	}

	@Override
	protected boolean act(){
		MorphTimer t = buff(MorphTimer.class);
		if (t != null && sprite != null && Dungeon.level.heroFOV[pos]){
			int left = (int) t.cooldown() + 1;
			if (left % 10 == 0 || left <= 5) sprite.showStatus(CharSprite.NEUTRAL, Integer.toString(left));
		}
		return super.act();
	}

	@Override
	public void die(Object cause){
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof Imp && m.isAlive()) m.die(null);
		}
		super.die(cause);
	}

	@Override
	protected boolean doAttack(Char enemy){
		if (buff(MorphTimer.class) != null) return super.doAttack(enemy);
		if (sprite != null && (sprite.visible || enemy.sprite.visible)){
			sprite.zap(enemy.pos);
			return false;
		}
		zap();
		return true;
	}

	public void onZapComplete(){
		zap();
		next();
	}

	//bosses and their kin resist the transformation
	public static boolean canMorph(Char ch){
		return ch.alignment == Char.Alignment.ENEMY && !Char.hasProp(ch, Property.BOSS)
				&& !Char.hasProp(ch, Property.MINIBOSS) && !Char.hasProp(ch, Property.BOSS_MINION);
	}

	private void zap(){
		spend(attackDelay());
		if (enemy == null || !enemy.isAlive()) return;
		if (hit(this, enemy, true) && canMorph(enemy)){
			morph(enemy);
		} else if (enemy.sprite != null){
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
	}

	//the enemy leaves the level without dying (no loot, no death effects; it counts as slain, as in the fork),
	//and at ranks I and II an imp takes its place
	public void morph(Char target){
		Buff.append(this, MorphTimer.class, COOLDOWN[r(lvl())]);
		int cell = target.pos;
		target.destroy();
		if (target.sprite != null) target.sprite.die();
		if (Dungeon.level.heroFOV[cell]) Sample.INSTANCE.play(Assets.Sounds.CHARMS);

		int r = r(lvl());
		if (r < 2){
			Imp imp = new Imp();
			imp.stats.minDamage = IMP_DAMAGE[r][0];
			imp.stats.maxDamage = IMP_DAMAGE[r][1];
			imp.stats.strength = stats.strength;
			imp.stats.lvl = stats.lvl;
			imp.setMaxHP(IMP_HP[r]);
			imp.pos = cell;
			GameScene.add(imp);
			ScrollOfTeleportation.appear(imp, cell);
			CellEmitter.center(cell).burst(MagicMissile.WardParticle.UP, 12);
		}
	}

	//the rest the queen needs after a transformation
	public static class MorphTimer extends FlavourBuff {
	}
}

/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/GnollHunter.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//tier 3 ranged minion: throws darts that ignore armor, never fights in melee and runs from enemies next to it
public class GnollHunter extends Minion {

	{
		spriteClass = MinionSprites.GnollHunterSprite.class;
		stats.baseDefense = 3;
		independenceRange = 12;
	}

	//attack delay per rank
	public static final float[] DELAY = {1f, 0.66f, 0.30f};

	//running from an enemy next to it, at twice that enemy's speed
	private boolean kiting = false;

	@Override
	protected boolean canAttack(Char enemy){
		return !Dungeon.level.adjacent(pos, enemy.pos) && AllyBolt.clearShot(this, enemy);
	}

	//the fork's hunter ran from every enemy it hunted; here only from one next to it, so that an enemy out of
	//its line of fire is approached instead of fled from
	@Override
	protected boolean getCloser(int target){
		if (state == HUNTING && enemy != null && enemy.isAlive() && Dungeon.level.adjacent(pos, enemy.pos)){
			kiting = true;
			return getFurther(enemy.pos);
		}
		kiting = false;
		return super.getCloser(target);
	}

	@Override
	public float speed(){
		float speed = super.speed();
		if (kiting && enemy != null) speed *= 2 * enemy.speed();
		return speed;
	}

	@Override
	public float attackDelay(){
		return super.attackDelay() * DELAY[Math.max(0, Math.min(2, lvl()))];
	}

	@Override
	public boolean attack(Char enemy, float dmgMulti, float dmgBonus, float accMulti){
		if (enemy != null && !Dungeon.level.adjacent(pos, enemy.pos)) return shoot(enemy, dmgMulti, dmgBonus, accMulti);
		return super.attack(enemy, dmgMulti, dmgBonus, accMulti);
	}

	//the fork's darts ignored armor (its IGNORE_ARMOR property). The game's Char.attack always rolls the
	//target's armor, so the dart's hit is a short Char.attack of its own without the armor roll
	private boolean shoot(Char enemy, float dmgMulti, float dmgBonus, float accMulti){
		boolean visible = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos];
		if (enemy.isInvulnerable(getClass())){
			if (visible && enemy.sprite != null){
				enemy.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Char.class, "invulnerable"));
			}
			return false;
		}
		if (!hit(this, enemy, accMulti, false)){
			if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
			if (visible) Sample.INSTANCE.play(Assets.Sounds.MISS);
			return false;
		}
		float dmg = damageRoll() * dmgMulti + dmgBonus;
		if (buff(Weakness.class) != null) dmg *= 0.67f;
		int effective = enemy.defenseProc(this, Math.round(dmg));
		if (effective >= 0){
			if (enemy.buff(Vulnerable.class) != null) effective = Math.round(effective * 1.33f);
			effective = attackProc(enemy, effective);
		}
		if (visible) Sample.INSTANCE.play(Assets.Sounds.HIT, 1, Random.Float(0.87f, 1.15f));
		if (!enemy.isAlive()) return true;
		enemy.damage(Math.max(0, effective), this);
		if (enemy.sprite != null){
			enemy.sprite.bloodBurstA(sprite.center(), effective);
			enemy.sprite.flash();
		}
		return true;
	}
}

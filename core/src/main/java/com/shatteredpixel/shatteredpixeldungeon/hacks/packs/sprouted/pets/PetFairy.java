/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the two fairies (actors/mobs/pets/Fairy, SugarplumFairy). They fly and strike from range with lightning
 * for double damage (half as strong again on a target in water), every 0.5 turns up close. When their
 * sparkle is ready they heal the hero standing next to them.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public abstract class PetFairy extends PET {

	{
		flying = true;
	}

	//a lightning strike's damage on a target: half as strong again in water, unless it flies
	static int lightning(Char enemy, int dmg){
		if (Dungeon.level.water[enemy.pos] && !enemy.flying) dmg = (int) (dmg * 1.5f);
		return dmg;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(defenseSkill / 2, defenseSkill);
	}

	@Override
	protected float regenChance() {
		return 0.2f;
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * 0.5f;
	}

	@Override
	protected boolean zapsAtRange() {
		return true;
	}

	@Override
	protected boolean zapsAtOnce() {
		return true;
	}

	@Override
	protected float timeToZap() {
		return 2f;
	}

	@Override
	protected void onReady() {
		GLog.w(Messages.get(PetFairy.class, "ready"));
	}

	//the fairy's sparkle: a chance each turn, while it is ready and next to the hero
	protected abstract boolean blesses();

	@Override
	protected void eachTurn() {
		if (cooldown == 0 && Dungeon.hero.isAlive() && Dungeon.level.adjacent(pos, Dungeon.hero.pos) && blesses()){
			int bless = Random.Int(level * level);
			Scorpion.heal(Dungeon.hero, bless);
			gifts();
		}
	}

	//the sugarplum fairy's gifts
	protected void gifts(){
	}

	@Override
	protected void zap() {
		//the fork resets the cooldown on every zap, so a fairy that fights does not heal
		cooldown = COOLDOWN;
		yell(Messages.get(PetFairy.class, "zap"));
		Char enemy = this.enemy;
		if (enemy == null) return;
		if (hit(this, enemy, true)){
			int dmg = lightning(enemy, damageRoll() * 2);
			enemy.damage(dmg, new DM100.LightningBolt());
			if (enemy.sprite != null){
				enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
				enemy.sprite.flash();
			}
		} else if (enemy.sprite != null){
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
	}

	@Override
	public boolean eats(Object food) {
		return PetFood.berry(food);
	}
}

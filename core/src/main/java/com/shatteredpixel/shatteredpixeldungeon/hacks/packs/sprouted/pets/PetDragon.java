/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the five dragons (actors/mobs/pets/RedDragon, GreenDragon, VioletDragon, BlueDragon, ShadowDragon).
 * They fly. While the breath is cooling down they bite; once it is ready they breathe at the first enemy
 * in a clear line, for double damage (triple for the shadow dragon) and the colour's effect, and the
 * cooldown starts again.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

public abstract class PetDragon extends PET {

	{
		flying = true;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(HT / 5, HT / 2);
	}

	//the breath is a bolt from range once it is ready
	@Override
	protected boolean zapsAtRange() {
		return cooldown == 0;
	}

	protected int breathMultiplier(){
		return 2;
	}

	protected String roar(){
		return Messages.get(PetDragon.class, "roar");
	}

	//the colour's effect on a breath that hit, after its damage
	protected void breathEffect(Char enemy, int dmg){
	}

	//the breath's damage source
	protected Object breathSource(){
		return this;
	}

	@Override
	protected void zap() {
		cooldown = COOLDOWN;
		yell(roar());
		Char enemy = this.enemy;
		if (enemy == null) return;
		if (hit(this, enemy, true)){
			int dmg = breathDamage(enemy);
			enemy.damage(dmg, breathSource());
			breathEffect(enemy, dmg);
		} else if (enemy.sprite != null){
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
	}

	protected int breathDamage(Char enemy){
		return damageRoll() * breathMultiplier();
	}

	@Override
	public boolean eats(Object food) {
		return PetFood.meat(food);
	}
}

/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/SoulFlame.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

//the scroll of soul energy's minion: takes all the hero's attunement, shoots frost bolts that ignore armor
//(damage by the hero's level) and fades by 1 HP every turn
public class SoulFlame extends Minion {

	{
		spriteClass = MinionSprites.SoulFlameSprite.class;
		viewDistance = 8;
		flying = true;

		properties.add(Property.INORGANIC);
	}

	public static int minDamage(int heroLevel){
		return heroLevel;
	}

	public static int maxDamage(int heroLevel){
		return Math.round(heroLevel * 1.25f);
	}

	//20 HP (turns) for every point of attunement
	public static int hp(float attunement){
		return Math.max(1, Math.round(attunement * 20));
	}

	@Override
	protected boolean canAttack(Char enemy){
		return AllyBolt.clearShot(this, enemy);
	}

	@Override
	protected boolean act(){
		HP--;
		if (!isAlive()){
			die(null);
			return true;
		}
		return super.act();
	}

	@Override
	protected boolean doAttack(Char enemy){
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

	private void zap(){
		spend(attackDelay());
		if (enemy == null || !enemy.isAlive()) return;
		if (hit(this, enemy, true)){
			enemy.damage(damageRoll(), this);
		} else if (enemy.sprite != null){
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
	}

	@Override
	public String description(){
		return Messages.get(this, "desc", stats.minDamage, stats.maxDamage, HP) + "\n\n" + stats.describe(this);
	}
}

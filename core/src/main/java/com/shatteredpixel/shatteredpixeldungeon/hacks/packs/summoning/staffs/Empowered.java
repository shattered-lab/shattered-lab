/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/buffs/Empowered.java). The fork put its effects into Char and Mob for every ally; here only the
 * pack's minions read it (Minion, StationaryMinion), so the game's code is not changed.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

//a summon inspired by the scroll of attunement: moves and attacks 1.35 times as fast, takes 35% less damage
public class Empowered extends FlavourBuff {

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	public static final float DURATION = 10f;
	public static final float SPEED = 1.35f;
	public static final float DAMAGE_TAKEN = 0.65f;

	public static float speed(Char ch){
		return ch.buff(Empowered.class) != null ? SPEED : 1f;
	}

	public static int damageTaken(Char ch, int dmg){
		return ch.buff(Empowered.class) != null && dmg > 0 ? Math.round(dmg * DAMAGE_TAKEN) : dmg;
	}

	@Override
	public int icon(){
		return BuffIndicator.WEAPON;
	}

	@Override
	public float iconFadePercent(){
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", dispTurns());
	}
}

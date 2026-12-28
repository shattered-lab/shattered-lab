/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/Minion.java; its ally AI was "ported from DriedRose.java").
 *
 * A minion summoned by a staff. Built on the game's DirectableAlly: it follows the hero, defends a cell or
 * attacks an enemy when ordered (the staff's COMMAND action), and goes down and up the stairs with the hero
 * from anywhere on the floor (Mob.holdAllies). Its numbers come from the staff (MinionStats).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.Empowered;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public abstract class Minion extends DirectableAlly implements Summon {

	//saved by name, keep the names
	public enum MinionClass {
		DEFENSE, MELEE, MAGIC, RANGE, SUPPORT
	}

	public final MinionStats stats = new MinionStats();

	//attacks only enemies this close to the hero (or to the cell it defends), unless ordered to
	public int independenceRange = 8;

	//a tank draws the attacks of the enemies that see it; the hero can have one tank at a time
	public boolean isTanky = false;

	//an enemy the hero ordered this minion to attack: chased beyond the independence range
	private int orderedTarget = -1;

	{
		HP = HT = 10;
		//scaled by the hero's evasion in defenseSkill()
		defenseSkill = 1;

		//summoned minions can't be turned into the hero's allies of another kind
		immunities.add(AllyBuff.class);
	}

	@Override
	public MinionStats stats(){
		return stats;
	}

	//rank of the staff that summoned it: 0, 1, 2
	public int lvl(){
		return stats.lvl;
	}

	public void setMaxHP(int hp){
		HP = HT = hp;
	}

	@Override
	public String name(){
		return stats.name(super.name());
	}

	@Override
	public int damageRoll(){
		return stats.damageRoll();
	}

	@Override
	public int drRoll(){
		return super.drRoll() + stats.drRoll();
	}

	@Override
	public int attackSkill(Char target){
		return stats.attackSkill(summoner());
	}

	@Override
	public int defenseSkill(Char enemy){
		return Math.round(super.defenseSkill(enemy) * stats.evasion(summoner()));
	}

	@Override
	public float attackDelay(){
		return super.attackDelay() * stats.delayFactor() / Empowered.speed(this);
	}

	//the scroll of attunement's Empowered: 35% less damage
	@Override
	public void damage(int dmg, Object src){
		super.damage(Empowered.damageTaken(this, dmg), src);
	}

	@Override
	public float speed(){
		float speed = super.speed() / stats.delayFactor() * Empowered.speed(this);
		//moves 2 tiles at a time when returning to the hero
		if (state == WANDERING && defendingPos == -1
				&& summoner() != null && Dungeon.level.distance(pos, summoner().pos) > 1){
			speed *= 2;
		}
		return speed;
	}

	@Override
	public int attackProc(Char enemy, int damage){
		damage = super.attackProc(enemy, damage);
		return stats.proc(this, enemy, damage);
	}

	@Override
	protected Char chooseEnemy(){
		Char enemy = super.chooseEnemy();
		//an enemy the hero ordered it to attack stays its target while it is in sight, even when the game's
		//allies would leave it alone (asleep, passive) or it can't be hit right now (a slime waits out its paralysis)
		if (enemy == null && orderedTarget != -1){
			Actor a = Actor.findById(orderedTarget);
			if (a instanceof Char && ((Char) a).isAlive() && ((Char) a).alignment == Alignment.ENEMY
					&& fieldOfView != null && fieldOfView[((Char) a).pos]){
				return (Char) a;
			}
		}
		if (enemy == null || Party.isHero(enemy) || summoner() == null) return enemy;
		//fleeing from something: always knows what it flees from
		if (buff(Terror.class) != null || buff(Dread.class) != null) return enemy;
		if (enemy.id() == orderedTarget) return enemy;

		//never wanders off after things far from the hero or from the cell it defends
		int from = defendingPos != -1 ? defendingPos : summoner().pos;
		if (Dungeon.level.distance(enemy.pos, from) > independenceRange) return null;
		return enemy;
	}

	@Override
	public void targetChar(Char ch){
		super.targetChar(ch);
		orderedTarget = ch.id();
	}

	@Override
	public void followHero(){
		super.followHero();
		orderedTarget = -1;
	}

	@Override
	public void defendPos(int cell){
		super.defendPos(cell);
		orderedTarget = -1;
	}

	@Override
	protected boolean act(){
		if (isTanky && isAlive()) taunt();
		return super.act();
	}

	//enemies hunting in sight of a tank go for the tank (the fork changed Mob.chooseEnemy for this)
	protected void taunt(){
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob.alignment == Alignment.ENEMY && mob.isAlive() && mob.state == mob.HUNTING
					&& mob.fieldOfView != null && pos < mob.fieldOfView.length && mob.fieldOfView[pos]
					&& Dungeon.level.distance(pos, mob.pos) <= independenceRange
					&& !mob.isCharmedBy(this)){
				mob.aggro(this);
			}
		}
	}

	@Override
	public void die(Object cause){
		super.die(cause);
		BuffIndicator.refreshHero();
	}

	@Override
	public String description(){
		return super.description() + "\n\n" + stats.describe(this);
	}

	private static final String ORDERED = "ordered_target";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		stats.store(bundle);
		bundle.put(ORDERED, orderedTarget);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		stats.restore(bundle);
		orderedTarget = bundle.contains(ORDERED) ? bundle.getInt(ORDERED) : -1;
	}
}

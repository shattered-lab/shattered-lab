/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/stationary/StationaryMinion.java).
 *
 * A sentry summoned on a chosen cell (StationaryStaff). It never moves and stays on its floor when the hero
 * leaves: unlike Minion it is not a DirectableAlly and not an "intelligent" ally, so Mob.holdAllies leaves it
 * behind, and its attunement is free again on the next floor. The hero can tap it to dismiss it, and the
 * staffs' COMMAND on an enemy makes it shoot that enemy.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.Empowered;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

public abstract class StationaryMinion extends Mob implements Summon {

	public final MinionStats stats = new MinionStats();

	{
		HP = HT = 10;
		defenseSkill = 1;
		EXP = 0;
		maxLvl = -2;

		alignment = Alignment.ALLY;
		//not intelligent: Mob.holdAllies does not take it to another floor
		intelligentAlly = false;
		state = WANDERING;
		viewDistance = 6;

		properties.add(Property.IMMOVABLE);
		immunities.add(AllyBuff.class);
	}

	@Override
	public MinionStats stats(){
		return stats;
	}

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
	protected boolean getCloser(int target){
		return false;
	}

	@Override
	protected boolean getFurther(int target){
		return false;
	}

	@Override
	public void beckon(int cell){
		//sentries stay put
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
	public int attackProc(Char enemy, int damage){
		damage = super.attackProc(enemy, damage);
		return stats.proc(this, enemy, damage);
	}

	//an enemy the hero ordered it to shoot (the staff's COMMAND): its target while in sight, even when the
	//game's allies would leave it alone (a passive one)
	private int orderedTarget = -1;

	public void targetChar(Char ch){
		orderedTarget = ch.id();
		aggro(ch);
	}

	public void clearOrder(){
		orderedTarget = -1;
	}

	@Override
	protected Char chooseEnemy(){
		if (orderedTarget != -1){
			Actor a = Actor.findById(orderedTarget);
			if (!(a instanceof Char) || !((Char) a).isAlive()){
				orderedTarget = -1;
			} else if (((Char) a).alignment == Alignment.ENEMY && fieldOfView != null && fieldOfView[((Char) a).pos]){
				return (Char) a;
			}
		}
		return super.chooseEnemy();
	}

	@Override
	public boolean interact(Char c){
		if (!Party.isHero(c)) return true;
		Game.runOnRenderThread(() -> GameScene.show(new WndOptions(
				Messages.get(StationaryMinion.class, "dismiss_title"),
				Messages.get(StationaryMinion.class, "dismiss_body"),
				Messages.get(StationaryMinion.class, "dismiss_confirm"),
				Messages.get(StationaryMinion.class, "dismiss_cancel")){
			@Override
			protected void onSelect(int index){
				if (index == 0 && isAlive()) die(null);
			}
		}));
		return true;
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

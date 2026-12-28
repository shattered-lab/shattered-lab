/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later),
 * a fork of Shattered Pixel Dungeon 0.2.4c (actors/mobs/Tower.java).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew.DewDraw;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew.RedDewdrop;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew.YellowDewdrop;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.BrokenRobot;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class SproutedTower extends Mob {

	{
		spriteClass = SproutedMachinesSprites.Tower.class;
		//Initialize at placement, not while restoring a save or listing the monster.
		HP = HT = 300;
		defenseSkill = 0;
		EXP = 25;
		maxLvl = 30;
		state = PASSIVE;
		loot = RedDewdrop.class;
		lootChance = 1f;
		properties.add(Property.INORGANIC);
		properties.add(Property.IMMOVABLE);
		resistances.add(Grim.class);
		resistances.add(Electricity.class);
		immunities.add(ToxicGas.class);
		immunities.add(Terror.class);
		immunities.add(ConfusionGas.class);
	}

	private int placedDepth;

	public void place(int depth){
		placedDepth = depth;
		HP = HT = 300 + depth*Random.NormalIntRange(2, 5);
	}

	@Override public void beckon(int cell){}
	@Override public int damageRoll(){ return 0; }
	@Override public int attackSkill(Char target){ return 0; }
	@Override public int drRoll(){ return 10; }
	@Override public boolean add(Buff buff){ return false; }

	@Override
	public void damage(int damage, Object source){
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) mob.beckon(Dungeon.hero().pos);
		GLog.w(Messages.get(this, "alert"));
		CellEmitter.center(pos).start(Speck.factory(Speck.SCREAM), 0.3f, 3);
		SpatialSound.play(Assets.Sounds.CHALLENGE, pos);
		super.damage(damage, source);
	}

	@Override
	protected boolean act(){
		switch (Random.Int(4)){
			case 1:
				for (Mob mob : Dungeon.level.mobs){
					if (mob == this || !(mob instanceof SproutedTower) || mob.sprite == null) continue;
					mob.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
					mob.sprite.flash();
				}
				break;
			case 2:
				if (Dungeon.level.mobs.size() < 10){
					printRobots();
					GLog.n(Messages.get(this, "print"));
				}
				break;
		}
		return super.act();
	}

	void printRobots(){
		for (int offset : PathFinder.NEIGHBOURS4){
			int cell = pos + offset;
			if (!Dungeon.level.insideMap(cell) || !Dungeon.level.passable[cell] || Actor.findChar(cell) != null) continue;
			BrokenRobot robot = new BrokenRobot();
			robot.pos = cell;
			GameScene.add(robot, 2f);
		}
	}

	private void explode(){
		SpatialSound.play(Assets.Sounds.BLAST, pos);
		if (Dungeon.level.heroFOV[pos]) CellEmitter.center(pos).burst(BlastParticle.FACTORY, 30);
		boolean changed = false;
		for (int offset : PathFinder.NEIGHBOURS8){
			int cell = pos + offset;
			if (!Dungeon.level.insideMap(cell)) continue;
			if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(SmokeParticle.FACTORY, 4);
			if (Dungeon.level.flamable[cell]){
				Dungeon.level.destroy(cell);
				GameScene.updateMap(cell);
				changed = true;
			}
			Char ch = Actor.findChar(cell);
			if (ch != null){
				int damage = Random.NormalIntRange(1, 10 + placedDepth*2) - Random.Int(ch.drRoll());
				if (damage > 0) ch.damage(damage, this);
				if (Party.isHero(ch) && !ch.isAlive()) Dungeon.fail(this);
			}
		}
		if (changed) Dungeon.observe();
	}

	@Override
	public void die(Object cause){
		super.die(cause);
		explode();
		SproutedDM300Level.onMachineDeath(this);
		if (DewDraw.drawing()){
			SpatialSound.play(Assets.Sounds.BLAST, pos);
			for (int offset : PathFinder.NEIGHBOURS9){
				int cell = pos + offset;
				if (!Dungeon.level.insideMap(cell) || !Dungeon.level.passable[cell]) continue;
				if (Random.Int(10) == 1) Dungeon.level.drop(new RedDewdrop(), cell).sprite.drop();
				else if (Random.Int(3) == 1) Dungeon.level.drop(new YellowDewdrop(), cell).sprite.drop();
			}
		}
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put("sprouted_tower_depth", placedDepth);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		placedDepth = bundle.getInt("sprouted_tower_depth");
	}
}

/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later),
 * a fork of Shattered Pixel Dungeon 0.2.4c (actors/mobs/DM300.java).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class SproutedDM300 extends Mob {

	private boolean announced;
	{
		spriteClass = SproutedMachinesSprites.DM.class;
		HP = HT = 500;
		EXP = 30;
		maxLvl = 30;
		defenseSkill = 40;
		state = HUNTING;
		loot = CapeOfThorns.class;
		lootChance = 0.333f;
		properties.add(Property.BOSS);
		properties.add(Property.INORGANIC);
		resistances.add(Grim.class);
		immunities.add(ToxicGas.class);
		immunities.add(Terror.class);
	}

	public int towerMultiplier(){
		int multiplier = 1;
		if (Dungeon.level != null){
			for (Mob mob : Dungeon.level.mobs) if (mob instanceof SproutedTower && mob.isAlive()) multiplier++;
		}
		return multiplier;
	}

	@Override public int damageRoll(){ return Random.NormalIntRange(18, 24)*towerMultiplier(); }
	@Override public int attackSkill(Char target){ return 28; }
	@Override public Item createLoot(){ return new CapeOfThorns().identify(); }
	@Override public int drRoll(){ return 10 + 4*towerMultiplier(); }

	@Override
	protected boolean act(){
		GameScene.add(Blob.seed(pos, 30, ToxicGas.class));
		return super.act();
	}

	@Override
	protected boolean canAttack(Char enemy){
		return new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack(Char enemy){
		if (Dungeon.level.adjacent(pos, enemy.pos)) return super.doAttack(enemy);
		boolean visible = sprite != null && (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos]);
		spend(2f);
		if (visible) ((SproutedMachinesSprites.DM) sprite).lightning(enemy.pos, this::next);
		if (hit(this, enemy, true)){
			int damage = Random.Int(10, 22);
			if (Dungeon.level.water[enemy.pos] && !enemy.flying) damage = (int) (damage*1.5f);
			enemy.damage(damage, new Electricity());
			if (enemy.sprite != null){
				enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
				enemy.sprite.flash();
			}
			if (Party.isHero(enemy)){
				Camera.main.shake(2, 0.3f);
				if (!enemy.isAlive()){
					Dungeon.fail(this);
					GLog.n(Messages.get(this, "lightning_killed", name()));
				}
			}
		} else if (enemy.sprite != null){
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
		return !visible;
	}

	@Override
	public void move(int step, boolean travelling){
		int old = pos;
		super.move(step, travelling);
		if (pos == old || pos != step) return;
		if (Dungeon.level.map[step] == Terrain.INACTIVE_TRAP && HP < HT){
			HP += Random.Int(1, HT - HP);
			if (sprite != null) sprite.emitter().burst(ElmoParticle.FACTORY, 5);
			if (Dungeon.level.heroFOV[step] && Dungeon.hero().isAlive()) GLog.n(Messages.get(this, "repair"));
		}
		int cell = step + PathFinder.NEIGHBOURS8[Random.Int(8)];
		if (!Dungeon.level.insideMap(cell)) return;
		if (Dungeon.level.heroFOV[cell]){
			CellEmitter.get(cell).start(Speck.factory(Speck.ROCK), 0.07f, 10);
			Camera.main.shake(3, 0.7f);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			if (Dungeon.level.water[cell]) GameScene.ripple(cell);
			else if (Dungeon.level.map[cell] == Terrain.EMPTY){
				Level.set(cell, Terrain.EMPTY_DECO);
				GameScene.updateMap(cell);
			}
		}
		Char ch = Actor.findChar(cell);
		if (ch != null && ch != this) Buff.prolong(ch, Paralysis.class, 2f);
	}

	@Override
	public void notice(){
		super.notice();
		BossHealthBar.assignBoss(this);
		if (!announced){
			announced = true;
			yell(Messages.get(this, "notice"));
		}
	}

	@Override
	public void die(Object cause){
		super.die(cause);
		SproutedDM300Level.onMachineDeath(this);
		yell(Messages.get(this, "defeated"));
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put("sprouted_dm_announced", announced);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		announced = bundle.getBoolean("sprouted_dm_announced");
		if (announced) BossHealthBar.assignBoss(this);
	}
}

/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later),
 * a fork of Shattered Pixel Dungeon 0.2.4c (actors/mobs/Goo.java).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedClock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items.ActiveMrDestructo;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets.Egg;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.Chainsaw;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.PoisonGoo;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GooSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class SproutedGoo extends Mob {

	{
		HP = HT = 200;
		EXP = 10;
		maxLvl = 30;
		defenseSkill = 12;
		spriteClass = Sprite.class;
		properties.add(Property.BOSS);
		properties.add(Property.DEMONIC);
		properties.add(Property.ACIDIC);
		resistances.add(ToxicGas.class);
		resistances.add(Grim.class);
		resistances.add(ScrollOfPsionicBlast.class);
		immunities.add(Roots.class);
	}

	public static class Sprite extends GooSprite {
		public Sprite(){
			//The fork uses the same dimensions and frame indices, but different pixels.
			texture("sprites/packs/sprouted_bosses/sprouted_goo.png");
			play(idle, true);
		}
	}

	private int pumpedUp;
	private boolean spawnedMini;

	public boolean spawnedMini(){
		return spawnedMini;
	}

	@Override
	public int damageRoll(){
		if (pumpedUp > 0) return Random.NormalIntRange(5, 30);
		return Random.NormalIntRange(2, 12);
	}

	@Override
	public int attackSkill(Char target){
		return pumpedUp > 0 ? 30 : 15;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + 2;
	}

	@Override
	public boolean act(){
		if (Dungeon.level.water[pos] && HP < HT){
			HP++;
			if (sprite != null && sprite.visible) sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
		}
		return super.act();
	}

	@Override
	protected boolean canAttack(Char enemy){
		return pumpedUp > 0 ? Dungeon.level.distance(pos, enemy.pos) <= 2 : super.canAttack(enemy);
	}

	@Override
	public int attackProc(Char enemy, int damage){
		damage = super.attackProc(enemy, damage);
		if (Random.Int(3) == 0){
			Buff.affect(enemy, Ooze.class).set(Ooze.DURATION);
			if (enemy.sprite != null) enemy.sprite.burst(0x000000, 5);
		}
		if (pumpedUp > 0) PixelScene.shake(3, 0.2f);
		return damage;
	}

	@Override
	public void updateSpriteState(){
		super.updateSpriteState();
		if (pumpedUp > 0 && sprite instanceof GooSprite) ((GooSprite) sprite).pumpUp(pumpedUp);
	}

	@Override
	protected boolean doAttack(Char enemy){
		GooSprite goo = (GooSprite) sprite;
		if (pumpedUp == 1){
			goo.pumpUp(++pumpedUp);
			spend(attackDelay());
			return true;
		} else if (pumpedUp >= 2 || Random.Int(3) > 0){
			if (Dungeon.level.heroFOV[pos]){
				if (pumpedUp >= 2) goo.pumpAttack();
				else goo.attack(enemy.pos);
				return false;
			}
			if (pumpedUp >= 2) goo.triggerEmitters();
			attack(enemy);
			spend(attackDelay());
			return true;
		} else {
			goo.pumpUp(++pumpedUp);
			if (Dungeon.level.heroFOV[pos]){
				sprite.showStatus(CharSprite.WARNING, Messages.get(this, "!!!"));
				GLog.n(Messages.get(this, "pumpup"));
			}
			spend(attackDelay());
			return true;
		}
	}

	@Override
	public boolean attack(Char enemy, float dmgMulti, float dmgBonus, float accMulti){
		boolean result = super.attack(enemy, dmgMulti, dmgBonus, accMulti);
		pumpedUp = 0;
		return result;
	}

	@Override
	protected boolean getCloser(int target){
		if (pumpedUp != 0 && sprite != null) sprite.idle();
		pumpedUp = 0;
		return super.getCloser(target);
	}

	@Override
	public void notice(){
		super.notice();
		beginFight();
	}

	private void beginFight(){
		if (!(Dungeon.level instanceof SproutedGooLevel) || alignment != Alignment.ENEMY) return;
		SproutedGooLevel level = (SproutedGooLevel) Dungeon.level;
		if (level.finished()) return;
		if (!BossHealthBar.isAssigned()) BossHealthBar.assignBoss(this);
		level.seal();
		if (spawnedMini) return;
		spawnedMini = true;
		yell(Messages.get(this, "notice"));
		for (int offset : PathFinder.NEIGHBOURS4){
			int cell = pos + offset;
			if (!level.insideMap(cell) || !level.passable[cell] || Actor.findChar(cell) != null) continue;
			PoisonGoo mini = new PoisonGoo();
			mini.pos = cell;
			mini.state = mini.HUNTING;
			GameScene.add(mini, 2f);
		}
	}

	@Override
	public void damage(int damage, Object src){
		beginFight();
		super.damage(damage, src);
		if (Dungeon.level instanceof SproutedGooLevel && Dungeon.level.locked && src != null
				&& !isImmune(src.getClass()) && !isInvulnerable(src.getClass())){
			LockedFloor lock = Dungeon.hero().buff(LockedFloor.class);
			if (lock != null) LockedFloor.addTimeToAll(damage);
		}
	}

	//The fork tries three rewards in order, never stacking them. Buzz is already the ported saw's built-in attack.
	public static Item reward(int month, int wealthBonus){
		float factor = (float) Math.pow(1.1, wealthBonus);
		if (Random.Float() < 0.5f * factor) return new ActiveMrDestructo();
		boolean october = month == SproutedClock.OCTOBER;
		//Both fallback slots are the same item in the fork; preserve the rolls and the one-item result.
		if (Random.Float() >= 0.05f * factor) Random.Float();
		return october ? new Egg() : new Chainsaw();
	}

	@Override
	public void rollToDropLoot(){
		if (Dungeon.level instanceof SproutedGooLevel && !((SproutedGooLevel) Dungeon.level).finished()){
			int wealth = Ring.getBuffedBonus(Dungeon.hero(), RingOfWealth.Wealth.class);
			Dungeon.level.drop(reward(SproutedClock.month(), wealth), pos).sprite.drop();
		}
	}

	@Override
	public void die(Object cause){
		super.die(cause);
		yell(Messages.get(this, "defeated"));
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put("pumpedup", pumpedUp);
		bundle.put("spawned_mini", spawnedMini);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		pumpedUp = bundle.getInt("pumpedup");
		spawnedMini = bundle.getBoolean("spawned_mini");
	}
}

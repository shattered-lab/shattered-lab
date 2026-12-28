/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later),
 * a fork of Shattered Pixel Dungeon 0.2.4c (actors/mobs/King.java).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.DwarfLich;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class SproutedKing extends Mob {

	private static final int ARMY_SCALE = 5, REGEN = 3;
	private boolean left = true, announced;
	{
		spriteClass = SproutedCourtSprites.King.class;
		HP = HT = 500;
		EXP = 40;
		maxLvl = 30;
		defenseSkill = 25;
		state = HUNTING;
		properties.add(Property.BOSS);
		properties.add(Property.UNDEAD);
		resistances.add(ToxicGas.class);
		resistances.add(Grim.class);
		resistances.add(WandOfDisintegration.class);
		immunities.add(Paralysis.class);
		immunities.add(Vertigo.class);
	}

	@Override public int damageRoll(){ return Random.NormalIntRange(20, 38); }
	@Override public int attackSkill(Char target){ return 32; }
	@Override public int drRoll(){ return 14; }
	@Override public String defenseVerb(){ return Messages.get(this, "parried"); }

	public boolean nextIsLeft(){ return left; }
	public int armyLimit(){ return 1 + ARMY_SCALE*(HT - HP)/HT; }

	private int undeadCount(){
		int result = 0;
		for (Mob mob : Dungeon.level.mobs) if (mob instanceof Undead && mob.isAlive()) result++;
		return result;
	}

	private int pedestal(){
		return ((SproutedKingLevel) Dungeon.level).pedestal(left);
	}

	private boolean canTryToSummon(){
		if (!(Dungeon.level instanceof SproutedKingLevel) || undeadCount() >= armyLimit()) return false;
		Char occupant = Actor.findChar(pedestal());
		return occupant == this || occupant == null;
	}

	@Override
	protected boolean getCloser(int target){
		return super.getCloser(canTryToSummon() ? pedestal() : target);
	}

	@Override
	protected boolean canAttack(Char enemy){
		if (canTryToSummon()) return pos == pedestal();
		return Dungeon.level.adjacent(pos, enemy.pos);
	}

	@Override
	public boolean attack(Char enemy, float damageMultiplier, float flatBonus, float accuracyMultiplier){
		if (canTryToSummon() && pos == pedestal()){
			summon();
			return true;
		}
		if (Dungeon.level instanceof SproutedKingLevel && Actor.findChar(pedestal()) == enemy) left = !left;
		return super.attack(enemy, damageMultiplier, flatBonus, accuracyMultiplier);
	}

	@Override
	protected boolean act(){
		boolean result = super.act();
		if (HP < HT){
			if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			HP = Math.min(HT, HP + REGEN);
		}
		return result;
	}

	private void summon(){
		left = !left;
		if (sprite != null) sprite.centerEmitter().start(Speck.factory(Speck.SCREAM), 0.4f, 2);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		boolean[] passable = Dungeon.level.passable.clone();
		for (Char ch : Actor.chars()) if (ch != this) passable[ch.pos] = false;
		int remaining = armyLimit() - undeadCount();
		int radius = remaining;
		PathFinder.buildDistanceMap(pos, passable, radius);
		for (int distance = 1; distance <= radius; distance++){
			for (int cell = 0; cell < Dungeon.level.length(); cell++){
				if (PathFinder.distance[cell] != distance) continue;
				Undead undead = new Undead();
				undead.pos = cell;
				GameScene.add(undead);
				if (undead.sprite != null){
					undead.sprite.emitter().burst(ElmoParticle.FACTORY, 4);
					new Flare(3, 32).color(0x000000, false).show(undead.sprite, 2f);
				}
				if (--remaining == 0) break;
			}
			if (remaining == 0) break;
		}
		yell(Messages.get(this, "summon"));
		if (HP < HT) HP += Random.Int(1, HT - HP);
		if (sprite != null) sprite.emitter().burst(ElmoParticle.FACTORY, 5);
	}

	@Override
	public void die(Object cause){
		yell(Messages.get(this, "defeated", Dungeon.hero().name()));
		int tomb = Dungeon.hero().pos;
		for (Mob mob : Dungeon.level.mobs) if (mob instanceof DwarfKingTomb) tomb = mob.pos;
		for (int offset : PathFinder.NEIGHBOURS4){
			int cell = tomb + offset;
			if (!Dungeon.level.insideMap(cell) || !Dungeon.level.passable[cell] || Actor.findChar(cell) != null) continue;
			DwarfLich lich = new DwarfLich();
			lich.pos = cell;
			lich.state = lich.HUNTING;
			GameScene.add(lich, 2f);
		}
		GLog.n(Messages.get(this, "release"));
		super.die(cause);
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
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put("sprouted_king_left", left);
		bundle.put("sprouted_king_announced", announced);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		left = bundle.getBoolean("sprouted_king_left");
		announced = bundle.getBoolean("sprouted_king_announced");
		if (announced) BossHealthBar.assignBoss(this);
	}

	public static class Undead extends Mob {
		{
			spriteClass = SproutedCourtSprites.Undead.class;
			HP = HT = 50;
			defenseSkill = 15;
			EXP = 0;
			state = WANDERING;
			properties.add(Property.UNDEAD);
			immunities.add(Grim.class);
			immunities.add(Paralysis.class);
		}

		@Override public int damageRoll(){ return Random.NormalIntRange(12, 16); }
		@Override public int attackSkill(Char target){ return 16; }
		@Override public int drRoll(){ return 5; }
		@Override public String defenseVerb(){ return Messages.get(this, "blocked"); }

		@Override
		public int attackProc(Char enemy, int damage){
			if (Random.Int(ARMY_SCALE) == 0) Buff.prolong(enemy, Paralysis.class, 1f);
			return super.attackProc(enemy, damage);
		}

		@Override
		public void damage(int damage, Object src){
			super.damage(damage, src);
			if (src instanceof ToxicGas) ((ToxicGas) src).clear(pos);
		}

		@Override
		public void die(Object cause){
			super.die(cause);
			if (Dungeon.level.heroFOV[pos]) Sample.INSTANCE.play(Assets.Sounds.BONES);
		}
	}
}

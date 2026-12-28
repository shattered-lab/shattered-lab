/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack, GPL-3.0-or-later.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items.AutoPotion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.RelicWeapon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles.JupitersWraith;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.MagicEye;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Zot extends Mob {

	private static final int JUMP_DELAY = 5;
	private int timeToJump = JUMP_DELAY;

	{
		spriteClass = ZotSprites.Boss.class;
		baseSpeed = 2f;
		HP = HT = 10000;
		EXP = 20;
		defenseSkill = 70;
		maxLvl = Integer.MAX_VALUE - 10;
		properties.add(Property.BOSS);
		resistances.add(Poison.class);
		immunities.add(Grim.class);
		immunities.add(Vampiric.class);
		immunities.add(Terror.class);
		immunities.add(Amok.class);
		immunities.add(Charm.class);
		immunities.add(Sleep.class);
		immunities.add(Burning.class);
		immunities.add(ToxicGas.class);
		immunities.add(ScrollOfPsionicBlast.class);
		immunities.add(Vertigo.class);
	}

	@Override public int damageRoll() { return Random.NormalIntRange(300, 400); }
	@Override public int attackSkill(Char target) { return 350; }
	@Override public int drRoll() { return super.drRoll() + 100; }

	static int guardedDamage(int damage, Object source) {
		if (damage <= 0) return damage;
		if (source instanceof Hero) {
			Hero hero = (Hero) source;
			source = hero.belongings.attackingWeapon();
		}
		if (source instanceof RelicWeapon || source instanceof JupitersWraith) return damage;
		int max = Math.round(damage * .25f);
		return max == 0 ? 0 : Random.IntRange(1, max);
	}

	@Override
	public void damage(int damage, Object source) {
		if (isAlive() && Dungeon.hero() != null && Dungeon.level != null && huntress() && num(ZotPhase.class) <= 10) {
			// Sprouted checks the phase count, not the eye count, on the Huntress damage reaction.
			summon(new Eye(), Dungeon.hero().pos);
		}
		super.damage(guardedDamage(damage, source), source);
	}

	private boolean huntress() {
		return Dungeon.hero() != null && Dungeon.hero().heroClass == HeroClass.HUNTRESS;
	}

	private int num(Class<? extends Mob> type) {
		int count = 0;
		for (Mob mob : Dungeon.level.mobs) if (type.isInstance(mob) && mob.isAlive()) count++;
		return count;
	}

	@Override
	protected boolean act() {
		if (paralysed > 0) {
			yell(Messages.get(this, "paralysed"));
			if (Dungeon.hero() != null && num(MagicEye.class) <= (huntress() ? 30 : 20)) {
				summon(new Eye(), Dungeon.hero().pos);
			}
			heal(200);
		}
		boolean result = super.act();
		if (isAlive()) heal(AutoPotion.worn(Dungeon.hero()) ? 1 : Random.IntRange(50, 100));
		return result;
	}

	private void heal(int amount) {
		if (HP < HT) {
			HP = Math.min(HT, HP + amount);
			if (sprite != null && sprite.visible) sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
		}
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return super.canAttack(enemy) || new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
	}

	@Override
	protected boolean getCloser(int target) {
		return (target >= 0 && target < Dungeon.level.length() && Dungeon.level.heroFOV[target]
				&& jumpAway(target)) || super.getCloser(target);
	}

	@Override
	protected boolean doAttack(Char enemy) {
		if (--timeToJump <= 0 && Dungeon.level.adjacent(pos, enemy.pos) && jumpAway(enemy.pos)) {
			spend(1 / speed());
			return true;
		}
		if (!Dungeon.level.adjacent(pos, enemy.pos)
				&& (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos])) blast(enemy.pos);
		return super.doAttack(enemy);
	}

	boolean jumpAway(int target) {
		Level level = Dungeon.level;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < level.length(); c++) {
			if (level.heroFOV[c] && level.passable[c] && !level.pit[c] && !level.adjacent(c, target)
					&& Actor.findChar(c) == null) cells.add(c);
		}
		if (cells.isEmpty()) return false;
		timeToJump = JUMP_DELAY;
		if (num(ZotPhase.class) <= (huntress() ? 10 : 6)) summon(new ZotPhase(), pos);

		int to = Random.element(cells);
		int from = pos;
		move(to, false);
		if (sprite != null) {
			sprite.turnTo(from, to);
			sprite.place(to);
		}
		if (level.heroFOV[to]) {
			CellEmitter.get(to).burst(Speck.factory(Speck.WOOL), 6);
			Sample.INSTANCE.play(Assets.Sounds.PUFF);
		}
		return true;
	}

	@Override
	protected boolean moveSprite(int from, int to) {
		// The hunting state has already charged the movement; a teleport was placed immediately.
		return previousPos == -1 || super.moveSprite(from, to);
	}

	private void summon(Mob mob, int center) {
		Level level = Dungeon.level;
		if (level == null || !level.insideMap(center)) return;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = center + offset;
			if (level.insideMap(cell) && !level.pit[cell] && (level.passable[cell] || level.avoid[cell])
					&& Actor.findChar(cell) == null) cells.add(cell);
		}
		if (cells.isEmpty()) return;
		mob.pos = Random.element(cells);
		mob.state = mob.HUNTING;
		if (mob instanceof ZotPhase) ((ZotPhase) mob).owner = id();
		if (mob instanceof Eye) ((Eye) mob).owner = id();
		GameScene.add(mob);
	}

	private void blast(int center) {
		Level level = Dungeon.level;
		Sample.INSTANCE.play(Assets.Sounds.BLAST, 2);
		if (level.heroFOV[center]) CellEmitter.center(center).burst(BlastParticle.FACTORY, 30);
		boolean changed = false;
		for (int n : PathFinder.NEIGHBOURS9) {
			int cell = center + n;
			if (!level.insideMap(cell)) continue;
			if (level.flamable[cell]) {
				Level.set(cell, Terrain.EMBERS);
				GameScene.updateMap(cell);
				changed = true;
			}
			Hero hero = Party.heroAt(cell);
			if (hero != null) {
				// The fork's depth 99 determines the blast's numbers.
				int damage = Random.NormalIntRange(cell == center ? 104 : 1, 208) - Random.Int(hero.drRoll());
				if (damage > 0) hero.damage(damage, this);
				if (!hero.isAlive()) Dungeon.fail(this);
			}
		}
		if (changed) Dungeon.observe();
	}

	@Override
	public void die(Object cause) {
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if ((mob instanceof ZotPhase && ((ZotPhase) mob).owner == id())
					|| (mob instanceof Eye && ((Eye) mob).owner == id())) {
				mob.destroy();
				if (mob.sprite != null) mob.sprite.killAndErase();
			}
		}
		super.die(cause);
		if (Dungeon.level instanceof ZotBossLevel) ((ZotBossLevel) Dungeon.level).zotSlain(this);
		yell(Messages.get(this, "die"));
	}

	@Override
	public void notice() {
		super.notice();
		if (Dungeon.level instanceof ZotBossLevel && !BossHealthBar.isAssigned()) BossHealthBar.assignBoss(this);
		yell(Messages.get(this, "notice"));
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("zot_jump", timeToJump);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains("zot_jump")) timeToJump = bundle.getInt("zot_jump");
	}

	public static class Eye extends MagicEye {
		int owner = -1;
		@Override public String name() { return Messages.get(MagicEye.class, "name"); }
		@Override public String description() { return Messages.get(MagicEye.class, "desc"); }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("zot_owner", owner); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); owner = b.getInt("zot_owner"); }
	}
}

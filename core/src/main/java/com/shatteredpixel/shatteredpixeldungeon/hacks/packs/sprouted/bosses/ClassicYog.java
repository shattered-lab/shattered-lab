/*
 * Based on Sprouted Pixel Dungeon's Yog.java by dachhack, GPL-3.0-or-later.
 * The Halls practice encounter is separate from regular Yog and from the Shadow Yog lair.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ClassicYog extends Mob {

	{
		spriteClass = ClassicYogSprites.Body.class;
		HP = HT = 2000;
		EXP = 50;
		state = PASSIVE;
		properties.add(Property.BOSS);
		properties.add(Property.DEMONIC);
		immunities.add(Grim.class);
		immunities.add(Terror.class);
		immunities.add(Amok.class);
		immunities.add(Charm.class);
		immunities.add(Sleep.class);
		immunities.add(MagicalSleep.class);
		immunities.add(Burning.class);
		immunities.add(ToxicGas.class);
		immunities.add(ScrollOfPsionicBlast.class);
		immunities.add(Vertigo.class);
	}

	private boolean yelled;

	static boolean open(Level level, int cell) {
		return level.insideMap(cell) && (level.passable[cell] || level.avoid[cell])
				&& !level.solid[cell] && !level.pit[cell] && Actor.findChar(cell) == null
				&& Party.heroAt(cell) == null;
	}

	static int freeCell(Level level) {
		ArrayList<Integer> cells = new ArrayList<>();
		ArrayList<Integer> unseen = new ArrayList<>();
		for (int c = 0; c < level.length(); c++) {
			if (!open(level, c) || !level.passable[c]) continue;
			cells.add(c);
			if (!level.heroFOV[c]) unseen.add(c);
		}
		return !unseen.isEmpty() ? Random.element(unseen) : cells.isEmpty() ? -1 : Random.element(cells);
	}

	static boolean owns(Mob mob, int owner) {
		return (mob instanceof OwnedMob && ((OwnedMob) mob).owner == owner)
				|| (mob instanceof Reinforcement && ((Reinforcement) mob).owner == owner);
	}

	public int livingFists() {
		int count = 0;
		for (Mob mob : Dungeon.level.mobs)
			if (mob instanceof Fist && mob.isAlive() && owns(mob, id())) count++;
		return count;
	}

	void spawnFists() {
		for (Fist fist : new Fist[]{new RottingFist(), new BurningFist(), new PinningFist(), new InfectingFist()}) {
			int cell = freeCell(Dungeon.level);
			if (cell < 0) break;
			fist.owner = id();
			fist.pos = cell;
			GameScene.add(fist);
		}
	}

	@Override
	public int drRoll() {
		return 10 + 30 * livingFists();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(54, 96);
	}

	@Override
	public void damage(int damage, Object source) {
		Level level = Dungeon.level;
		if (HP < HT / 8 && damage < HP && Random.Float() < 0.5f) {
			int destination = freeCell(level);
			if (destination >= 0) {
				if (level.heroFOV[pos]) CellEmitter.get(pos).start(Speck.factory(Speck.LIGHT), 0.2f, 3);
				if (sprite != null) ScrollOfTeleportation.appear(this, destination);
				else pos = destination;
				GLog.n(Messages.get(this, "vanishes"));
				if (level.mobs.size() < 5) summonEyes(destination);
			}
			if (livingFists() == 0) {
				spawnFists();
				if (sprite != null) sprite.emitter().burst(ShadowParticle.UP, 2);
				HP += 200;
			}
		}
		super.damage(damage, source);
	}

	private void summonEyes(int origin) {
		for (int n : PathFinder.NEIGHBOURS4) {
			int cell = origin + n;
			if (open(Dungeon.level, cell) && Dungeon.level.passable[cell] && Random.Float() < 0.5f) {
				Reinforcement eye = new Reinforcement();
				eye.owner = id();
				eye.pos = cell;
				eye.state = eye.HUNTING;
				GameScene.add(eye, 2f);
				if (eye.sprite != null && eye.sprite.parent != null) {
					eye.sprite.alpha(0);
					eye.sprite.parent.add(new AlphaTweener(eye.sprite, 1, 0.5f));
				}
			}
		}
	}

	@Override
	public int defenseProc(Char enemy, int damage) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = pos + n;
			if (open(Dungeon.level, cell)) cells.add(cell);
		}
		if (!cells.isEmpty()) {
			Larva larva = new Larva();
			larva.owner = id();
			larva.pos = Random.element(cells);
			GameScene.add(larva);
			Actor.addDelayed(new Pushing(larva, pos, larva.pos), -1f);
		}
		for (Mob mob : Dungeon.level.mobs)
			if (mob instanceof OwnedMob && owns(mob, id())) mob.aggro(enemy);
		return super.defenseProc(enemy, damage);
	}

	@Override
	public void beckon(int cell) {}

	@Override
	public void notice() {
		super.notice();
		if (Dungeon.level instanceof ClassicYogLevel && ((ClassicYogLevel) Dungeon.level).owns(this)) {
			BossHealthBar.assignBoss(this);
		}
		if (!yelled) {
			yell(Messages.get(this, "notice"));
			yelled = true;
		}
	}

	@Override
	public void die(Object cause) {
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if ((mob instanceof Fist || mob instanceof Reinforcement) && owns(mob, id())) mob.die(cause);
		}
		super.die(cause);
		yell(Messages.get(this, "die"));
		if (Dungeon.level instanceof ClassicYogLevel) ((ClassicYogLevel) Dungeon.level).bossSlain(this);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("yelled", yelled);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		yelled = bundle.getBoolean("yelled");
	}

	public static class Reinforcement extends Eye {
		int owner = -1;
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("owner", owner);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			owner = bundle.getInt("owner");
		}
		//Same name and description as an ordinary evil eye.
		@Override
		public String name() { return Messages.get(Eye.class, "name"); }
		@Override
		public String description() { return Messages.get(Eye.class, "desc"); }
	}

	public abstract static class OwnedMob extends Mob {
		int owner = -1;
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("owner", owner);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			owner = bundle.getInt("owner");
		}
	}

	public abstract static class Fist extends OwnedMob {
		{
			defenseSkill = 25;
			EXP = 0;
			state = WANDERING;
			properties.add(Property.DEMONIC);
			immunities.add(Amok.class);
			immunities.add(Sleep.class);
			immunities.add(MagicalSleep.class);
			immunities.add(Terror.class);
			immunities.add(Vertigo.class);
			resistances.add(Grim.class);
		}
		@Override
		public int attackSkill(Char target) { return 36; }
	}

	public abstract static class HeavyFist extends Fist {
		{
			HP = HT = 2000;
			immunities.add(Poison.class);
			immunities.add(ToxicGas.class);
			resistances.add(ScrollOfPsionicBlast.class);
		}
		@Override
		public int damageRoll() { return Random.NormalIntRange(44, 86); }
		@Override
		public int drRoll() { return 35; }
	}

	public static class RottingFist extends HeavyFist {
		{ spriteClass = ClassicYogSprites.Rotting.class; }
		@Override
		public int attackProc(Char enemy, int damage) {
			if (Random.Int(3) == 0) {
				Buff.affect(enemy, Ooze.class);
				if (enemy.sprite != null) enemy.sprite.emitter().burst(ShadowParticle.UP, 5);
			}
			return super.attackProc(enemy, damage);
		}
		@Override
		protected boolean act() {
			if (Dungeon.level.water[pos] && HP < HT) HP = Math.min(HT, HP + 50);
			return super.act();
		}
	}

	public static class InfectingFist extends HeavyFist {
		{ spriteClass = ClassicYogSprites.Infecting.class; }
		@Override
		public int attackProc(Char enemy, int damage) {
			if (Random.Int(2) == 0) {
				Buff.affect(enemy, Poison.class).set(Random.IntRange(7, 9));
				state = FLEEING;
			}
			return super.attackProc(enemy, damage);
		}
		@Override
		protected boolean act() {
			GameScene.add(Blob.seed(pos, 30, ToxicGas.class));
			return super.act();
		}
	}

	public abstract static class RangedFist extends Fist {
		{
			HP = HT = 1000;
			immunities.add(Burning.class);
			immunities.add(ScrollOfPsionicBlast.class);
		}
		@Override
		public int drRoll() { return 25; }
		@Override
		protected boolean canAttack(Char enemy) {
			return new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
		}
		@Override
		public boolean attack(Char enemy, float dmgMulti, float dmgBonus, float accMulti) {
			if (enemy == null || Dungeon.level.adjacent(pos, enemy.pos))
				return super.attack(enemy, dmgMulti, dmgBonus, accMulti);
			if (!Char.hit(this, enemy, accMulti, true)) {
				if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
				return false;
			}
			int previousHealth = enemy.HP + enemy.shielding();
			enemy.damage(Math.max(0, Math.round(damageRoll() * dmgMulti + dmgBonus)), this);
			if (enemy.sprite != null && sprite != null) {
				enemy.sprite.bloodBurstA(sprite.center(), Math.max(0, previousHealth - enemy.HP - enemy.shielding()));
				enemy.sprite.flash();
			}
			if (enemy.isAlive()) rangedProc(enemy);
			else if (Party.isHero(enemy)) {
				Dungeon.fail(this);
				GLog.n(Messages.capitalize(Messages.get(Char.class, "kill", name())));
			}
			return true;
		}
		protected void rangedProc(Char enemy) {}
	}

	public static class BurningFist extends RangedFist {
		{
			spriteClass = ClassicYogSprites.Burning.class;
			immunities.add(ToxicGas.class);
		}
		@Override
		public int damageRoll() { return Random.NormalIntRange(40, 52); }
		@Override
		protected boolean act() {
			for (int n : PathFinder.NEIGHBOURS9) {
				int cell = pos + n;
				if (Dungeon.level.insideMap(cell)) GameScene.add(Blob.seed(cell, 2, Fire.class));
			}
			return super.act();
		}
	}

	public static class PinningFist extends RangedFist {
		{
			spriteClass = ClassicYogSprites.Pinning.class;
			resistances.add(ToxicGas.class);
		}
		@Override
		public int damageRoll() { return Random.NormalIntRange(30, 42); }
		@Override
		protected boolean getCloser(int target) {
			return state == HUNTING ? enemySeen && getFurther(target) : super.getCloser(target);
		}
		@Override
		protected void rangedProc(Char enemy) {
			if (Random.Int(10) == 0) Buff.prolong(enemy, Roots.class, 20f);
		}
	}

	public static class Larva extends OwnedMob {
		{
			spriteClass = ClassicYogSprites.Larva.class;
			HP = HT = 25;
			defenseSkill = 20;
			EXP = 0;
			state = HUNTING;
			properties.add(Property.DEMONIC);
		}
		@Override
		public int damageRoll() { return Random.NormalIntRange(15, 20); }
		@Override
		public int attackSkill(Char target) { return 30; }
		@Override
		public int drRoll() { return 8; }
	}
}

/*
 * Shattered Lab. Prison Tengu from Sprouted Pixel Dungeon (dachhack, GPL-3.0-or-later),
 * originally based on Pixel Dungeon by Oleg Dolya and Shattered Pixel Dungeon by Evan Debenham.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SproutedTengu extends Mob {

	public static final int JUMP_DELAY = 5;
	protected int jumpDelay = JUMP_DELAY;

	{
		spriteClass = SproutedPrisonTenguSprite.class;
		baseSpeed = 2f;
		HP = HT = 300;
		EXP = 20;
		defenseSkill = 30;
		properties.add(Property.BOSS);
		resistances.add(ToxicGas.class);
		resistances.add(Poison.class);
		resistances.add(Grim.class);
		resistances.add(ScrollOfPsionicBlast.class);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(15, 18);
	}

	@Override
	public int attackSkill(Char target) {
		return 20;
	}

	@Override
	public int drRoll() {
		return 10;
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
	}

	@Override
	protected boolean getCloser(int target) {
		if (fieldOfView != null && target >= 0 && target < fieldOfView.length
				&& fieldOfView[target] && jump(target)) return true;
		return super.getCloser(target);
	}

	@Override
	protected boolean doAttack(Char enemy) {
		if (--jumpDelay <= 0 && shouldJumpDuringAttack(enemy) && jump(enemy.pos)) return true;
		return super.doAttack(enemy);
	}

	protected boolean shouldJumpDuringAttack(Char enemy) {
		return Dungeon.level.adjacent(pos, enemy.pos);
	}

	protected boolean seesLanding(int position) {
		return fieldOfView == null || fieldOfView[position];
	}

	protected boolean stillJumping() {
		return true;
	}

	protected void prepareJump() {
		if (Dungeon.level instanceof SproutedTenguLevel) {
			((SproutedTenguLevel)Dungeon.level).armTraps(this);
		}
	}

	protected void afterJump() {
	}

	// Choose among the legal cells, instead of retrying at random forever on a crowded floor.
	public boolean jump(int target) {
		if (!stillJumping()) return false;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (!Dungeon.level.passable[cell] || Actor.findChar(cell) != null || cell == target
					|| Dungeon.level.adjacent(cell, target) || !seesLanding(cell)) continue;
			if (Dungeon.level instanceof SproutedTenguLevel
					&& !((SproutedTenguLevel)Dungeon.level).jumpCell(this, cell)) continue;
			cells.add(cell);
		}
		if (cells.isEmpty()) return false;
		prepareJump();
		cells.removeIf(cell -> !Dungeon.level.passable[cell]);
		if (cells.isEmpty()) return false;
		jumpDelay = JUMP_DELAY;
		int landing = Random.element(cells);
		if (sprite != null) sprite.move(pos, landing);
		move(landing);
		if (Dungeon.level.heroFOV[landing]) {
			CellEmitter.get(landing).burst(Speck.factory(Speck.WOOL), 6);
			Sample.INSTANCE.play(Assets.Sounds.PUFF);
		}
		spend(1 / speed());
		afterJump();
		return true;
	}

	@Override
	protected boolean act() {
		if (Dungeon.level instanceof SproutedTenguLevel
				&& ((SproutedTenguLevel)Dungeon.level).isFirstPhase(this) && !BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
		}
		return super.act();
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned() && Dungeon.level instanceof SproutedTenguLevel) {
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, "notice", Dungeon.hero().name()));
		}
	}

	@Override
	public void die(Object cause) {
		SproutedTenguLevel level = Dungeon.level instanceof SproutedTenguLevel ? (SproutedTenguLevel)Dungeon.level : null;
		int deathCell = pos;
		if (level != null && level.isFirstPhase(this)) yell(Messages.get(this, "flee"));
		super.die(cause);
		if (level != null) level.firstPhaseDefeated(this, deathCell);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("jump_delay", jumpDelay);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		jumpDelay = bundle.contains("jump_delay") ? bundle.getInt("jump_delay") : JUMP_DELAY;
	}
}

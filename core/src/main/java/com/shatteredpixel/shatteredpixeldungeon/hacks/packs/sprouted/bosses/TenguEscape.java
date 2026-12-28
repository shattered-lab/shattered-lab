/*
 * Shattered Lab. Prison Tengu's fleeing phase from Sprouted Pixel Dungeon (dachhack, GPL-3.0-or-later).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

public class TenguEscape extends SproutedTengu {

	public static final int JUMPS_TO_ESCAPE = 5;
	public static final float SPAWN_DELAY = 2f;
	private int jumps;

	{
		baseSpeed = 1f;
		HP = HT = 100;
		EXP = 0;
		properties.remove(Property.BOSS);
	}

	public int jumps() {
		return jumps;
	}

	@Override
	public int drRoll() {
		return 15;
	}

	@Override
	public boolean jump(int target) {
		return super.jump(Dungeon.hero() == null ? target : Dungeon.hero().pos);
	}

	@Override
	protected boolean shouldJumpDuringAttack(Char enemy) {
		return true;
	}

	@Override
	protected boolean seesLanding(int position) {
		return true;
	}

	@Override
	protected boolean stillJumping() {
		return jumps < JUMPS_TO_ESCAPE;
	}

	@Override
	protected void prepareJump() {
	}

	@Override
	protected void afterJump() {
		if (++jumps == JUMPS_TO_ESCAPE) {
			HP = 1;
			// The fork uses poison to make the actor disappear after the fifth jump.
			Buff.affect(this, Poison.class).set(2f);
		}
	}

	@Override
	public void notice() {
		if (!enemySeen) yell(Messages.get(this, "notice"));
	}

	@Override
	public void die(Object cause) {
		SproutedTenguLevel level = Dungeon.level instanceof SproutedTenguLevel ? (SproutedTenguLevel)Dungeon.level : null;
		if (level != null && level.isEscapePhase(this)) {
			boolean caught = jumps < JUMPS_TO_ESCAPE;
			yell(caught ? Messages.get(this, "caught", Dungeon.hero().name()) : Messages.get(this, "escaped"));
			level.escapeFinished(this, caught);
		}
		destroy();
		if (sprite != null) sprite.killAndErase();
		if (Dungeon.level.heroFOV[pos]) CellEmitter.get(pos).burst(ElmoParticle.FACTORY, 6);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("jumps", jumps);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		jumps = bundle.getInt("jumps");
	}
}

/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Machine gun turret: an allied turret that shoots the enemies it sees on its own, through anyone in the
 * way. It sees 4 tiles (6 with the talent at +3), aims as well as the hero, and hits harder with the
 * talent at +2. It never moves.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

public class MachineGun extends Structure {

	{
		HP = HT = 20;
		spriteClass = BuildingSprites.MachineGunSprite.class;

		//before other mobs
		actPriority = MOB_PRIO + 1;

		state = WANDERING;
		viewDistance = 4;
	}

	@Override
	public void beckon( int cell ) {
		notice();
		if (state != HUNTING && state != FLEEING) {
			state = WANDERING;
		}
		target = cell;
	}

	@Override
	public int attackSkill( Char target ) {
		if (Dungeon.hero != null) {
			//same base attack skill as hero, benefits from accuracy ring
			return (int)((9 + Dungeon.hero.lvl) * RingOfAccuracy.accuracyMultiplier(Dungeon.hero));
		} else {
			return 0;
		}
	}

	@Override
	public int damageRoll() {
		if (talent(Talent.MACHINEGUN) > 1) {
			return Random.NormalIntRange(6, 6+Math.round(Dungeon.scalingDepth()*2f));
		} else {
			return Random.NormalIntRange(4, 4+Math.round(Dungeon.scalingDepth()*1.33f));
		}
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 5);
	}

	@Override
	protected boolean act() {
		viewDistance = 4 + (talent(Talent.MACHINEGUN) == 3 ? 2 : 0);
		return super.act();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		Ballistica aim = new Ballistica(this.pos, enemy.pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID); //the fork's DASH: ignores chars
		return aim.collisionPos == enemy.pos;
	}

	@Override
	protected boolean getCloser(int target) {
		return false;
	}

	@Override
	protected boolean getFurther(int target) {
		return false;
	}
}

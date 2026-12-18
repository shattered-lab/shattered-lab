/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Buffs of the Adventurer's talents (the fork's Talent.ProtectiveSlashCooldown, KineticAttackTracker and
 * HarvestBerriesDropped).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class AdventurerTalents {

	//protective slash: 10 turns between two shields
	public static class ProtectiveSlashCooldown extends FlavourBuff {

		public static final float DURATION = 10f;

		@Override
		public int icon() { return BuffIndicator.TIME; }

		@Override
		public void tintIcon(Image icon) { icon.hardlight(0.8f, 0.8f, 0.8f); }

		@Override
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / DURATION)); }
	}

	//kinetic attack: the next attack after a rope throw hits harder
	public static class KineticAttackTracker extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		public static final float DURATION = 5f;

		@Override
		public int icon() { return BuffIndicator.INVERT_MARK; }

		@Override
		public void tintIcon(Image icon) { icon.hardlight(0f, 0.75f, 0f); }

		@Override
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / DURATION)); }
	}

	//berry harvesting: how many berries the machete has found this run
	public static class HarvestBerriesDropped extends CounterBuff {
		{
			revivePersists = true;
		}
	}
}

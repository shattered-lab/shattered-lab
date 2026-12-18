/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * WandOfUnstable: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Wand of unstable: every zap acts as a random wand of the game's regular set, at its own level.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class WandOfUnstable extends Wand {

	{
		image = LootSheet.WAND_UNSTABLE;
	}

	public static final Class<? extends Wand>[] WANDS = new Class[]{
			WandOfBlastWave.class,
			WandOfFireblast.class,
			WandOfCorrosion.class,
			WandOfCorruption.class,
			WandOfFrost.class,
			WandOfLightning.class,
			WandOfLivingEarth.class,
			WandOfDisintegration.class,
			WandOfMagicMissile.class,
			WandOfPrismaticLight.class,
			WandOfRegrowth.class,
			WandOfTransfusion.class,
			WandOfWarding.class
	};

	private Wand wand;

	private Wand roll() {
		Wand w = Reflection.newInstance(Random.element(WANDS));
		if (w != null) {
			w.level(level());
		}
		return w;
	}

	@Override
	public void onZap(Ballistica attack) {
		if (wand != null) {
			wand.onZap(attack);
			wand = null;
		}
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		wand = roll();
		if (wand != null) {
			wand.fx(bolt, callback);
		} else {
			callback.call();
		}
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		Wand w = roll();
		if (w != null) w.onHit(staff, attacker, defender, damage);
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		if (wand != null) {
			wand.staffFx(particle);
		} else {
			super.staffFx(particle);
		}
	}

	@Override
	public String name() {
		String glitchy = "#$%&*+<=>?@^~\u00A4\u00A7\u00B1\u00AB\u00BB\u00A2\u00C4\u00E3\u00F9\u00E6S";
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < 8; i++) {
			builder.append(glitchy.charAt(Random.Int(glitchy.length())));
		}
		return super.name() + " " + builder;
	}
}

/* Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), with Warped PD by GabriWar. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.watabou.utils.Random;

public class AlchemyHooks {
	private static boolean active(){
		return Packs.enabled(Packs.byId("rearranged_alchemy"));
	}

	private static int block(KindOfWeapon w){
		if (w instanceof ObsidianShield || w instanceof LanceNShield && !((LanceNShield)w).stance){
			return Random.NormalIntRange(0, Math.max(0, 4 + 2*w.buffedLvl()));
		}
		return 0;
	}

	public static int damageTaken(Hero h, int dmg, Object src){
		if (src == null || dmg <= 0 || !AntiMagic.RESISTS.contains(src.getClass()) || !active()) return dmg;
		return Math.max(0, dmg - block(h.belongings.weapon()) - block(h.belongings.secondWep()));
	}

	private static boolean lance(KindOfWeapon w){
		return w instanceof Lance || w instanceof LanceNShield && ((LanceNShield)w).stance;
	}

	public static void onMove(Hero h){
		if ((lance(h.belongings.weapon()) || lance(h.belongings.secondWep())) && active()){
			Buff.affect(h, Lance.LanceBuff.class).setDamageFactor(1 + h.speed());
		}
	}

	public static float procBonus(Char attacker){
		return attacker instanceof Hero && ((Hero)attacker).belongings.attackingWeapon() instanceof TrueRunicBlade
				&& active() ? 3f : 0f;
	}

	public static boolean flail(KindOfWeapon w){
		return w instanceof ChainFlail && active();
	}
}

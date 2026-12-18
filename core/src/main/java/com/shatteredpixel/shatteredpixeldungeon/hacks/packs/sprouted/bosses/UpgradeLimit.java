/*
 * Shattered Lab, Sprouted: lairs.
 * The optional upgrade ceiling from Sprouted Pixel Dungeon (GPL-3.0-or-later).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.RoyalSpork;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.Spork;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.Chainsaw;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.RelicWeapon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles.JupitersWraith;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class UpgradeLimit extends ModRule {

	public static final String ID = "sprouted_upgrade_limit";
	public static final int CAP = 15;

	@Override
	public String id() {
		return ID;
	}

	public static boolean active() {
		return ModRules.on( ID );
	}

	public static boolean reinforced( Item item ) {
		return item.shdReinforced || item instanceof Chainsaw || item instanceof Spork
				|| item instanceof RoyalSpork || item instanceof JupitersWraith || item instanceof RelicWeapon;
	}

	public static boolean allows( Item item ) {
		return !active() || reinforced( item ) || item.trueLevel() < CAP;
	}

	public static int levels( Item item, int amount ) {
		return !active() || reinforced( item ) ? amount : (int)Math.min( amount, Math.max( 0L, (long)CAP - item.trueLevel() ) );
	}

	// A conversion keeps existing paid reinforcement. An innate exemption belongs only to its item kind.
	public static int transferredLevel( Item source, Item target, int level ) {
		if (!active()) return level;
		if (source.shdReinforced) target.shdReinforced = true;
		return reinforced( target ) ? level : Math.min( CAP, level );
	}

	// Imbuing can confer one extra level above both inputs. Do not remove levels from existing staves.
	public static int imbuedLevel( Item staff, int level ) {
		return !active() || reinforced( staff ) ? level : Math.min( level, Math.max( CAP, staff.trueLevel() ) );
	}

	public static boolean allowsSealTransfer( Item target, int sealLevel ) {
		if (sealLevel <= 0 || allows( target )) return true;
		GLog.w( Messages.get( UpgradeLimit.class, "at_limit" ) );
		return false;
	}

	public static boolean allowsArmorTransfer( Item source, Item target, boolean addsSealLevel ) {
		if (!active() || !addsSealLevel || source.shdReinforced || reinforced( target ) || source.trueLevel() < CAP) return true;
		GLog.w( Messages.get( UpgradeLimit.class, "at_limit" ) );
		return false;
	}

	public static boolean allowsReforge( Item first, Item second ) {
		return !active() || allows( first.trueLevel() >= second.trueLevel() ? first : second );
	}
}

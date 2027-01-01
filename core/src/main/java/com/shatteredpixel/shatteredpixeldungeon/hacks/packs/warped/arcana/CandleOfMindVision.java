/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * CandleOfMindVision: from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Remixed Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//lighting it grants mind vision while it burns down; it slowly recovers when carried unlit
public class CandleOfMindVision extends Artifact {

	public static final String AC_LIGHT = "LIGHT";
	public static final String AC_SNUFF = "SNUFF";

	{
		image = ArcanaSheet.CANDLE_MIND_VISION;

		levelCap = 0;
		charge = 50;
		chargeCap = 50;

		defaultAction = AC_LIGHT;
		unique = true;
		bones = false;
	}

	private boolean lit = false;

	private static final String LIT = "lit";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LIT, lit );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		lit = bundle.getBoolean( LIT );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && charge > 0 && !cursed) {
			actions.add( lit ? AC_SNUFF : AC_LIGHT );
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );

		if (action.equals( AC_LIGHT )) {
			if (!isEquipped( hero )) {
				GLog.i( Messages.get( Artifact.class, "need_to_equip" ) );
			} else if (charge <= 0) {
				GLog.i( Messages.get( this, "spent" ) );
			} else {
				lit = true;
				Buff.affect( hero, MindVision.class, charge );
				GLog.i( Messages.get( this, "lit" ) );
				updateQuickslot();
			}

		} else if (action.equals( AC_SNUFF )) {
			lit = false;
			Buff.detach( hero, MindVision.class );
			GLog.i( Messages.get( this, "snuffed" ) );
			updateQuickslot();
		}
	}

	//taken off while lit, the flame goes out: the candle only burns down while worn
	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		if (!super.doUnequip( hero, collect, single )) return false;
		if (lit) {
			lit = false;
			Buff.detach( hero, MindVision.class );
			GLog.i( Messages.get( this, "snuffed" ) );
			updateQuickslot();
		}
		return true;
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new CandleBuff();
	}

	@Override
	public String desc() {
		String desc = Messages.get( this, "desc" );
		if (isEquipped( Dungeon.hero() )) {
			desc += "\n\n" + Messages.get( this, lit ? "desc_lit" : "desc_unlit" );
		}
		return desc;
	}

	@Override
	public void charge(Hero target, float amount) {
		if (cursed || target.buff(MagicImmune.class) != null || charge >= chargeCap) return;
		partialCharge += amount;
		while (partialCharge >= 1f && charge < chargeCap) {
			charge++;
			partialCharge--;
		}
		if (charge >= chargeCap) partialCharge = 0;
		updateQuickslot();
	}

	public class CandleBuff extends ArtifactBuff {

		@Override
		public boolean act() {
			if (lit) {
				charge--;
				if (charge <= 0) {
					charge = 0;
					lit = false;
					Buff.detach( target, MindVision.class );
					GLog.w( Messages.get( CandleOfMindVision.class, "burnt_out" ) );
				}
			} else if (charge < chargeCap) {
				//recovers slowly while carried unlit
				partialCharge += 0.1f * RingOfEnergy.artifactChargeMultiplier( target );
				if (partialCharge >= 1f) {
					partialCharge--;
					charge++;
				}
			}
			updateQuickslot();
			spend( TICK );
			return true;
		}
	}
}

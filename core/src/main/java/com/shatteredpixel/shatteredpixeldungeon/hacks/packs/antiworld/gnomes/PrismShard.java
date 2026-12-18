/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * PrismShard: the Gnome Wizard's drop, an artifact. REFLECT puts a mirror for ten turns on a visible cell,
 * facing the hero, and fires a light beam from the hero at it (4 damage plus half the level; the beam never
 * hurts its owner). The damage it does to enemies is its experience: a level for every 12 + 8 x level points,
 * up to +10. 4 charges plus one a level, a charge every 25 turns.
 * Cut from the fork: the second action BEAM and the jeweler's lasting mirrors, both only for the fork's tainted
 * mage (not ported).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class PrismShard extends Artifact {

	public static final String AC_REFLECT = "REFLECT";

	//how long the shard's mirror stands
	public static final int MIRROR_TURNS = 10;

	{
		image = GnomeSheet.PRISM_SHARD;
		levelCap = 10;
		chargeCap = 4;
		charge = 4;
		unique = true;
		levelKnown = cursedKnown = true;
		defaultAction = AC_REFLECT;
	}

	public static int damage( int level ){
		return 4 + level / 2;
	}

	public static int progressCost( int level ){
		return Math.max( 1, 12 + 8 * level );
	}

	private boolean usable( Hero h ){
		return isEquipped( h ) && !cursed && h.buff( MagicImmune.class ) == null;
	}

	@Override
	public ArrayList<String> actions( Hero h ){
		ArrayList<String> list = super.actions( h );
		if (usable( h )) list.add( AC_REFLECT );
		return list;
	}

	@Override
	public void execute( final Hero h, String action ){
		super.execute( h, action );
		if (!AC_REFLECT.equals( action ) || !usable( h )) return;
		if (charge <= 0){
			GLog.w( Messages.get( this, "empty" ) );
			return;
		}
		GameScene.selectCell( new CellSelector.Listener(){
			@Override
			public void onSelect( Integer p ){
				if (p == null || p == h.pos || !h.isAlive() || !Dungeon.level.insideMap( p ) || !Dungeon.level.heroFOV[p]
						|| !isEquipped( h ) || charge <= 0) return;
				reflect( h, p );
			}

			@Override
			public String prompt(){
				return Messages.get( PrismShard.this, "prompt" );
			}
		} );
	}

	//the mirror on cell p and the beam at it; false if no mirror fits there
	public boolean reflect( Hero h, int p ){
		double direction = GnomeOpticsRules.angle( h.pos, p, Dungeon.level.width() );
		if (!GnomeOptics.place( Dungeon.level, p, false, direction + 180, MIRROR_TURNS, true, h.pos, h.pos )){
			GLog.w( Messages.get( PrismShard.this, "blocked" ) );
			return false;
		}
		charge--;
		int damage = GnomeOptics.fire( h.pos, direction, false, damage( level() ), this );
		exp += damage;
		while (level() < levelCap && exp >= progressCost( level() )){
			exp -= progressCost( level() );
			upgrade();
		}
		Invisibility.dispel();
		updateQuickslot();
		h.spendAndNext( 1f );
		return true;
	}

	public int experience(){
		return exp;
	}

	@Override
	public Item upgrade(){
		if (level() < levelCap){
			super.upgrade();
			chargeCap = 4 + level();
		}
		return this;
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		super.restoreFromBundle( b );
		chargeCap = 4 + level();
	}

	@Override
	protected ArtifactBuff passiveBuff(){
		return new Recharge();
	}

	@Override
	public void charge( Hero h, float amount ){
		if (cursed || h.buff( MagicImmune.class ) != null) return;
		partialCharge += Math.max( 0, amount );
		while (partialCharge >= 1 && charge < chargeCap){
			partialCharge--;
			charge++;
		}
		if (charge >= chargeCap) partialCharge = 0;
		updateQuickslot();
	}

	//a charge every 25 turns
	public class Recharge extends ArtifactBuff {
		@Override
		public boolean act(){
			if (target instanceof Hero) PrismShard.this.charge( (Hero) target, RingOfEnergy.artifactChargeMultiplier( target ) / 25f );
			spend( TICK );
			return true;
		}
	}
}

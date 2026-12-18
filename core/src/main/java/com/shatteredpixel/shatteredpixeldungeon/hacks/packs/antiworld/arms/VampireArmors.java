/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The six armors of the sleeping vampire, tiers 6 to 1:
 * - Stalngorn plate (6): cannot be upgraded; each time the wearer is hurt its maximum armor grows by 1, and
 *   its minimum by 1 for every 5 hurts;
 * - lion skin (5): weak armor, but the wearer's ordinary attacks deal 35% more damage;
 * - emperor's cloak (4): while worn, allies deal 25% more damage with ordinary attacks and their armor
 *   blocks 25% more;
 * - boar skin (3): no armor; a scroll of upgrade also has a 67% chance to lift a remaining curse;
 * - gas mask (2): no armor; protects from toxic, corrosive, paralytic, confusion and stench gas;
 * - candibober hat (1): +25% movement speed and a little more armor.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.watabou.utils.Bundle;

import java.util.HashSet;

public class VampireArmors {

	public static final float LION_DAMAGE = 1.35f, ALLY_DAMAGE = 1.25f, ALLY_DR = 1.25f, CANDIBOBER_SPEED = 1.25f;

	public static boolean wears( Char c, Class<? extends Armor> type ){
		return c instanceof Hero && ((Hero) c).belongings != null && type.isInstance( ((Hero) c).belongings.armor() );
	}

	public static class StalngornPlate extends Armor {

		private int hits;

		{
			image = ArmsSheet.STALNGORN_PLATE;
		}

		public StalngornPlate(){
			super( 6 );
		}

		public int hits(){
			return hits;
		}

		public void receivedDamage(){
			if (hits < Integer.MAX_VALUE) hits++;
			updateQuickslot();
		}

		@Override
		public boolean isUpgradable(){
			return false;
		}

		@Override
		public int level(){
			return 0;
		}

		@Override
		public Item upgrade( boolean inscribe ){
			return this;
		}

		@Override
		public Item level( int value ){
			return super.level( 0 );
		}

		@Override
		public int DRMin( int lvl ){
			return hits / 5;
		}

		@Override
		public int DRMax( int lvl ){
			return super.DRMax( 0 ) + hits;
		}

		private static final String HITS = "vampire_plate_hits";

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( HITS, hits );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			hits = Math.max( 0, b.getInt( HITS ) );
			level( 0 );
		}
	}

	public static class LionSkin extends Armor {

		{
			image = ArmsSheet.LION_SKIN;
		}

		public LionSkin(){
			super( 5 );
		}

		@Override
		public int DRMin( int lvl ){
			return Math.max( 0, lvl / 2 );
		}

		@Override
		public int DRMax( int lvl ){
			return Math.max( DRMin( lvl ), 3 + 2 * lvl );
		}
	}

	public static class EmperorCloak extends Armor {

		{
			image = ArmsSheet.EMPEROR_CLOAK;
		}

		public EmperorCloak(){
			super( 4 );
		}
	}

	public abstract static class NoProtection extends Armor {

		protected NoProtection( int tier ){
			super( tier );
		}

		@Override
		public int DRMin( int lvl ){
			return 0;
		}

		@Override
		public int DRMax( int lvl ){
			return 0;
		}
	}

	public static class BoarSkin extends NoProtection {

		public static final float CURSE_CHANCE = .67f;

		{
			image = ArmsSheet.BOAR_SKIN;
		}

		public BoarSkin(){
			super( 3 );
		}
	}

	public static class GasMask extends NoProtection {

		{
			image = ArmsSheet.GAS_MASK;
		}

		public GasMask(){
			super( 2 );
		}

		@Override
		public void activate( Char ch ){
			super.activate( ch );
			if (ch instanceof Hero) Buff.affect( ch, Filter.class );
		}

		//the wearer's gas immunity: Char.isImmune reads the immunities of its buffs
		public static class Filter extends Buff {

			{
				revivePersists = true;
			}

			@Override
			public boolean act(){
				if (!wears( target, GasMask.class )) detach();
				spend( TICK );
				return true;
			}

			@Override
			public HashSet<Class> immunities(){
				HashSet<Class> out = super.immunities();
				if (wears( target, GasMask.class ) && AntiworldArms.on()){
					out.add( ToxicGas.class );
					out.add( CorrosiveGas.class );
					out.add( ParalyticGas.class );
					out.add( ConfusionGas.class );
					out.add( StenchGas.class );
					//the leukocytes' cloud of the Pulsating Place (Antiworld bonus floors), as in the fork
					out.add( com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.BonusBlobs.WhiteCloud.class );
				}
				return out;
			}
		}
	}

	public static class Candibober extends Armor {

		{
			image = ArmsSheet.CANDIBOBER;
		}

		public Candibober(){
			super( 1 );
		}

		@Override
		public int DRMin( int lvl ){
			return Math.max( 0, lvl + 1 );
		}

		@Override
		public int DRMax( int lvl ){
			return Math.max( Math.max( 0, lvl + 1 ), super.DRMax( lvl ) + 2 );
		}

		@Override
		public float speedFactor( Char owner, float speed ){
			return super.speedFactor( owner, speed ) * CANDIBOBER_SPEED;
		}
	}
}

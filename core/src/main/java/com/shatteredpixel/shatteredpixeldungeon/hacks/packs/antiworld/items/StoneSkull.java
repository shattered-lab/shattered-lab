/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Stone skull: an artifact charged and levelled only by the damage its wearer takes (hook in Hero.damage).
 * Each invocation casts a random alchemical spell of the game.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.lang.reflect.Field;
import java.util.ArrayList;

public class StoneSkull extends Artifact {

	public static final String AC_INVOKE = "INVOKE";

	//AlphaBalance: damage per charge, and the damage per level is 30 + 10 per level
	public static final int CHARGE_DAMAGE = 10;

	{
		image = AntiSheet.STONE_SKULL;
		levelCap = 10;
		chargeCap = 2;
		charge = 2;
		defaultAction = AC_INVOKE;
	}

	public static int capacity( int level ){
		return 2 + (Math.max( 0, Math.min( 10, level ) ) * 8) / 10;
	}

	public static int levelCost( int level ){
		return 30 + 10 * level;
	}

	//Artifact.activate() needs a passive buff; damage, not time, is the only charge source
	@Override
	protected ArtifactBuff passiveBuff(){
		return new SkullPassive();
	}

	public class SkullPassive extends ArtifactBuff {
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions( hero );
		if (canInvoke( hero )) actions.add( AC_INVOKE );
		return actions;
	}

	private boolean canInvoke( Hero hero ){
		return isEquipped( hero ) && !cursed && charge > 0 && hero.buff( MagicImmune.class ) == null;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute( hero, action );
		if (!AC_INVOKE.equals( action )) return;
		if (!canInvoke( hero )){
			GLog.w( Messages.get( this, "unavailable" ) );
			return;
		}
		ArrayList<Class<?>> pool = new ArrayList<>( Catalog.SPELLS.items() );
		Spell spell = (Spell) Reflection.newInstance( Random.element( pool ) );
		if (spell == null) return;
		charge--;
		updateQuickslot();
		GLog.i( Messages.get( this, "cast", spell.name() ) );
		Talent.onArtifactUsed( hero );
		//the fork's Spell.castFromArtifact: no on-cast talents
		try {
			Field f = Spell.class.getDeclaredField( "talentChance" );
			f.setAccessible( true );
			f.setFloat( spell, 0 );
		} catch (Exception ignored){
		}
		spell.execute( hero, Spell.AC_CAST );
	}

	public static void onHeroDamage( Hero hero, int damage ){
		if (damage <= 0 || !hero.isAlive() || hero.buff( MagicImmune.class ) != null) return;
		for (StoneSkull skull : hero.belongings.getAllItems( StoneSkull.class )){
			if (skull.isEquipped( hero ) && !skull.cursed) skull.absorbDamage( damage );
		}
	}

	void absorbDamage( int damage ){
		if (level() < levelCap && exp >= 0){
			exp += damage;
			while (level() < levelCap && exp >= levelCost( level() )){
				exp -= levelCost( level() );
				upgrade();
			}
		}
		if (charge < chargeCap){
			partialCharge += damage / (float) CHARGE_DAMAGE;
			while (partialCharge >= 0.99999f && charge < chargeCap){
				partialCharge = Math.max( 0, partialCharge - 1 );
				charge++;
			}
			if (charge == chargeCap) partialCharge = 0;
		}
		updateQuickslot();
	}

	@Override
	public Item upgrade(){
		if (level() < levelCap){
			super.upgrade();
			chargeCap = capacity( level() );
		}
		return this;
	}

	@Override
	public Item level( int value ){
		super.level( value );
		chargeCap = capacity( level() );
		charge = Math.min( charge, chargeCap );
		return this;
	}
}

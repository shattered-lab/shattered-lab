/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * MagicPower: her mana, what it gives and the button of her subclass. It also does what the fork had in Hero and Talent.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import java.util.HashSet;

public class MagicPower extends Buff implements ActionIndicator.Action {

	public static final int ICE_COST = 5;
	public static final float ICE_TURNS = 15f, ICE_COOLDOWN = 5f;
	private static final int BASE_MAX = 20;

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	private float magic = BASE_MAX;
	private float toNext = -1f;
	private int charge;
	//the action button shows her will
	private int shownWill = -1;

	public static MagicPower of( Char ch ){
		return ch == null ? null : ch.buff( MagicPower.class );
	}

	public float magic(){ return magic; }

	/** The fork's numbers: 20, +5 with magic compression, +2/6/10 with sword momentum, +35 for the overlimit warrior. */
	public int max(){
		int max = BASE_MAX;
		Hero hero = hero();
		if (hero == null) return max;
		if (hero.hasTalent( Talent.MAGIC_COMPRESSION )) max += 5;
		max += momentum( hero );
		if (hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR) max += 35;
		return max;
	}

	static int momentum( Hero hero ){
		switch (hero.pointsInTalent( Talent.SWORD_MOMENTUM )){
			case 0: return 0;
			case 1: return 2;
			case 2: return 6;
			default: return 10;
		}
	}

	public int turnsPerPoint(){
		int turns = 11;
		Hero hero = hero();
		if (hero != null && hero.pointsInTalent( Talent.MAGIC_COMPRESSION ) >= 2) turns--;
		if (hero != null && hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR) turns--;
		return turns;
	}

	public void spendMagic( int value ){
		if (value <= 0) return;
		magic = Math.max( 0, magic - value );
		Hero hero = (Hero) target;
		SwordWill.gain( hero, value / 3f );
		int points = hero.pointsInTalent( Talent.SHIELD_POWER );
		if (points > 0 && hero.buff( OverlimitForm.class ) == null && hero.buff( ShieldDelay.class ) == null){
			WasteShield shield = hero.buff( WasteShield.class );
			int add = Math.min( (int) (value * (points >= 2 ? 1.5f : 1f)), (points >= 2 ? 15 : 10) - (shield == null ? 0 : shield.shielding()) );
			if (add > 0) Buff.affect( hero, WasteShield.class ).incShield( add );
			Buff.affect( hero, ShieldDelay.class, points >= 2 ? 5f : 10f );
		}
		BuffIndicator.refreshHero();
	}

	public void gain( float value, boolean overMax ){
		if (!overMax) value = Math.min( max() - magic, value );
		if (value <= 0) return;
		magic += value;
		SwordWill.gain( (Hero) target, value );
		BuffIndicator.refreshHero();
	}

	@Override
	public boolean attachTo( Char target ){
		if (!(target instanceof Hero) || !super.attachTo( target )) return false;
		refreshAction();
		return true;
	}

	@Override
	public void detach(){
		super.detach();
		ActionIndicator.clearAction( this );
	}

	@Override
	public boolean act(){
		if (!target.isAlive()){
			diactivate();
			return true;
		}
		Hero hero = (Hero) target;
		if (hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT){
			Buff.affect( hero, SwordWill.class );
			Buff.affect( hero, SwordMoves.Cooldowns.class );
		}
		boolean still = hero.buff( OverlimitForm.class ) != null || magic >= max();
		if (toNext < 0 || still) toNext = turnsPerPoint();
		if (!still && --toNext <= 0){
			gain( 1, false );
			toNext = turnsPerPoint();
		}
		if (!still && (hero.buff( Recharging.class ) != null || hero.buff( ArtifactRecharge.class ) != null)){
			if (++charge >= 2){
				charge = 0;
				gain( 1, false );
			}
		} else {
			charge = 0;
		}
		refreshAction();
		spend( TICK );
		return true;
	}

	/** Without a subclass the button casts the ice enchantment, then it's the sword moves or the overlimit form. */
	void refreshAction(){
		if (!(target instanceof Hero)) return;
		if (ActionIndicator.actionOf( (Hero) target ) != this) ActionIndicator.setAction( this );
		SwordWill will = target.buff( SwordWill.class );
		int now = will == null ? -1 : (int) will.will();
		if (now != shownWill){
			shownWill = now;
			ActionIndicator.refresh();
		}
	}

	//frostbite: a hardy body shakes off half of it, or all
	@Override
	public HashSet<Class> immunities(){
		HashSet<Class> out = super.immunities();
		if (target instanceof Hero && ((Hero) target).pointsInTalent( Talent.COLD_HARDY_CONSTITUTION ) >= 2) out.add( Chill.class );
		return out;
	}

	// ice enchantment

	public boolean tryIce(){
		if (magic < ICE_COST){
			GLog.w( Messages.get( this, "no_magic" ) );
			return false;
		}
		if (target.buff( IceCooldown.class ) != null){
			GLog.w( Messages.get( this, "in_cooldown" ) );
			return false;
		}
		spendMagic( ICE_COST );
		Buff.affect( target, IceMagic.class, iceTurns() );
		if (((Hero) target).subClass != HeroSubClass.ARCANE_SWORD_SAINT) Buff.affect( target, IceCooldown.class, ICE_COOLDOWN );
		if (target.sprite != null){
			target.sprite.emitter().burst( MagicMissile.MagicParticle.FACTORY, 6 );
			Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 0.7f, 1.3f );
		}
		BuffIndicator.refreshHero();
		return true;
	}

	public int iceTurns(){
		return (int) ICE_TURNS + 3 * Math.min( 2, ((Hero) target).pointsInTalent( Talent.ICE_LIBERATION ) );
	}

	// the button

	@Override
	public String actionName(){
		switch (((Hero) target).subClass){
			case ARCANE_SWORD_SAINT: return Messages.get( this, "swordmoves" );
			case OVERLIMIT_MAGIC_WARRIOR: return Messages.get( this, "overlimit" );
			default: return Messages.get( this, "icemagic" );
		}
	}

	@Override
	public int actionIcon(){
		switch (((Hero) target).subClass){
			case ARCANE_SWORD_SAINT: return SpellSheet.ICON_SAINT;
			case OVERLIMIT_MAGIC_WARRIOR: return SpellSheet.ICON_OVERLIMIT;
			default: return SpellSheet.ICON_ICE;
		}
	}

	@Override
	public Visual secondaryVisual(){
		if (((Hero) target).subClass != HeroSubClass.ARCANE_SWORD_SAINT) return null;
		SwordWill will = target.buff( SwordWill.class );
		BitmapText text = new BitmapText( Integer.toString( will == null ? 0 : (int) will.will() ), PixelScene.pixelFont );
		text.hardlight( 0xECFAFF );
		text.measure();
		return text;
	}

	@Override
	public int indicatorColor(){
		return target.buff( OverlimitForm.class ) != null ? 0x8B5CF6 : 0x5BA0A4;
	}

	@Override
	public void doAction(){
		Hero hero = (Hero) target;
		if (hero == null || !hero.ready) return;
		switch (hero.subClass){
			case ARCANE_SWORD_SAINT: GameScene.show( new WndSwordMoves( hero ) ); break;
			case OVERLIMIT_MAGIC_WARRIOR: OverlimitForm.toggle( hero ); break;
			default: tryIce();
		}
	}

	// the icon

	@Override
	public int icon(){ return SpellSheet.BUFF_MAGIC; }

	@Override
	public String iconTextDisplay(){ return Integer.toString( (int) magic ); }

	@Override
	public String desc(){ return Messages.get( this, "desc", (int) magic, max(), turnsPerPoint() ); }

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( "magic", magic );
		bundle.put( "to_next", toNext );
		bundle.put( "charge", charge );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		magic = bundle.getFloat( "magic" );
		toNext = bundle.getFloat( "to_next" );
		charge = bundle.getInt( "charge" );
	}

	/** Attacks have a 35% chance to chill for 5 turns. */
	public static class IceMagic extends FlavourBuff {
		{ type = buffType.POSITIVE; }

		@Override
		public int icon(){ return SpellSheet.BUFF_ICE; }

		@Override
		public float iconFadePercent(){
			MagicPower magic = of( target );
			return magic == null ? 0 : Math.max( 0, (magic.iceTurns() - visualcooldown()) / magic.iceTurns() );
		}
	}

	public static class IceCooldown extends FlavourBuff {}

	public static class ShieldDelay extends FlavourBuff {}

	/** From spent mana, doesn't fade. */
	public static class WasteShield extends ShieldBuff {
		{ type = buffType.POSITIVE; }

		@Override
		public boolean act(){
			diactivate();
			return true;
		}

		@Override
		public int icon(){ return BuffIndicator.ARMOR; }

		@Override
		public String iconTextDisplay(){ return Integer.toString( shielding() ); }

		@Override
		public String desc(){ return Messages.get( this, "desc", shielding() ); }

		@Override
		public void fx( boolean on ){
			if (on) target.sprite.add( CharSprite.State.SHIELDED );
			else if (target.shielding() == 0) target.sprite.remove( CharSprite.State.SHIELDED );
		}
	}

	/** Blood river: mana a little after a heavy blow. */
	public static class BloodRiver extends FlavourBuff {
		@Override
		public boolean act(){
			MagicPower magic = of( target );
			if (magic != null) magic.gain( ((Hero) target).pointsInTalent( Talent.BLOOD_RIVER ) >= 2 ? 3 : 2, false );
			return super.act();
		}
	}

	/** Malicious speculation: how many curses she saw through. */
	public static class Suspicion extends Buff {
		{ revivePersists = true; }
		public int uses;

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle( bundle );
			bundle.put( "uses", uses );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle( bundle );
			uses = bundle.getInt( "uses" );
		}
	}
}

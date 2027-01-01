/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * FrostBurn: burning by frost, it hurts and slows, from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TimeStasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import java.text.DecimalFormat;

public class FrostBurn extends Buff implements Hero.Doom, Buff.DOTbuff {

	private static final float DURATION = 8f;

	private float left;
	//for tracking burning of hero items
	private int burnt = 0;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	@Override
	public boolean act() {

		if (!target.isAlive() || target.isImmune( getClass() )) {
			detach();
			return true;
		}

		int damage = Random.NormalIntRange( 1, 2 + Dungeon.scalingDepth()/4 );

		if (target instanceof Hero) {
			Hero hero = (Hero) target;
			if (hero.buff( TimekeepersHourglass.timeStasis.class ) == null && hero.buff( TimeStasis.class ) == null) {
				hero.damage( damage, this );
				burnt++;

				//at 4+ turns, there is a (turns-3)/3 chance an item burns
				if (Random.Int( 3 ) < (burnt - 3)) {
					burnt = 0;
					burnItem( hero );
				}
			}
		} else {
			target.damage( damage, this );
		}

		if (target instanceof Thief && ((Thief) target).item != null) {
			Item item = ((Thief) target).item;
			if (!item.unique && item instanceof Scroll && !(item instanceof ScrollOfUpgrade)) {
				target.sprite.emitter().burst( ElmoParticle.FACTORY, 6 );
				((Thief) target).item = null;
			} else if (item instanceof MysteryMeat) {
				target.sprite.emitter().burst( ElmoParticle.FACTORY, 6 );
				((Thief) target).item = new ChargrilledMeat();
			}
		}

		if (Dungeon.level.flamable[target.pos] && Blob.volumeAt( target.pos, FrostFire.class ) == 0) {
			GameScene.add( Blob.seed( target.pos, 4, FrostFire.class ) );
		}

		spend( TICK );
		left -= TICK;
		if (left <= 0) detach();
		else target.needsIncomingDOTUpdate = true;
		return true;
	}

	private void burnItem( Hero hero ) {
		if (hero.belongings.lostInventory()) return;
		ArrayList<Item> burnable = new ArrayList<>();
		//does not reach inside of containers
		for (Item i : hero.belongings.backpack.items) {
			if (!i.unique && ((i instanceof Scroll && !(i instanceof ScrollOfUpgrade)) || i instanceof MysteryMeat)) burnable.add( i );
		}
		if (burnable.isEmpty()) return;
		Item gone = Random.element( burnable ).detach( hero.belongings.backpack );
		GLog.w( Messages.capitalize( Messages.get( this, "burnsup", gone.title() ) ) );
		if (gone instanceof MysteryMeat) {
			FrozenCarpaccio frozen = new FrozenCarpaccio();
			if (!frozen.collect( hero.belongings.backpack )) {
				Dungeon.level.drop( frozen, hero.pos ).sprite.drop();
			}
		}
		Heap.burnFX( hero.pos );
	}

	//reduces speed by 10% for every turn remaining (5% for the Rat King), capping at 50%
	public float speedFactor() {
		return Math.max( 0.5f, 1 - left * (target instanceof RatKingBoss ? 0.05f : 0.1f) );
	}

	public void reignite( Char ch ) {
		left = DURATION;
		ch.needsIncomingDOTUpdate = true;
	}

	public float left() {
		return left;
	}

	@Override
	public void detach() {
		target.needsIncomingDOTUpdate = true;
		super.detach();
	}

	@Override
	public int totalIncomingDMG() {
		return Math.round( left * (1.5f + Dungeon.scalingDepth()/8f) );
	}

	@Override
	public int icon() {
		return BuffIndicator.FIRE;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 0.35f, 0.75f, 1f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (DURATION - left) / DURATION );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( (int) left );
	}

	@Override
	public void fx( boolean on ) {
		if (on) target.sprite.add( CharSprite.State.CHILLED );
		else target.sprite.remove( CharSprite.State.CHILLED );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", dispTurns( left ), new DecimalFormat( "#.##" ).format( (1f - speedFactor())*100f ) );
	}

	@Override
	public void onDeath() {
		Badges.validateDeathFromFire();
		Dungeon.fail( this );
		GLog.n( Messages.get( this, "ondeath" ) );
	}

	private static final String LEFT  = "left";
	private static final String BURNT = "burnt";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
		bundle.put( BURNT, burnt );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		left = bundle.getFloat( LEFT );
		burnt = bundle.getInt( BURNT );
	}
}

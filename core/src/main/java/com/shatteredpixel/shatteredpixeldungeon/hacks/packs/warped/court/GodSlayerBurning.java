/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * GodSlayerBurning: the burn of red fire, three times as fast as fire and not put out by water, from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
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
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.ArrayList;

public class GodSlayerBurning extends Burning {

	public static final float DURATION = 8f;

	private float turns;
	private int burnt = 0;

	{
		type = buffType.NEGATIVE;
		actPriority = BUFF_PRIO - 1;
		announced = true;
	}

	@Override
	public boolean act() {

		if (!target.isAlive() || target.isImmune( getClass() )) {
			detach();
			return true;
		}

		int damage = Random.NormalIntRange( 2, 4 + Dungeon.scalingDepth()/4 );
		Buff.detach( target, Chill.class );

		if (target instanceof Hero) {
			Hero hero = (Hero) target;
			if (hero.buff( TimekeepersHourglass.timeStasis.class ) == null && hero.buff( TimeStasis.class ) == null) {
				hero.damage( damage, this );
				burnt++;

				//at 4+ burns, there is a (burns-3)/3 chance an item burns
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
			if (!item.unique && item instanceof Scroll) {
				target.sprite.emitter().burst( ElmoParticle.FACTORY, 6 );
				((Thief) target).item = null;
			} else if (item instanceof MysteryMeat) {
				target.sprite.emitter().burst( ElmoParticle.FACTORY, 6 );
				((Thief) target).item = new ChargrilledMeat();
			}
		}

		if (Dungeon.level.flamable[target.pos] && Blob.volumeAt( target.pos, GodSlayerFire.class ) == 0) {
			GameScene.add( Blob.seed( target.pos, 4, GodSlayerFire.class ) );
		}

		spend( TICK/3 );
		turns -= TICK/3;
		if (turns <= 0.01f) detach();
		else target.needsIncomingDOTUpdate = true;
		return true;
	}

	private void burnItem( Hero hero ) {
		if (hero.belongings.lostInventory()) return;
		ArrayList<Item> burnable = new ArrayList<>();
		//does not reach inside of containers
		for (Item i : hero.belongings.backpack.items) {
			if (!i.unique && (i instanceof Scroll || i instanceof MysteryMeat || i instanceof FrozenCarpaccio)) burnable.add( i );
		}
		if (burnable.isEmpty()) return;
		Item gone = Random.element( burnable ).detach( hero.belongings.backpack );
		GLog.w( Messages.capitalize( Messages.get( this, "burnsup", gone.title() ) ) );
		Heap.burnFX( hero.pos );
	}

	@Override
	public void reignite( Char ch ) {
		reignite( ch, DURATION );
	}

	@Override
	public void reignite( Char ch, float duration ) {
		turns = Math.max( turns, duration );
		ch.needsIncomingDOTUpdate = true;
	}

	@Override
	public void extend( float duration ) {
		turns += duration;
		if (target != null) target.needsIncomingDOTUpdate = true;
	}

	public float left() {
		return turns;
	}

	@Override
	public int totalIncomingDMG() {
		return Math.round( turns * 3 * (3 + Dungeon.scalingDepth()/8f) );
	}

	@Override
	public int icon() {
		return BuffIndicator.SACRIFICE;
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (DURATION - turns) / DURATION );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( (int) Math.ceil( turns ) );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", dispTurns( turns ) );
	}

	@Override
	public void onDeath() {
		Badges.validateDeathFromFire();
		Dungeon.fail( this );
		GLog.n( Messages.get( this, "ondeath" ) );
	}

	private static final String TURNS = "turns";
	private static final String BURNT = "burnt";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TURNS, turns );
		bundle.put( BURNT, burnt );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		turns = bundle.getFloat( TURNS );
		burnt = bundle.getInt( BURNT );
	}
}

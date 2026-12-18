/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the upgrade goo (F items/UpgradeBlobYellow, UpgradeBlobRed, UpgradeBlobViolet, three copies of one class in
 * the fork): UPGRADE puts +1, +3 or +5 on a chosen item, taking 2 turns. It sells for 30 gold. Its only
 * source is the water of upgrade eating (the well, or the upgrade eater plant).
 *
 * With the upgrade limit rule enabled, only reinforced items can go past +15.
 * UpgradeLimit checks eligibility and caps the number of levels granted.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;

import java.util.ArrayList;

public abstract class UpgradeGoo extends Item {

	public static final String AC_UPGRADE = "UPGRADE";

	private static final float TIME_TO_INSCRIBE = 2f;

	{
		stackable = true;

		bones = true;
	}

	//levels it gives
	public abstract int upgrades();

	// Upgrade limit rule

	//which items the goo can be used on (the fork's WndBag.Mode.UPGRADEABLE: below +15, or reinforced)
	public static boolean allows( Item item ) {
		return item.isUpgradable() && UpgradeLimit.allows( item );
	}

	//how many of its n levels the goo puts on the item (the fork: Math.min(n, 15 - level) unless reinforced)
	public static int levels( Item item, int n ) {
		return UpgradeLimit.levels( item, n );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_UPGRADE );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_UPGRADE )) {
			curUser = hero;
			GameScene.selectItem( itemSelector );
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	private void upgrade( Item item ) {

		detach( curUser.belongings.backpack );

		GLog.w( Messages.get( UpgradeGoo.class, "upgraded", item.name() ) );

		item.upgrade( levels( item, upgrades() ) );

		curUser.sprite.operate( curUser.pos );
		curUser.sprite.emitter().start( Speck.factory( Speck.UP ), 0.2f, 3 );
		Badges.validateItemLevelAquired( item );
		curUser.updateHT( false );

		curUser.spend( TIME_TO_INSCRIBE );
		curUser.busy();

		updateQuickslot();
	}

	@Override
	public int value() {
		return 30 * quantity;
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc" ) + "\n\n" + Messages.get( UpgradeGoo.class, "levels", upgrades() );
	}

	private final WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get( UpgradeGoo.class, "select" );
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return allows( item );
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null && UpgradeLimit.allows( item )) {
				UpgradeGoo.this.upgrade( item );
			}
		}
	};
}

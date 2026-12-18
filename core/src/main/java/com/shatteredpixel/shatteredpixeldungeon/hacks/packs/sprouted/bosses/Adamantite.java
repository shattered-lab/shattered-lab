/*
 * Shattered Lab, Sprouted: lairs.
 * Sprouted's second blacksmith's reinforcement, available directly from the material.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;

import java.util.ArrayList;

public abstract class Adamantite extends Item {

	public static final String AC_REINFORCE = "REINFORCE";
	public static final int COST = 50;

	{
		unique = true;
	}

	protected abstract Class<? extends Item> targetType();

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> out = super.actions( hero );
		if (UpgradeLimit.active()) out.add( AC_REINFORCE );
		return out;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		return AC_REINFORCE.equals( action ) ? Messages.get( Adamantite.class, "ac_reinforce" ) : super.actionName( action, hero );
	}

	public boolean eligible( Item item ) {
		return targetType().isInstance( item ) && item.isIdentified() && !item.cursed
				&& item.trueLevel() >= 0 && item.isUpgradable() && !UpgradeLimit.reinforced( item );
	}

	private int darkGold( Hero hero ) {
		int amount = 0;
		for (DarkGold gold : hero.belongings.getAllItems( DarkGold.class )) {
			amount += Math.min( COST, gold.quantity() );
			if (amount >= COST) break;
		}
		return amount;
	}

	public boolean reinforce( Hero hero, Item target ) {
		if (!UpgradeLimit.active() || !hero.belongings.backpack.contains( this )
				|| !hero.belongings.contains( target ) || !eligible( target ) || darkGold( hero ) < COST) return false;

		int remaining = COST;
		for (DarkGold gold : hero.belongings.getAllItems( DarkGold.class )) {
			int take = Math.min( remaining, gold.quantity() );
			if (take == gold.quantity()) gold.detachAll( hero.belongings.backpack );
			else gold.quantity( gold.quantity() - take );
			remaining -= take;
			if (remaining == 0) break;
		}
		detach( hero.belongings.backpack );
		target.shdReinforced = true;
		updateQuickslot();
		return true;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (!AC_REINFORCE.equals( action ) || !UpgradeLimit.active() || !hero.belongings.backpack.contains( this )) return;
		if (darkGold( hero ) < COST) {
			GLog.w( Messages.get( Adamantite.class, "not_enough", COST ) );
			return;
		}
		GameScene.selectItem( new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get( Adamantite.class, "select" );
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return eligible( item );
			}

			@Override
			public void onSelect( Item item ) {
				if (item != null && reinforce( hero, item )) {
					GLog.p( Messages.get( Adamantite.class, "reinforced", item.name() ) );
					Badges.validateItemLevelAquired( item );
					hero.spendAndNext( 2f );
				}
			}
		} );
	}
}

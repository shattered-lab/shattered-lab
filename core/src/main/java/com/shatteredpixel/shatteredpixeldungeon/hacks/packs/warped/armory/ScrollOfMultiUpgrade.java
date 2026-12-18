/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * ScrollOfMultiUpgrade: from Warped Pixel Dungeon (GabriWar, GPLv3). Upgrades an item five times and
 * removes its curse. Always known, a stand-alone scroll.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.InventoryScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;

public class ScrollOfMultiUpgrade extends InventoryScroll {

	{
		image = ArmorySheet.SCROLL_MULTI_UPGRADE;
		talentChance = 0;
	}

	//a fixed look and always known: not part of the random scroll labels
	@Override
	public void reset(){
		super.reset();
		image = ArmorySheet.SCROLL_MULTI_UPGRADE;
	}

	@Override
	public boolean isKnown(){
		return true;
	}

	@Override
	protected boolean usableOnItem( Item item ){
		return item.isUpgradable() && com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit.allows( item );
	}

	@Override
	protected void onItemSelected( Item item ){
		ScrollOfRemoveCurse.uncurse( curUser, item );
		for (int i = 0, levels = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit.levels( item, 5 ); i < levels; i++){
			item.upgrade();
		}
		GLog.p( Messages.get( this, "upgrade", item.name() ) );
		Badges.validateItemLevelAquired( item );
		curUser.sprite.emitter().start( Speck.factory( Speck.UP ), 0.2f, 3 );
	}

	@Override
	public int value(){
		return 200 * quantity;
	}
}

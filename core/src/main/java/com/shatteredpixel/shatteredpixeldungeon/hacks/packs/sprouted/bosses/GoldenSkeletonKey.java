/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/keys/GoldenSkeletonKey.java and its use in Hero.actOpenChest): the golden skeleton key the
 * hermit crabs drop. It opens a locked or crystal chest next to the hero (or under them) and is used up.
 * Port note: in the fork the key was used when the hero opened such a chest without its own key; 4.0.2
 * keeps keys in the journal, not the backpack, so here the key has its own UNLOCK action: with more than
 * one chest in reach the hero picks one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class GoldenSkeletonKey extends Item {

	public static final String AC_UNLOCK = "UNLOCK";

	private static final ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0xFFFFCC );

	{
		image = BossSheet.GOLDEN_KEY;
		stackable = true;
		unique = true;
		defaultAction = AC_UNLOCK;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_UNLOCK );
		return actions;
	}

	//whether the key opens the heap
	public static boolean opens( Heap heap ) {
		return heap != null && (heap.type == Heap.Type.LOCKED_CHEST || heap.type == Heap.Type.CRYSTAL_CHEST);
	}

	//the chests in reach of the hero: under them and next to them
	public static ArrayList<Integer> chests( Hero hero ) {
		ArrayList<Integer> out = new ArrayList<>();
		if (opens( Dungeon.level.heaps.get( hero.pos ) )) out.add( hero.pos );
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = hero.pos + n;
			if (cell >= 0 && cell < Dungeon.level.length() && opens( Dungeon.level.heaps.get( cell ) )) out.add( cell );
		}
		return out;
	}

	@Override
	public void execute( final Hero hero, String action ) {
		if (!action.equals( AC_UNLOCK )) {
			super.execute( hero, action );
			return;
		}
		ArrayList<Integer> cells = chests( hero );
		if (cells.isEmpty()) {
			GLog.w( Messages.get( GoldenSkeletonKey.class, "no_chest" ) );
		} else if (cells.size() == 1) {
			unlock( hero, cells.get( 0 ) );
		} else {
			GameScene.selectCell( new CellSelector.Listener() {
				@Override
				public void onSelect( Integer cell ) {
					if (cell != null && chests( hero ).contains( cell )) unlock( hero, cell );
				}

				@Override
				public String prompt() {
					return Messages.get( GoldenSkeletonKey.class, "prompt" );
				}
			} );
		}
	}

	//opens the chest at the cell, using up one key
	public void unlock( Hero hero, int cell ) {
		Heap heap = Dungeon.level.heaps.get( cell );
		if (!opens( heap )) return;
		detach( hero.belongings.backpack );
		updateQuickslot();
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		heap.open( hero );
		hero.spendAndNext( Key.TIME_TO_UNLOCK );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}

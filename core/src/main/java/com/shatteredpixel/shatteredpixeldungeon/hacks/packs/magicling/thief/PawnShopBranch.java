/*
 * Shattered Lab, content pack "Magic Ling: the nimble thief".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * PawnShopBranch: the thief's pawn shop, branch 28, one floor with the goods of floor 11. The hero gets there with the
 * thief he spared and leaves to where he met him. There's no gate in the Library; the bestiary can call the thief.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.thief;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

public class PawnShopBranch extends Branch {

	public static final int ID = 28, DEPTH = 11;

	@Override public int id(){ return ID; }
	@Override public int entryDepth(){ return DEPTH; }
	@Override public Level newLevel( int depth ){ return depth == DEPTH ? new PawnShopLevel() : null; }
	@Override public boolean libraryGate(){ return false; }
	@Override public boolean noTeleport(){ return true; }
	@Override public int signColor(){ return 0xB8A88C; }

	/** Where the thief met the hero; kept by the party until it leaves the shop. */
	public static class WayBack extends Buff {
		{ revivePersists = true; }

		public int depth, branch, pos;

		@Override public int icon(){ return BuffIndicator.NONE; }

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "depth", depth );
			b.put( "branch", branch );
			b.put( "cell", pos );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			depth = b.getInt( "depth" );
			branch = b.getInt( "branch" );
			pos = b.getInt( "cell" );
		}
	}

	public static void enter( Hero hero ){
		WayBack w = Buff.affect( Party.keeper(), WayBack.class );
		w.depth = Dungeon.depth;
		w.branch = Dungeon.branch;
		w.pos = hero.pos;
		travel( DEPTH, ID, PawnShopLevel.ARRIVAL );
	}

	static void travel( int depth, int branch, int pos ){
		Level.beforeTransition();
		Invisibility.dispel();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = branch;
		InterlevelScene.returnPos = pos;
		Game.switchScene( InterlevelScene.class );
	}
}

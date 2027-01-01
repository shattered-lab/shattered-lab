/*
 * Shattered Lab, content pack "Magic Ling: Christmas".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * ChocoInnBranch: a clearing in the winter forest with Choco and her Christmas tree, branch 27.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas;

import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.noosa.Image;

public class ChocoInnBranch extends Branch {

	public static final int ID = 27, DEPTH = 1;

	@Override public int id(){ return ID; }
	@Override public int entryDepth(){ return DEPTH; }
	@Override public Level newLevel( int depth ){ return depth == DEPTH ? new ChocoInnLevel() : null; }
	@Override public boolean noTeleport(){ return true; }
	@Override public int signColor(){ return 0xFF6A5A; }
	@Override public Image icon(){ return new Image( MagicLingChristmas.DIR + "choco.png", 0, 0, 16, 16 ); }
}

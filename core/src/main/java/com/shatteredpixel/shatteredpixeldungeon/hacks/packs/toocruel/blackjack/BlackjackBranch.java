// The Blackjack shop as a branch (Too Cruel Trials, Blackjack): branch 13, a shop level at the depth of any floor it
// is entered from. There is no gate in the Library; the keeper on a floor takes the hero in and out. Teleports and
// the Lab's own travel are off in the shop: the keeper is the way out.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack;

import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

public class BlackjackBranch extends Branch {

	public static final int ID = 13;

	@Override
	public int id(){
		return ID;
	}

	@Override
	public int entryDepth(){
		return 1;
	}

	//the shop can be at any depth of the main dungeon (and of a pack branch past it, which keeps its own loading art)
	@Override
	public int lastDepth(){
		return 26;
	}

	@Override
	public Level newLevel(int depth){
		return depth >= 1 && depth <= 29 ? new BlackjackShopLevel() : null;
	}

	@Override
	public boolean libraryGate(){
		return false;
	}

	@Override
	public boolean noTeleport(){
		return true;
	}

	@Override
	public boolean labTravel(){
		return false;
	}

	@Override
	public int lookRegion(int depth){
		return Math.max(1, Math.min(5, (depth + 4) / 5));
	}

	@Override
	public int signColor(){
		return BlackjackToken.COLOR;
	}
}

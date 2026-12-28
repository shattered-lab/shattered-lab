/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * branch 20, the Sprouted side levels, which the fork kept at fixed depths past 26 (F Dungeon.newLevel).
 * Depths 26 to 29 are the key levels (the fork's 27 to 30): Field, Battle, Fishing and the gold vault.
 * Depths 21 to 23 are the book levels (the fork's 31 to 33): the Catacomb, the Fortress and the Chasm, and 24
 * is the Chasm's bottom (the fork's dead end at 34), where a fall in the Chasm lands. 25 is never used (a
 * boss depth for the game). The branch has no Library gate: only the items lead in and out. Each visit to a
 * key or book level builds it anew (SproutedPortal.go with rebuild), counted in SproutedState.keyVisits.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

public class SproutedBranch extends Branch {

	public static final int ID = 20;
	public static final int FIRST = 21, LAST = 29;
	public static final int FIELD = 26, BATTLE = 27, FISHING = 28, VAULT = 29;
	public static final int CATACOMB = 21, FORTRESS = 22, CHASM = 23, CHASM_BOTTOM = 24;

	@Override
	public int id() {
		return ID;
	}

	@Override
	public int entryDepth() {
		return FIRST;
	}

	@Override
	public int lastDepth() {
		return LAST;
	}

	@Override
	public Level newLevel( int depth ) {
		Level level;
		switch (depth) {
			case FIELD:   level = new FieldLevel();     break;
			case BATTLE:  level = new BattleLevel();    break;
			case FISHING: level = new FishingLevel();   break;
			case VAULT:   level = new GoldVaultLevel(); break;
			case CATACOMB: level = new CatacombLevel(); break;
			case FORTRESS: level = new FortressLevel(); break;
			case CHASM:    level = new ChasmLevel();    break;
			//no visit counted: the bottom is built the same each time and never kept (a DeadEndLevel)
			case CHASM_BOTTOM: return new ChasmBottomLevel();
			default:      return null;
		}
		if (Dungeon.hero() != null) SproutedState.get().keyVisits++;
		return level;
	}

	@Override
	public boolean libraryGate() {
		return false;
	}

	@Override
	public boolean noTeleport() {
		return true;
	}

	//loading art: forest and battlefield as the sewers and prison, the fishing cave as the caves, the vault
	//as the dwarven city; the book levels as their tiles (Catacomb sewers, Fortress city, Chasm prison, its
	//bottom caves)
	@Override
	public int lookRegion( int depth ) {
		switch (depth) {
			case FIELD:   return 1;
			case BATTLE:  return 2;
			case FISHING: return 3;
			case VAULT:   return 4;
			case CATACOMB: return 1;
			case FORTRESS: return 4;
			case CHASM:    return 2;
			case CHASM_BOTTOM: return 3;
			default:      return super.lookRegion( depth );
		}
	}
}

// SPDX-License-Identifier: GPL-3.0-or-later
// Adapted from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.noosa.Image;

public class SaucerBranch extends Branch {
	public static final int ID=22, FIRST=21, LAST=25;
	public static class GuardianDefeated extends Buff {{revivePersists=true;}}
	public static class CommanderDefeated extends Buff {{revivePersists=true;}}
	public static void markGuardianDefeated(Hero h){if(h!=null)Buff.affect(Party.keeper(),GuardianDefeated.class);}
	public static void markCommanderDefeated(Hero h){if(h!=null)Buff.affect(Party.keeper(),CommanderDefeated.class);}
	public static boolean commanderDefeated(){return Party.keeper()!=null&&Party.keeper().buff(CommanderDefeated.class)!=null;}
	@Override public boolean open(){
		return super.open()&&Party.keeper()!=null&&Party.keeper().buff(GuardianDefeated.class)!=null;
	}
	@Override public int id(){return ID;}
	@Override public int entryDepth(){return FIRST;}
	@Override public int lastDepth(){return LAST;}
	@Override public boolean libraryGate(){return false;}
	@Override public boolean noTeleport(){return true;}
	@Override public int signColor(){return AntiworldDoor.COLOR;}
	@Override public Document loreDoc(Document regionDoc){return null;}
	@Override public Image icon(){return new Image(AntiworldAlien.SPRITES+"alien_old_commander.png",0,0,80,80);}
	@Override public Level newLevel(int depth){
		if(depth<FIRST||depth>LAST||!open())return null;
		return depth==LAST?new SaucerLevel.Arena():new SaucerLevel();
	}
}

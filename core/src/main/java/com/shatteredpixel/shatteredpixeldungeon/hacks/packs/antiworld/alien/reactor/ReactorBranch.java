package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.AntiworldAlien;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.noosa.Image;

public final class ReactorBranch extends Branch {
    public static final int ID=23,FIRST=21,LAST=25,SAUCER_ID=22,SAUCER_BOSS_DEPTH=25;
    /** Awarded by the completed Old Commander route, never by merely reaching the Saucer. */
    public static class Access extends Buff { {revivePersists=true;} }
    @Override public int id(){return ID;}
    @Override public int entryDepth(){return FIRST;}
    @Override public int lastDepth(){return LAST;}
    @Override public boolean libraryGate(){return false;}
    @Override public boolean noTeleport(){return true;}
    @Override public int signColor(){return AntiworldDoor.COLOR;}
    @Override public Document loreDoc(Document doc){return null;}
    @Override public Image icon(){return new Image(AntiworldAlien.SPRITES+"alien_reactor_survivor.png",0,0,48,48);}
    @Override public boolean open(){return super.open()&&Party.keeper()!=null&&Party.keeper().buff(Access.class)!=null;}
    @Override public Level newLevel(int depth){return depth<FIRST||depth>LAST?null:depth==LAST?new ReactorLevel.Arena():new ReactorLevel();}
    public static void unlock(Hero h){if(h!=null)Buff.affect(Party.keeper(),Access.class);}
    /** Call only from the Saucer Arena's defeated exit. */
    public static boolean enter(Hero h){
        Branch branch=Branches.byId(ID);
        if(Dungeon.branch!=SAUCER_ID||Dungeon.depth!=SAUCER_BOSS_DEPTH||branch==null||!Party.isHero(h)||!h.isAlive())return false;
        unlock(h);
        if(!branch.open())return false;
        Branches.enter(branch,new LevelTransition(Dungeon.level,h.pos,LevelTransition.Type.BRANCH_EXIT,FIRST,ID,LevelTransition.Type.REGULAR_ENTRANCE));
        return true;
    }
}

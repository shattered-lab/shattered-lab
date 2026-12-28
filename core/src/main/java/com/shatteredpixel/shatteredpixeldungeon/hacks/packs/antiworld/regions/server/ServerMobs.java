// SPDX-License-Identifier: GPL-3.0-or-later
// Ported from Antiworld Pixel Dungeon, ServerMobs.java.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.*;
import java.util.ArrayList;

/** Shared server-room actors and electrical attacks. Numeric balance is isolated here. */
public final class ServerMobs {
    private ServerMobs(){}
    public static final int JUNIOR_HP=12, ROBOT_HP=10, SYSADMIN_HP=22;
    public static void spark(Mob source, Char target){
        if(source.sprite!=null && target.sprite!=null && source.sprite.parent!=null && (source.sprite.visible || target.sprite.visible)){
            source.sprite.parent.add(new Lightning(source.pos,target.pos,null));
            Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
        }
    }
    public static boolean operator(Char ch){return ch instanceof Junior || ch instanceof Sysadmin || ch instanceof BlueMonk || ch instanceof BlueSenior;}
    public static boolean hasOperator(Mob robot){
        if(Dungeon.level==null)return false;
        for(Mob m:Dungeon.level.mobs)if(ServerRules.powersRobot(m.isActive(),m.isAlive(),m.alignment==robot.alignment,operator(m),Dungeon.level.distance(m.pos,robot.pos)))return true;
        return false;
    }
    private static boolean free(int cell) {
        return Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell]
                && !Dungeon.level.pit[cell] && Actor.findChar(cell) == null;
    }
    public static Mob variant(Mob nativeMob){
        if(nativeMob instanceof Ghoul)return new Junior();
        if(nativeMob instanceof Warlock)return new Sysadmin();
        if(nativeMob instanceof Senior)return new BlueSenior();
        if(nativeMob instanceof Monk)return new BlueMonk();
        if(nativeMob instanceof Golem)return new Marvel();
        if(nativeMob instanceof Elemental.FireElemental || nativeMob instanceof Elemental.FrostElemental)return new Elemental.ShockElemental();
        return nativeMob;
    }
    public static class Junior extends Ghoul {
        private boolean robotIssued;
        {HP=HT=JUNIOR_HP;defenseSkill=8;spriteClass=ServerSprites.Junior.class;}
        @Override public int damageRoll(){return Random.NormalIntRange(3,7);}
        @Override public int drRoll(){return 0;}
        /** A single robot per junior, including partners and boss summons; survives save/revive. */
        @Override protected boolean act(){
            if (partnerID == -1) issuePartner();
            if(!robotIssued){
                ArrayList<Integer> free=new ArrayList<>();
                for(int offset:PathFinder.NEIGHBOURS8){int cell=pos+offset;if(free(cell))free.add(cell);}
                if(!free.isEmpty()){
                    Robot robot=new Robot();robot.pos=Random.element(free);robot.alignment=alignment;
                    if(properties.contains(Property.BOSS_MINION)){robot.bossMinion();}
                    robot.state=state==SLEEPING?robot.SLEEPING:robot.WANDERING;
                    robotIssued=true;GameScene.add(robot);Dungeon.level.occupyCell(robot);
                }
            }
            return super.act();
        }
        private void issuePartner() {
            ArrayList<Integer> cells = new ArrayList<>();
            for (int n : PathFinder.NEIGHBOURS4) {
                int cell = pos + n;
                if (free(cell) && (!properties().contains(Property.LARGE) || Dungeon.level.openSpace[cell])) cells.add(cell);
            }
            if (cells.isEmpty()) return;
            Junior partner = new Junior();
            partner.pos = Random.element(cells);
            partner.alignment = alignment;
            if (state != SLEEPING) partner.state = partner.WANDERING;
            partner.partnerID = id();
            partnerID = partner.id();
            GameScene.add(partner);
            Dungeon.level.occupyCell(partner);
            if (sprite != null && sprite.visible) Actor.add(new Pushing(partner, pos, partner.pos));
            for (Buff b : buffs()) if (b.revivePersists) Buff.affect(partner, b.getClass());
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("robot_issued",robotIssued);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);robotIssued=b.getBoolean("robot_issued");}
    }
    public static class Robot extends Mob {
        {HP=HT=ROBOT_HP;defenseSkill=8;EXP=0;maxLvl=21;lootChance=0;spriteClass=ServerSprites.Robot.class;properties.add(Property.INORGANIC);}
        private void bossMinion(){properties.add(Property.BOSS_MINION);maxLvl=-2;}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);if(maxLvl==-2)properties.add(Property.BOSS_MINION);}
        @Override public int damageRoll(){return Random.NormalIntRange(2,5);}
        @Override public int attackSkill(Char target){return 14;}
    }
    public static class Sysadmin extends Warlock {
        {HP=HT=SYSADMIN_HP;defenseSkill=10;spriteClass=ServerSprites.Sysadmin.class;}
        @Override public int damageRoll(){return Random.NormalIntRange(3,7);}
        @Override public int drRoll(){return 0;}
        @Override protected void zap(){
            spend(2*TICK);Invisibility.dispel(this);
            Char victim=enemy;if(victim==null || !victim.isAlive())return;
            if(hit(this,victim,true)){
                int dmg=Math.round(Random.NormalIntRange(12,18)*AscensionChallenge.statModifier(this));
                victim.damage(dmg,new Shocking());
                if(Party.isHero(victim) && !victim.isAlive()){Badges.validateDeathFromEnemyMagic();Dungeon.fail(this);}
            }else if(victim.sprite!=null)victim.sprite.showStatus(CharSprite.NEUTRAL,victim.defenseVerb());
        }
    }
    public static class BlueMonk extends Monk {{spriteClass=ServerSprites.Monk.class;}}
    public static class BlueSenior extends Senior {{spriteClass=ServerSprites.Senior.class;}}
    public static class Marvel extends Golem {
        {spriteClass=ServerSprites.Marvel.class;}
        public boolean powered(){return hasOperator(this);}
        @Override protected boolean act(){if(!powered()){if(sprite!=null)sprite.idle();spend(TICK);return true;}return super.act();}
        @Override public int defenseSkill(Char enemy){return powered()?super.defenseSkill(enemy):0;}
        @Override public int drRoll(){return powered()?super.drRoll():0;}
        @Override protected boolean doAttack(Char target){
            if(sprite!=null && target.sprite!=null && (sprite.visible || target.sprite.visible)){
                sprite.attack(target.pos);return false;
            }
            shock(target);return true;
        }
        @Override public void onAttackComplete(){shock(enemy);next();}
        private void shock(Char target){
            spend(attackDelay());Invisibility.dispel(this);
            if(target==null || !target.isAlive() || !powered())return;
            spark(this,target);
            if(hit(this,target,true)){
                int dmg=Math.round(damageRoll()*AscensionChallenge.statModifier(this));
                target.damage(dmg,new Shocking());
                if(Party.isHero(target) && !target.isAlive())Dungeon.fail(this);
            }else if(target.sprite!=null)target.sprite.showStatus(CharSprite.NEUTRAL,target.defenseVerb());
        }
    }
    public static class BossJunior extends Junior {{properties.add(Property.BOSS_MINION);state=HUNTING;partnerID=-2;}}
    public static class BossSysadmin extends Sysadmin {
        {properties.add(Property.BOSS_MINION);state=HUNTING;}
        @Override protected void zap(){if(Party.isHero(enemy) && !(Dungeon.level instanceof ServerBossLevel.Arena))Statistics.bossScores[3]-=400;super.zap();}
    }
    public static class BossMarvel extends Marvel {{properties.add(Property.BOSS_MINION);state=HUNTING;}}
    public static class TeamLead extends Mob {
        {HP=HT=1;EXP=40;defenseSkill=-10;state=PASSIVE;properties.add(Property.BOSS);properties.add(Property.IMMOVABLE);spriteClass=ServerSprites.TeamLead.class;}
        @Override public int drRoll(){return -10;}
        @Override public int defenseSkill(Char enemy){return -10;}
        @Override protected boolean act(){if(Dungeon.level.heroFOV[pos] && !BossHealthBar.isAssigned())notice();return super.act();}
        @Override public void notice(){
            super.notice();
            if (Dungeon.level instanceof ServerBossLevel && ((ServerBossLevel) Dungeon.level).owns(this)) BossHealthBar.assignBoss(this);
        }
        @Override public void die(Object cause){
            super.die(cause);
            if (Dungeon.level instanceof ServerBossLevel && ((ServerBossLevel)Dungeon.level).finishTeamLead(this)) {
                yell(Messages.get(this, "defeated"));
            }
        }
    }
}

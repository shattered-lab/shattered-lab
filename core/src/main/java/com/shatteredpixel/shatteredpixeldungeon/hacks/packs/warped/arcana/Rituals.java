package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WraithSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Rituals extends ModRule {
	public static final String ID = "warped_rituals";
	private static final int BONE = 1, PACT = 2, PIT = 3, OBELISK = 4;
	private static boolean claimed;

	@Override public String id(){ return ID; }
	@Override public void store(Bundle b){ b.put("warped_crimson",claimed); }
	@Override public void restore(Bundle b){ claimed=b.getBoolean("warped_crimson"); }

	public static int kind(long seed,int depth){
		if (depth<3 || depth>24 || depth%5==0) return 0;
		java.util.Random rng=new java.util.Random(seed ^ 0xDFA847L);
		List<Integer> order=Arrays.asList(BONE,PACT,PIT,OBELISK);
		Collections.shuffle(order,rng);
		int floor=3+rng.nextInt(3);
		for (int index=0;floor<=depth;index++){
			if (floor%5==0) floor++;
			if (floor==depth) return order.get(index%4);
			floor+=4+rng.nextInt(2);
		}
		return 0;
	}

	public static void rooms(ArrayList<Room> rooms){
		if (Dungeon.branch==0 && ModRules.on(ID) && kind(Dungeon.seed,Dungeon.depth)!=0)
			rooms.add(new Chamber());
	}

	private static int turns(){ return (int)(Statistics.duration+Actor.now()); }
	public static boolean night(){ return turns()%2500>=1500; }

	public static class Chamber extends SpecialRoom {
		@Override public int minWidth(){ return 7; }
		@Override public int minHeight(){ return 7; }
		@Override public int maxWidth(){ return 9; }
		@Override public int maxHeight(){ return 9; }
		@Override public boolean canPlaceWater(Point p){ return false; }
		@Override public boolean canPlaceGrass(Point p){ return false; }
		@Override public boolean canPlaceTrap(Point p){ return false; }
		@Override public void paint(Level l){
			int k=kind(Dungeon.seed,Dungeon.depth);
			Painter.fill(l,this,Terrain.WALL);
			Painter.fill(l,this,1,Terrain.EMPTY_SP);
			int c=(left+right)/2+(top+bottom)/2*l.width();
			Painter.set(l,c,k==OBELISK?Terrain.STATUE:Terrain.PEDESTAL);
			Blob.seed(c,k,Site.class,l);
			for (int x : new int[]{left+1,right-1})
				for (int y : new int[]{top+1,bottom-1}) Painter.set(l,x+y*l.width(),Terrain.EMPTY_DECO);
			if (k==BONE){
				for (int at : new int[]{c-2*l.width(),c+2*l.width()}) l.drop(Generator.random(),at).type=Heap.Type.SKELETON;
			}
			entrance().set(Door.Type.REGULAR);
		}
	}

	public static class Site extends Blob {
		private int blood, last=-1, lastHero=-1;
		private boolean hinted;
		{ actPriority=MOB_PRIO-1; }
		@Override protected void evolve(){
			for (int y=area.top;y<area.bottom;y++) for (int x=area.left;x<area.right;x++){
				int at=x+y*Dungeon.level.width(), k=cur[at];
				if (k==0) continue;
				if (k<10 && activate(at,k)){
					GLog.p(Messages.get(this,"done"));
					k+=10;
				}
				off[at]=k;
				volume+=k;
			}
		}

		@Override public String tileDesc(){
			if (volume>=10) return Messages.get(this,"spent");
			return Messages.get(this,"site"+volume,price())+" "+Messages.get(this,night()?"night":"day");
		}

		private int price(){ return 100*(Dungeon.depth/5+1); }

		private boolean activate(int at,int k){
			Hero h=Party.nearestOrFirst(at);
			if (h==null || !h.isAlive()) return false;
			if (h.id()!=lastHero){ lastHero=h.id(); last=-1; }
			if (k==OBELISK){
				if (!night() || !Dungeon.level.adjacent(at,h.pos)){ last=-1; return false; }
				if (last>h.HP) blood+=last-h.HP;
				last=h.HP;
				if (blood<Math.max(8,h.HT/5)) return false;
				Buff.affect(h,Moon.class);
				return true;
			}
			Heap heap=Dungeon.level.heaps.get(at);
			if (heap==null || heap.type!=Heap.Type.HEAP) return false;
			for (Item item : new ArrayList<>(heap.items)){
				if (k==BONE && (!(item instanceof Ankh) || ((Ankh)item).isBlessed())) continue;
				if (k==PACT && (!(item instanceof Gold) || item.quantity()<price())) continue;
				if (k==PIT && (item.unique || !(item instanceof EquipableItem || item instanceof Wand))) continue;
				if (!night()){
					if (!hinted && Dungeon.level.heroFOV[at]){ hinted=true; GLog.i(Messages.get(this,"day")); }
					return false;
				}
				if (k==PACT){
					if (!shade(at)) return false;
					if (item.quantity()>price()) item.quantity(item.quantity()-price());
					else heap.remove(item);
				} else if (k==BONE){
					((Ankh)item).bless();
					if (heap.sprite!=null) heap.sprite.view(heap);
				} else {
					heap.remove(item);
					Buff.affect(h,Favour.class).kills+=item.cursed?8:5;
				}
				return true;
			}
			return false;
		}

		private boolean shade(int at){
			for (int delta : PathFinder.NEIGHBOURS8){
				int cell=at+delta;
				if (!Dungeon.level.passable[cell] || Actor.findChar(cell)!=null) continue;
				Shade ally=new Shade();
				ally.pos=cell;
				GameScene.add(ally);
				return true;
			}
			return false;
		}
		@Override public void storeInBundle(Bundle b){ super.storeInBundle(b); b.put("blood",blood); b.put("hinted",hinted); }
		@Override public void restoreFromBundle(Bundle b){ super.restoreFromBundle(b); blood=b.getInt("blood"); hinted=b.getBoolean("hinted"); }
	}

	public static class Shade extends Mob {
		private int threat=Math.max(1,Dungeon.depth);
		{
			spriteClass=WraithSprite.class;
			alignment=Alignment.ALLY;
			intelligentAlly=true;
			state=WANDERING;
			flying=true;
			EXP=0;
			maxLvl=-2;
			properties.add(Property.UNDEAD);
			properties.add(Property.INORGANIC);
			HP=HT=12+threat*4;
			defenseSkill=4+threat;
		}
		@Override protected boolean act(){
			if (!night()){ die(null); return true; }
			return super.act();
		}
		@Override public int damageRoll(){ return Random.NormalIntRange(1+threat/2,4+threat); }
		@Override public int attackSkill(Char target){ return 10+threat; }
		@Override public int drRoll(){ return super.drRoll()+Random.NormalIntRange(0,threat/3); }
		@Override public void storeInBundle(Bundle b){ super.storeInBundle(b); b.put("threat",threat); }
		@Override public void restoreFromBundle(Bundle b){ super.restoreFromBundle(b); threat=b.getInt("threat"); defenseSkill=4+threat; }
	}

	public static class Favour extends Buff {
		public int kills;
		{ type=buffType.POSITIVE; }
		@Override public int icon(){ return BuffIndicator.CORRUPT; }
		@Override public String iconTextDisplay(){ return Integer.toString(kills); }
		@Override public String desc(){ return Messages.get(this,"desc",kills); }
		@Override public void storeInBundle(Bundle b){ super.storeInBundle(b); b.put("kills",kills); }
		@Override public void restoreFromBundle(Bundle b){ super.restoreFromBundle(b); kills=b.getInt("kills"); }
	}

	public static void killed(Mob mob){
		if (Dungeon.hero()==null || !ModRules.on(ID)) return;
		Favour f=Char.partyBuff(Favour.class);
		if (f!=null && mob.EXP>0 && Dungeon.hero().lvl<=mob.maxLvl+2){
			Dungeon.level.drop(Generator.random(),mob.pos);
			if (--f.kills<=0) f.detach();
		}
		if (mob.buff(Hunter.class)!=null && Char.partyBuff(Moon.class)!=null){
			Dungeon.level.drop(claimed?Generator.random(Generator.Category.RING):new CrimsonPhase(),mob.pos);
			claimed=true;
		}
	}

	public static class Moon extends Buff {
		private int left=400;
		private boolean sent;
		@Override public boolean act(){
			if (--left<=0){ detach(); return true; }
			if (!sent && left<=350 && Dungeon.level instanceof RegularLevel && !Dungeon.bossLevel() && target.buff(LockedFloor.class)==null){
				Mob hunter=Dungeon.level.createMob();
				int at=hunter==null?-1:Dungeon.level.randomRespawnCell(hunter);
				if (at>=0){
					sent=true;
					hunter.pos=at;
					hunter.state=hunter.HUNTING;
					Buff.affect(hunter,Hunter.class);
					GameScene.add(hunter);
					hunter.beckon(target.pos);
					GLog.n(Messages.get(this,"hunt"));
				}
			}
			spend(TICK);
			return true;
		}
		@Override public void storeInBundle(Bundle b){ super.storeInBundle(b); b.put("left",left); b.put("sent",sent); }
		@Override public void restoreFromBundle(Bundle b){ super.restoreFromBundle(b); left=b.getInt("left"); sent=b.getBoolean("sent"); }
	}

	public static class Hunter extends ChampionEnemy {
		{ color=0xD81818; rays=6; }
		@Override public boolean act(){
			if (Char.partyBuff(Moon.class)==null){ detach(); return true; }
			spend(TICK);
			return true;
		}
		@Override public float meleeDamageFactor(){ return 1.33f; }
		@Override public float damageTakenFactor(){ return 0.67f; }
	}

	public static class CrimsonPhase extends Trinket {
		{ image=ItemSpriteSheet.SUNDIAL; }
		@Override protected int upgradeEnergyCost(){ return 6+2*level(); }
		@Override public String statsDesc(){ return Messages.get(this,"stats",50+25*buffedLvl()); }
		public static float regen(){
			if (!ModRules.on(ID) || !night()) return 1f;
			int level=trinketLevel(CrimsonPhase.class);
			return level<0?1f:1.5f+.25f*level;
		}
	}
}

/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * Rituals: the ritual rooms, the blood moon and its hunter, the pact shade, the pit's favour and the Crimson
 * Phase of Warped Pixel Dungeon (GabriWar, GPLv3). One rule keeps them together. The fork's seasons, weather
 * and sky are not ported, so the night is 1000 of every 2500 turns (the average of the fork's seasons) and the
 * red moon is a buff of a hero; the calendar only decides, as there, when a moon may rise by itself (one a
 * season of 91 days) and the day on which a pact pays twice.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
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
import com.shatteredpixel.shatteredpixeldungeon.sprites.WraithSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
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
	private static final int CYCLE = 2500, NIGHTFALL = 1500, SEASON = 91, YEAR = 364;
	private static final float NIGHTLY_CHANCE = 0.10f;
	private static boolean claimed;          //the Crimson Phase has been won this run
	private static int lastSeason = -1;      //of the last moon that rose by itself
	private static int wasNight = -1;        //-1: not looked yet this run

	@Override public String id(){ return ID; }
	@Override public void store(Bundle b){ b.put("warped_crimson",claimed); b.put("warped_moon_season",lastSeason); b.put("warped_night",wasNight); }
	@Override public void restore(Bundle b){ claimed=b.getBoolean("warped_crimson");
		lastSeason=b.contains("warped_moon_season")?b.getInt("warped_moon_season"):-1;
		wasNight=b.contains("warped_night")?b.getInt("warped_night"):-1;
	}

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
	public static boolean night(){ return turns()%CYCLE>=NIGHTFALL; }
	//the day of the year the run has come to: every seed starts on a day of its own
	private static int date(){ return (int)Math.floorMod(Dungeon.seed,(long)YEAR)+turns()/CYCLE; }
	//the fork's Shadowday, one day a week
	private static boolean shadowday(){ return date()%7==4; }

	//Hero.spendConstant: a hero's time has passed. Night and day fall, and a blood moon may rise with the night
	public static void heroTurn(Hero h){
		if (Dungeon.hero()==null || !ModRules.on(ID)) return;
		int night=night()?1:0;
		if (night==wasNight) return;
		boolean first=wasNight==-1;
		wasNight=night;
		if (first) return;
		GLog.h(Messages.get(Rituals.class,night==1?"nightfall":"daybreak"));
		if (night==0 || date()/SEASON==lastSeason || Char.partyBuff(Moon.class)!=null) return;
		//the day's own dice: the game's are left alone
		if (new java.util.Random(Dungeon.seed ^ (date()*0x2545F4914F6CDD1DL)).nextFloat()>=NIGHTLY_CHANCE) return;
		lastSeason=date()/SEASON;
		Buff.affect(h,Moon.class);
	}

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
			int w=l.width(), c=(left+right)/2+(top+bottom)/2*w;
			//the obelisk stands; everything else lies on the floor and takes what is laid on it
			Painter.set(l,c,k==OBELISK?Terrain.CUSTOM_DECO:Terrain.CUSTOM_DECO_EMPTY);
			RitualTiles.place(l,c,k==BONE?RitualTiles.SKULL_PILE:k==PACT?RitualTiles.PACT_ALTAR:k==PIT?RitualTiles.RITUAL_PIT:RitualTiles.BLOOD_OBELISK,
					k==BONE?"skull_pile":k==PACT?"pact_altar":k==PIT?"ritual_pit":"blood_obelisk",true);
			Blob.seed(c,k,Site.class,l);
			//a candle in every corner
			for (int x : new int[]{left+1,right-1})
				for (int y : new int[]{top+1,bottom-1}){
					Painter.set(l,x+y*w,Terrain.CUSTOM_DECO_EMPTY);
					RitualTiles.place(l,x+y*w,RitualTiles.CANDLE,"ritual_candle",false);
				}
			if (k==BONE){
				for (int at : new int[]{c-2*w,c+2*w}) l.drop(Generator.random(),at).type=Heap.Type.SKELETON;
			} else if (k!=PIT){
				//a chalk sigil on each of the four cells beside the site
				for (int at : new int[]{c-w,c+w,c-1,c+1}){
					Painter.set(l,at,Terrain.CUSTOM_DECO_EMPTY);
					RitualTiles.place(l,at,RitualTiles.SIGIL,"ritual_sigil",false);
				}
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
					RitualTiles.light(Dungeon.level,at);
					Emitter.Factory fx=k==PIT || k==OBELISK?BloodParticle.FACTORY:ShadowParticle.UP;
					if (Dungeon.level.heroFOV[at]) CellEmitter.get(at).burst(fx,14);
					SpatialSound.play(Assets.Sounds.CURSED,at,0.8f,0.7f);
					GLog.h(Messages.get(this,"done_"+k));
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
			if (k==OBELISK) return drink(at);
			Hero h=Party.nearestOrFirst(at);
			if (h==null || !h.isAlive()) return false;
			Heap heap=Dungeon.level.heaps.get(at);
			if (heap==null || heap.type!=Heap.Type.HEAP) return false;
			for (Item item : new ArrayList<>(heap.items)){
				if (k==BONE && (!(item instanceof Ankh) || ((Ankh)item).isBlessed())) continue;
				if (k==PACT && (!(item instanceof Gold) || item.quantity()<price())) continue;
				if (k==PIT && (item.unique || !(item instanceof EquipableItem || item instanceof Wand))) continue;
				if (!night()){
					if (!hinted && Dungeon.level.heroFOV[at]){ hinted=true; GLog.i(Messages.get(this,"not_yet")); }
					return false;
				}
				if (k==PACT){
					if (!shade(at)) return false;
					if (shadowday()) shade(at);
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

		//the obelisk counts what a hero beside it loses at night, and answers when it has had enough
		private boolean drink(int at){
			Hero by=null;
			for (int delta : PathFinder.NEIGHBOURS8){
				Char ch=Actor.findChar(at+delta);
				if (ch instanceof Hero && ch.isAlive()){ by=(Hero)ch; break; }
			}
			if (by==null || !night()){ lastHero=-1; return false; }
			if (lastHero==by.id() && by.HP<last){
				blood+=last-by.HP;
				if (Dungeon.level.heroFOV[at]) CellEmitter.get(at).burst(BloodParticle.FACTORY,4);
			}
			lastHero=by.id();
			last=by.HP;
			if (blood<Math.max(8,by.HT/5)) return false;
			if (Char.partyBuff(Moon.class)==null) Buff.affect(by,Moon.class);
			return true;
		}

		private boolean shade(int at){
			for (int delta : PathFinder.NEIGHBOURS8){
				int cell=at+delta;
				if (!Dungeon.level.passable[cell] || Actor.findChar(cell)!=null) continue;
				Shade ally=new Shade();
				ally.pos=cell;
				GameScene.add(ally);
				if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(ShadowParticle.CURSE,8);
				return true;
			}
			return false;
		}
		@Override public void storeInBundle(Bundle b){ super.storeInBundle(b); b.put("blood",blood); b.put("hinted",hinted); }
		@Override public void restoreFromBundle(Bundle b){ super.restoreFromBundle(b); blood=b.getInt("blood"); hinted=b.getBoolean("hinted"); }
	}

	public static class ShadeSprite extends WraithSprite {
		public ShadeSprite(){ super(); resetColor(); }
		@Override public void resetColor(){ super.resetColor(); hardlight(0.42f,0.28f,0.62f); }
	}

	public static class Shade extends Mob {
		private int threat=Math.max(1,Dungeon.depth);
		{
			spriteClass=ShadeSprite.class;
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
			if (!night()){
				if (Dungeon.level.heroFOV[pos]){
					CellEmitter.get(pos).burst(ShadowParticle.UP,8);
					GLog.w(Messages.get(this,"dawn"));
				}
				die(null);
				return true;
			}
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
		{ type=buffType.POSITIVE; announced=true; }
		@Override public int icon(){ return BuffIndicator.CORRUPT; }
		@Override public void tintIcon(Image icon){ icon.hardlight(0xD82828); }
		@Override public String iconTextDisplay(){ return Integer.toString(kills); }
		@Override public String desc(){ return Messages.get(this,"desc",kills); }
		@Override public void storeInBundle(Bundle b){ super.storeInBundle(b); b.put("kills",kills); }
		@Override public void restoreFromBundle(Bundle b){ super.restoreFromBundle(b); kills=b.getInt("kills"); }
	}

	public static void killed(Mob mob){
		if (Dungeon.hero()==null || !ModRules.on(ID)) return;
		Favour f=Char.partyBuff(Favour.class);
		if (f!=null && mob.EXP>0 && Dungeon.hero().lvl<=mob.maxLvl+2){
			prize(Generator.random(),mob.pos);
			if (--f.kills<=0) f.detach();
		}
		if (mob.buff(Hunter.class)!=null && Char.partyBuff(Moon.class)!=null){
			prize(claimed?Generator.random(Generator.Category.RING):new CrimsonPhase(),mob.pos);
			claimed=true;
			GLog.p(Messages.get(Moon.class,"slain"));
		}
	}
	private static void prize(Item item,int cell){
		Heap heap=Dungeon.level.drop(item,cell);
		if (heap.sprite!=null) heap.sprite.drop();
	}

	public static class Moon extends Buff {
		public static final int DURATION=400, HUNT_DELAY=50;
		private int left=DURATION;
		private boolean sent;
		{ type=buffType.NEUTRAL; }
		@Override public int icon(){ return BuffIndicator.LIGHT; }
		@Override public void tintIcon(Image icon){ icon.hardlight(1f,0.15f,0.15f); }
		@Override public float iconFadePercent(){ return Math.max(0,(DURATION-left)/(float)DURATION); }
		@Override public String iconTextDisplay(){ return Integer.toString(left); }
		@Override public String desc(){ return Messages.get(this,"desc",left); }
		@Override public boolean act(){
			if (left==DURATION) GLog.n(Messages.get(this,"herald"));
			if (--left<=0){ detach(); return true; }
			if (!sent && left<=DURATION-HUNT_DELAY && Dungeon.level instanceof RegularLevel && !Dungeon.bossLevel() && target.buff(LockedFloor.class)==null){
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
			if (Char.partyBuff(Moon.class)==null){
				if (Dungeon.level.heroFOV[target.pos]) GLog.i(Messages.get(this,"fades"));
				detach();
				return true;
			}
			spend(TICK);
			return true;
		}
		@Override public float meleeDamageFactor(){ return 1.33f; }
		@Override public float damageTakenFactor(){ return 0.67f; }
	}

	public static class CrimsonPhase extends Trinket {
		{ image=ArcanaSheet.CRIMSON_PHASE; }
		@Override protected int upgradeEnergyCost(){ return 6+2*level(); }
		@Override public String statsDesc(){ return Messages.get(this,"stats",50+25*buffedLvl()); }
		public static float regen(){
			if (!ModRules.on(ID) || !night()) return 1f;
			int level=trinketLevel(CrimsonPhase.class);
			return level<0?1f:1.5f+.25f*level;
		}
	}
}

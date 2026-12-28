/* Shattered Lab. Adapted from Antiworld Pixel Dungeon by artstrnv-code
 * (GPL-3.0-or-later), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.CrownAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

public abstract class RogueCrown extends CrownAbility {
	protected RogueCrown(int cost,int icon){super(cost,TaintedRogueClass.ICONS+icon,false);}
	private static boolean spectral(Char c){return c!=null&&c.buff(SpectralEnemy.class)!=null;}
	public static boolean blocked(Char a,Char b){
		if (a instanceof Hero && RogueForm.rogue((Hero)a)) return spectral(b);
		return b instanceof Hero && RogueForm.rogue((Hero)b) && spectral(a);
	}
	public static boolean blockedDamage(Char target,Object src){
		if (src instanceof Char) return blocked((Char)src,target);
		return RogueForm.rogue(Dungeon.hero())&&spectral(target)&&(src instanceof Wand||src instanceof ArmorAbility);
	}
	private static boolean enemy(Mob m){return m.isAlive()&&m.alignment==Char.Alignment.ENEMY;}
	private static boolean physicalPossible(Hero h){return !Dungeon.level.pit[h.pos]&&!Dungeon.level.solid[h.pos];}
	private static void physical(Hero h){RogueForm.leave(h);h.HP=Math.max(1,h.HP);}
	private static void fx(int pos,String asset,int frames){
		if (Dungeon.hero().sprite==null || Dungeon.hero().sprite.parent==null) return;
		GameScene.effect(new Image(RogueArt.DIR+asset){
			private float time;
			{point(DungeonTilemap.tileToWorld(pos)); frame(texture.uvRect(0,0,16,16));}
			@Override public void update(){
				super.update();time+=Game.elapsed;
				if(time>=.55f){killAndErase();return;}
				int i=Math.min(frames-1,(int)(time*frames/.55f));
				frame(texture.uvRectBySize(i*16,0,16,16));alpha(1-time/.55f);
			}
		});
	}
	public static final class BloodInVeins extends RogueCrown {
		public BloodInVeins(){super(90,2);}
		@Override protected void activate(ClassArmor armor,Hero h,Integer target){
			if(!physicalPossible(h)){invalid();return;}
			ArrayList<Mob> victims=new ArrayList<>();
			for(Mob m:Dungeon.level.mobs)if(enemy(m)&&visible(h,m.pos)&&m.invisible==0&&!Char.hasProp(m,Char.Property.BOSS)&&!spectral(m))victims.add(m);
			if(victims.isEmpty()){invalid();return;}if(!pay(armor,h))return;
			Buff.detach(h,MeatForm.class);physical(h);
			PoundOfFlesh f=h.belongings.getItem(PoundOfFlesh.class);
			if(f!=null)f.clearMaterialTimer();
			for(Mob m:victims){Buff.affect(m,SpectralEnemy.class);if(m.isTargeting(h))m.clearEnemy();fx(m.pos,"ghost_marker.png",1);}
			Buff.affect(h,Bleeding.class).set(8);fx(h.pos,"bleeding_drop.png",1);finish(h);
		}
	}
	public static final class MeatSleep extends RogueCrown {
		public MeatSleep(){super(14,3);}
		@Override protected void activate(ClassArmor armor,Hero h,Integer target){
			if(!RogueForm.ghost(h)||!physicalPossible(h)){invalid();return;}
			if(!pay(armor,h))return;
			physical(h);Buff.affect(h,MeatForm.class).turns=3;
			h.spendAndNext(Actor.TICK);
		}
	}
	public static final class IcyWind extends RogueCrown {
		public IcyWind(){super(51,4);}
		@Override protected void activate(ClassArmor armor,Hero h,Integer target){
			ArrayList<Mob> victims=new ArrayList<>();
			for(Mob m:Dungeon.level.mobs)if(enemy(m)&&!spectral(m)&&Dungeon.level.distance(h.pos,m.pos)<=3&&visible(h,m.pos))victims.add(m);
			if(victims.isEmpty()){invalid();return;}if(!pay(armor,h))return;
			fx(h.pos,"icy_burst.png",3);
			for(Mob m:victims){fx(m.pos,"icy_burst.png",3);m.damage(12+2*Math.max(1,h.lvl),this);}
			if(h.isAlive())h.spendAndNext(Actor.TICK);
		}
	}
	public static final class SpectralEnemy extends Buff {{revivePersists=true;type=buffType.NEUTRAL;}}
	public static final class MeatForm extends Buff {
		float turns;
		{type=buffType.POSITIVE;}
		@Override public int icon(){return BuffIndicator.TIME;}
		@Override public String desc(){return Messages.get(this,"desc",dispTurns(turns));}
		@Override public String iconTextDisplay(){return Integer.toString(Math.max(0,(int)Math.ceil(turns)));}
		@Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("turns",turns);}
		@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);turns=b.getFloat("turns");}
	}
}

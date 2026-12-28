// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

public class Harikoto extends Tengu {
	private int jumps, dashCooldown=4;
	private int[] dash=new int[0];

	{
		spriteClass = HarikotoSprite.class;
		immunities.add(Burning.class);
		immunities.add(Fire.class);
	}

	@Override protected Item arenaMask() { return new GehennaItems.DemonMask(); }
	@Override protected boolean arenaRewardAllowed() { return Dungeon.branch==0 && Dungeon.level instanceof GehennaBossLevel; }
	@Override protected boolean skipArenaJump() { clearDash(); return ++jumps%2==0; }
	@Override public boolean isAlive() { return Dungeon.level instanceof GehennaBossLevel ? super.isAlive() : HP>0; }
	@Override public void damage(int amount, Object source) {
		if (Dungeon.level instanceof GehennaBossLevel) super.damage(amount,source);
		else damageOutsidePrisonArena(amount,source);
	}

	void clearDash() { dash = new int[0]; }

	@Override protected boolean arenaShocker() {
		Level l=Dungeon.level;
		ArrayList<Integer> cells=new ArrayList<>();
		for(int o:PathFinder.NEIGHBOURS8) {
			int p=Dungeon.hero().pos+o;
			if(l.insideMap(p) && l.map[p]==Terrain.EMPTY && Actor.findChar(p)==null && l.heaps.get(p)==null && l.traps.get(p)==null) cells.add(p);
		}
		Random.shuffle(cells);
		for(int i=0;i<Math.min(3,cells.size());i++) {
			int p=cells.get(i);
			Level.set(p,Terrain.TRAP);
			l.setTrap(new BearTrap().reveal(),p);
			GameScene.updateMap(p);
		}
		return !cells.isEmpty();
	}

	@Override protected boolean act() {
		if (!(Dungeon.level instanceof GehennaBossLevel)) return super.act();
		if (paralysed > 0) {
			for(int p:dash) GameScene.targetedCell(p,2f);
			return super.act();
		}
		if (dash.length > 0) {
			int dest=pos;
			for(int p:dash) {
				if(!Dungeon.level.insideMap(p)||Dungeon.level.solid[p]) break;
				Char who=Actor.findChar(p);
				if(who!=null && who!=this) {
					who.damage(Random.NormalIntRange(9,15),this);
					if(Party.isHero(who)&&!who.isAlive()) Dungeon.fail(this);
				}
				if(Actor.findChar(p)==null && Dungeon.level.passable[p]) dest=p;
			}
			clearDash();
			if(dest!=pos) {
				if(sprite instanceof HarikotoSprite)((HarikotoSprite)sprite).dash(pos,dest);
				else if(sprite!=null)sprite.move(pos,dest);
				move(dest);
			}
			spend(TICK);
			return true;
		}
		if(state==HUNTING && --dashCooldown<=0 && Dungeon.hero().invisible==0) {
			int target=Dungeon.hero().pos;
			Ballistica ray=new Ballistica(pos,target,Ballistica.STOP_SOLID|Ballistica.STOP_TARGET);
			if(ray.dist>=2 && ray.collisionPos==target) {
				List<Integer> cells=ray.subPath(1,Math.min(GehennaBalance.DASH_RANGE,ray.dist));
				dash=cells.stream().mapToInt(i->i).toArray();
				float delay=Math.max(1f,Party.cooldown())+.01f;
				for(int p:dash) GameScene.targetedCell(p,delay);
				Party.interruptAll();
				if(sprite instanceof HarikotoSprite)((HarikotoSprite)sprite).prepare();
				dashCooldown=GehennaBalance.DASH_INTERVAL;
				spendConstant(delay);
				return true;
			}
		}
		return super.act();
	}

	@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("jumps",jumps); b.put("dash_cd",dashCooldown); b.put("dash",dash); }
	@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); jumps=b.getInt("jumps"); dashCooldown=b.getInt("dash_cd"); dash=b.contains("dash") ? b.getIntArray("dash") : new int[0]; }
}

// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WandmakerSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

public final class GehennaQuest {
	private GehennaQuest() {}

	public abstract static class RoomVariant extends SpecialRoom {
		int paintLocked(Level l, int fill) {
			Painter.fill(l,this,Terrain.WALL);
			Painter.fill(l,this,1,fill);
			entrance().set(Door.Type.LOCKED);
			l.addItemToSpawn(new IronKey(Dungeon.depth));
			return l.pointToCell(center());
		}
	}

	public static class DevilGarden extends RoomVariant {
		@Override public int minWidth(){return 9;}
		@Override public int minHeight(){return 9;}
		@Override public void paint(Level l) {
			int p=paintLocked(l,Terrain.HIGH_GRASS);
			l.map[p]=Terrain.GRASS;
			DevilberryMob devil=new DevilberryMob();
			devil.pos=p;
			l.mobs.add(devil);
		}
	}
	public static class PutridCrypt extends RoomVariant {
		@Override public int minWidth(){return 7;}
		@Override public int minHeight(){return 7;}
		@Override public void paint(Level l) {
			int p=paintLocked(l,Terrain.EMPTY);
			l.drop(new GehennaItems.PutridChunk(),p).type=Heap.Type.SKELETON;
			for(int i=0;i<3;i++)for(int n=0;n<40;n++) {
				int cell=l.pointToCell(random(1));
				if(cell!=p && l.findMob(cell)==null) {
					Skeleton guard=new Skeleton();
					guard.pos=cell;
					l.mobs.add(guard);
					break;
				}
			}
		}
	}

	public static class Wandmaker extends NPC {
		boolean garden;
		private Item first, second;
		{ spriteClass=WandmakerSprite.class; properties.add(Property.IMMOVABLE); }
		@Override public boolean isInvulnerable(Class effect) { return true; }
		@Override public boolean interact(Char ch) {
			if(!Party.isHero(ch))return false;
			Item token=garden ? Dungeon.hero().belongings.getItem(DevilberryPlant.Seed.class)
					: Dungeon.hero().belongings.getItem(GehennaItems.PutridChunk.class);
			if(token==null) {
				Game.runOnRenderThread(() -> GameScene.show(new WndMessage(Messages.get(this,garden?"garden":"crypt"))));
				return true;
			}
			if(first==null) {
				first=Generator.random(Generator.Category.WAND).level(1);
				do { second=Generator.random(Generator.Category.WAND).level(1); } while(second.getClass()==first.getClass());
			}
			Game.runOnRenderThread(() -> GameScene.show(new WndOptions(name(),Messages.get(this,"reward"),
					first.name(),second.name(),Messages.get(this,"later")) {
				@Override protected void onSelect(int n) {
					if(n>1 || !Wandmaker.this.isAlive())return;
					token.detach(Dungeon.hero().belongings.backpack);
					Item reward=(n==0?first:second).identify();
					if(!reward.doPickUp(Dungeon.hero()))Dungeon.level.drop(reward,Dungeon.hero().pos).sprite.drop();
					if(!garden)Statistics.questScores[1]+=2000;
					Wandmaker.this.die(Wandmaker.this);
				}
			}));
			return true;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("garden",garden); if(first!=null){b.put("wand1",first);b.put("wand2",second);} }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); garden=b.getBoolean("garden");first=(Item)b.get("wand1");second=(Item)b.get("wand2"); }
	}
}

// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.IceShards;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import java.util.ArrayList;

public final class GehennaItems {
	private GehennaItems() {}
	static int cell(int n) { int i=IceShards.SHEET.base+n; IceShards.SHEET.size(i,16,16); return i; }

	public static final class DemonMask extends TengusMask {
		{ image = cell(3); }
		@Override public void choose(HeroSubClass way) {
			if (curUser.subClass == HeroSubClass.NONE) {
				super.choose(way);
				curUser.HP = curUser.HT;
			}
		}
	}

	public static final class PutridChunk extends Item {
		{ image = cell(4); unique=true; cursed=true; cursedKnown=true; }
		@Override public ArrayList<String> actions(Hero hero) { return new ArrayList<>(); }
		@Override public boolean doPickUp(Hero h,int p) { if(!super.doPickUp(h,p))return false; Buff.affect(h,Stench.class); return true; }
		@Override protected void onDetach() { Buff.detach(Dungeon.hero(),Stench.class); }
		@Override public boolean isIdentified() { return true; }
		@Override public boolean isUpgradable() { return false; }
	}

	public static final class Stench extends Buff {
		{ revivePersists=true; }
		@Override public boolean act() {
			if(Party.of(this).belongings.getItem(PutridChunk.class)==null) { detach(); return true; }
			GameScene.add(Blob.seed(target.pos,12,ToxicGas.class));
			spend(8*TICK);
			return true;
		}
	}

	public static int maidenImage() { return cell(6); }
	public static int impossibleImage() { return cell(8); }
}

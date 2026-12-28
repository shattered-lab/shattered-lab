/*
 * Shattered Lab, content pack "Antiworld: heretic".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The cross (one of the fork's unlock items, here a library item): a tier 4 thrown weapon. In the hands of a
 * normal hero each hit heals him 2 and blesses him for 5 turns; a tainted hero holds it upside down, and where
 * it lands fire starts in a radius of 1 and everyone there takes 4 + depth/2 damage.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

import java.util.ArrayList;

public class HereticCross extends MissileWeapon {

	{
		image = HereticSheet.CROSS;
		tier = 4;
	}

	public static boolean tainted(){
		return Dungeon.hero() != null && Dungeon.hero().heroClass.name().startsWith("TAINTED_");
	}

	@Override
	public int image(){
		return tainted() ? HereticSheet.INVERTED_CROSS : HereticSheet.CROSS;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage){
		if (attacker instanceof Hero && !tainted()){
			attacker.HP = Math.min(attacker.HT, attacker.HP + 2);
			Buff.prolong(attacker, Bless.class, 5);
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected void onThrow(int cell){
		super.onThrow(cell);
		if (!tainted()) return;
		for (int p = 0; p < Dungeon.level.length(); p++){
			if (!Dungeon.level.solid[p] && Dungeon.level.distance(cell, p) <= 1) GameScene.add(Blob.seed(p, 3, Fire.class));
		}
		for (Char c : new ArrayList<>(Actor.chars())){
			if (c.isAlive() && Dungeon.level.distance(cell, c.pos) <= 1 && !Dungeon.level.solid[c.pos]) c.damage(4 + Dungeon.scalingDepth() / 2, this);
		}
	}
}

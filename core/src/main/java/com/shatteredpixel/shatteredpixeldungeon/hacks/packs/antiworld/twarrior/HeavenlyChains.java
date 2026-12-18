/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * Crown ability: the warrior pulls himself to a chosen visible wall (not a door), along a straight path
 * that walls, chasms and creatures stop. Anchored there for 20 turns, he can't walk and his attacks deal
 * double damage (ChainAnchor; the damage through CrownAbility.attackFactor).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.CrownAbility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.CrownVisual;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class HeavenlyChains extends CrownAbility {

	public static final int COST = 49;
	public static final float TURNS = 20;

	public HeavenlyChains(){
		super(COST, TaintedWarriorClass.ICONS + TWSheet.ICON_CHAINS, true);
	}

	@Override
	protected void activate(ClassArmor armor, Hero h, Integer target){
		Level l = Dungeon.level;
		if (target == null) return;
		if (!visible(h, target) || !l.solid[target] || l.map[target] == Terrain.DOOR || l.map[target] == Terrain.LOCKED_DOOR
				|| h.rooted || h.buff(ChainAnchor.class) != null){
			invalid();
			return;
		}
		//every cell up to the chosen wall: no pull through a wall or a creature
		Ballistica line = new Ballistica(h.pos, target, Ballistica.WONT_STOP);
		int dest = h.pos;
		boolean reached = false;
		for (int i = 1; i < line.path.size(); i++){
			int p = line.path.get(i);
			if (p == target){
				reached = true;
				break;
			}
			if (l.solid[p] || !l.passable[p] || l.pit[p] || Actor.findChar(p) != null) break;
			dest = p;
		}
		//the path stops before the walls at the map's edge: the wall next to the last cell counts
		if (!reached && l.adjacent(dest, target) && l.solid[target]) reached = true;
		if (!reached || !l.adjacent(dest, target)){
			invalid();
			return;
		}
		if (!pay(armor, h)) return;
		if (h.sprite != null && h.sprite.parent != null){
			GameScene.effect(new CrownVisual(h.pos, target, TWSheet.FX_CHAIN, false));
		}
		final int end = dest;
		if (end == h.pos || h.sprite == null){
			if (end != h.pos) land(h, end);
			anchor(h);
			return;
		}
		h.busy();
		h.sprite.jump(h.pos, end, () -> {
			land(h, end);
			if (h.isAlive()) anchor(h);
		});
	}

	private static void land(Hero h, int end){
		h.move(end);
		Dungeon.level.occupyCell(h);
		Dungeon.observe();
		GameScene.updateFog();
	}

	private static void anchor(Hero h){
		Buff.prolong(h, ChainAnchor.class, TURNS);
		finish(h);
	}

	//chained to the wall: can't walk (rooted, kept each turn by TaintedWarriorClass.act), attacks deal
	//double damage
	public static class ChainAnchor extends FlavourBuff implements CrownAbility.AttackBoost {

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public boolean attachTo(Char target){
			if (super.attachTo(target)){
				target.rooted = true;
				return true;
			}
			return false;
		}

		@Override
		public void detach(){
			super.detach();
			if (target.buff(Roots.class) == null) target.rooted = false;
		}

		@Override
		public float attackFactor(){
			return 2f;
		}

		@Override
		public int icon(){
			return BuffIndicator.ROOTS;
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", dispTurns());
		}
	}
}

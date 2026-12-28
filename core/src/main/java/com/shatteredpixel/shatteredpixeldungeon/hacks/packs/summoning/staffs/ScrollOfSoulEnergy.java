/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/scrolls/exotic/ScrollOfSoulEnergy.java). A stand-alone scroll here (the fork's was an exotic
 * scroll): always known, fixed look, in no identification list.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Minion;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.SoulFlame;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.Summon;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//every summon on the floor dies, and a soul flame that takes all the hero's attunement appears next to the hero
public class ScrollOfSoulEnergy extends Scroll {

	{
		image = StaffSheet.SCROLL_SOUL_ENERGY;
	}

	@Override
	public void reset(){
		super.reset();
		image = StaffSheet.SCROLL_SOUL_ENERGY;
	}

	@Override
	public boolean isKnown(){
		return true;
	}

	@Override
	public void doRead(){
		detach(curUser.belongings.backpack);
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof Summon && m.isAlive()){
				if (m.sprite != null){
					m.sprite.emitter().burst(Speck.factory(Speck.STEAM), Math.max(1, Math.round(((Summon) m).stats().attunement * 5)));
				}
				m.die(null);
			}
		}
		summonFlame(curUser);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		Invisibility.dispel();
		identify();
		readAnimation();
	}

	//the soul flame next to the hero, or null when there is no room
	public static SoulFlame summonFlame(Hero hero){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8){
			int c = hero.pos + n;
			if (Actor.findChar(c) == null && Dungeon.level.passable[c]) cells.add(c);
		}
		if (cells.isEmpty()) return null;

		SoulFlame flame = new SoulFlame();
		float att = Attunement.max(hero);
		flame.stats.attunement = att;
		flame.stats.minDamage = SoulFlame.minDamage(hero.lvl);
		flame.stats.maxDamage = SoulFlame.maxDamage(hero.lvl);
		flame.stats.strength = hero.STR();
		flame.stats.minionClass = Minion.MinionClass.MAGIC;
		flame.setMaxHP(SoulFlame.hp(att));
		int cell = Random.element(cells);
		flame.pos = cell;
		GameScene.add(flame);
		ScrollOfTeleportation.appear(flame, cell);
		Attunement.affect(hero).refresh();
		return flame;
	}

	@Override
	public String desc(){
		Hero hero = Dungeon.hero();
		int lvl = hero != null ? hero.lvl : 1;
		float att = hero != null ? Attunement.max(hero) : 1f;
		return Messages.get(this, "desc", SoulFlame.minDamage(lvl), SoulFlame.maxDamage(lvl), SoulFlame.hp(att));
	}

	@Override
	public int value(){
		return 70 * quantity;
	}
}

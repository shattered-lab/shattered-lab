/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * Crown ability: the wielded kettlebell flies at every visible enemy, each getting a normal attack.
 * No charge is spent without a visible enemy.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.CrownAbility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.CrownVisual;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class KettlebellThrow extends CrownAbility {

	public static final int COST = 75;

	public KettlebellThrow(){
		super(COST, TaintedWarriorClass.ICONS + TWSheet.ICON_THROW, false);
	}

	@Override
	protected void activate(ClassArmor armor, Hero h, Integer target){
		if (!(h.belongings.attackingWeapon() instanceof Kettlebell)){
			GLog.w(Messages.get(this, "need_kettlebell"));
			return;
		}
		ArrayList<Mob> enemies = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs){
			if (m.isAlive() && m.alignment == Char.Alignment.ENEMY && m.invisible == 0 && visible(h, m.pos)) enemies.add(m);
		}
		if (enemies.isEmpty()){
			invalid();
			return;
		}
		if (!pay(armor, h)) return;
		for (Mob m : enemies){
			if (m.isAlive() && h.isAlive()){
				if (h.sprite != null && h.sprite.parent != null){
					GameScene.effect(new CrownVisual(h.pos, m.pos, TWSheet.FX_KETTLEBELL, true));
				}
				h.attack(m);
			}
		}
		if (h.isAlive()) finish(h);
	}
}

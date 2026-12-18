/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/FrostElemental.java). It looks like the game's own frost elemental.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ElementalSprite;
import com.watabou.utils.Random;

//tier 4 melee minion: half its hits set enemies on cold fire; real fire hurts it badly
public class FrostElemental extends Minion {

	{
		spriteClass = ElementalSprite.Frost.class;
		stats.baseDefense = 10;
		flying = true;

		properties.add(Property.ICY);
		properties.add(Property.INORGANIC);
	}

	@Override
	public int attackProc(Char enemy, int damage){
		damage = super.attackProc(enemy, damage);
		if (enemy.isAlive() && Random.Int(2) == 0){
			Buff.affect(enemy, FrostBurn.class).reignite();
		}
		return damage;
	}

	@Override
	public boolean add(Buff buff){
		if (buff instanceof Burning){
			damage(Random.NormalIntRange(1, HT * 2 / 3), buff);
			return false;
		}
		return super.add(buff);
	}
}

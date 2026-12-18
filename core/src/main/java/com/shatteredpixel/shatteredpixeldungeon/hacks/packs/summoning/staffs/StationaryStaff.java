/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/StationaryStaff.java).
 *
 * A staff of a sentry (StationaryMinion): SUMMON asks for a cell in sight and places the sentry there.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public abstract class StationaryStaff extends Staff {

	{
		chargeTurns = 550;
	}

	@Override
	protected void summonNear(Hero hero){
		GameScene.selectCell(new CellSelector.Listener(){
			@Override
			public void onSelect(Integer cell){
				if (cell != null) summonAt(hero, cell);
			}

			@Override
			public String prompt(){
				return Messages.get(StationaryStaff.class, "prompt");
			}
		});
	}

	//places the sentry on a cell the hero sees; returns whether a charge was spent
	public boolean summonAt(Hero hero, int cell){
		if (cell == hero.pos){
			GLog.i(Messages.get(Wand.class, "self_target"));
			return false;
		}
		if (cell < 0 || cell >= Dungeon.level.length() || Actor.findChar(cell) != null
				|| !Dungeon.level.passable[cell] || !Dungeon.level.heroFOV[cell]){
			GLog.i(Messages.get(StationaryStaff.class, "no_space"));
			return false;
		}
		if (curCharges <= 0) return false;
		if (trySummon(hero, cell)){
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
			used(hero);
			return true;
		}
		return false;
	}
}

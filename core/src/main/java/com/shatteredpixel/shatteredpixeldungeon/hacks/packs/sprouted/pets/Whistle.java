/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * items/Whistle.java, and the pet tab of the fork's hero window (windows/WndHero.java, PetTab).
 *
 * BLOW WHISTLE brings the pet to the hero's side; a pet that was lost (it is in the hero's state but on no
 * floor) is rebuilt from the numbers it left there. It takes a turn. PET opens the pet window: level,
 * health, kills, experience and the special's cooldown, and the Feed, Call and Stay buttons.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class Whistle extends Item {

	public static final String AC_CALL = "CALL";
	public static final String AC_PET = "PET";

	public static final float TIME_TO_USE = 1;

	{
		image = PetSheet.WHISTLE;
		unique = true;
		defaultAction = AC_PET;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_CALL);
		actions.add(AC_PET);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_CALL)){
			GLog.w(Messages.get(this, "tweet"));
			Sample.INSTANCE.play(Assets.Sounds.ALERT, 0.6f, 1.5f);
			if (call(hero)) GLog.w(Messages.get(this, "arrive"));
			hero.spendAndNext(TIME_TO_USE);

		} else if (action.equals(AC_PET)){
			GameScene.show(new WndPet());
		}
	}

	//the pet to a free cell next to the hero, rebuilt if it was lost; false if there is no pet or no room
	public static boolean call(Hero hero){
		PET pet = PET.current();
		if (pet == null){
			pet = PET.rebuild();
			if (pet == null) return false;
			int cell = Egg.spawnCell(hero.pos);
			if (cell == -1) return false;
			pet.pos = cell;
			pet.state = pet.WANDERING;
			GameScene.add(pet);
			ScrollOfTeleportation.appearVFX(pet);
			pet.followHero();
			return true;
		}
		if (!Dungeon.level.adjacent(pet.pos, hero.pos)){
			int cell = Egg.spawnCell(hero.pos);
			if (cell == -1) return false;
			ScrollOfTeleportation.appear(pet, cell);
		}
		pet.followHero();
		pet.callback = false;
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 500 * quantity;
	}
}

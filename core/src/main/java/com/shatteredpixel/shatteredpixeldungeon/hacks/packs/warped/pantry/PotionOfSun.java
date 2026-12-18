/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfSun: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: destroys every undead creature on the level in a blinding flash. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfSun extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_SUN;
	}

	@Override
	public void apply(Hero hero) {
		new Flare(6, 24).color(0xFFEE88, true).show(hero.sprite, 1.5f);
		GameScene.flash(0x80FFFFFF);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		int count = 0;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.properties().contains(com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.UNDEAD)
					&& mob.alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY
					&& !Pantry.boss(mob)) {
				mob.die(hero);
				count++;
			}
		}
		GLog.i(Messages.get(this, count > 0 ? "burned" : "none", count));
	}

	@Override
	public int value() {
		return 50 * quantity;
	}

	@Override
	public int energyVal() {
		return 10 * quantity;
	}
}

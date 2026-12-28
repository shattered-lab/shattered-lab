/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfLove: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: charms every enemy in sight for a while, and charms the creatures it splashes on when thrown. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfLove extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_LOVE;
	}

	@Override
	public void apply(Hero hero) {
		for (Mob mob : Pantry.visibleHostiles()) {
			charm(mob, hero);
		}
		GLog.p(Messages.get(this, "msg"));
	}

	@Override
	public void shatter(int cell) {
		splash(cell);
		if (Dungeon.level.heroFOV[cell]) {
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		}
		for (Mob mob : Pantry.visibleHostiles()) {
			if (mob.fieldOfView != null && mob.fieldOfView[cell]) {
				charm(mob, Dungeon.hero());
			}
		}
	}

	private void charm(Mob mob, Hero hero) {
		Buff.affect(mob, Charm.class, Charm.DURATION).object = hero.id();
		mob.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.2f, 5);
	}

	@Override
	public int value() {
		return 40 * quantity;
	}

	@Override
	public int energyVal() {
		return 8 * quantity;
	}
}

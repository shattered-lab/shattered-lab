/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * CrimsonEpithet: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: teleports you to a target place, or swaps you with the creature there.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class CrimsonEpithet extends TargetedSpell {

	{
		image = PantrySheet.CRIMSON_EPITHET;
	}

	@Override
	protected void affectTarget(Ballistica bolt, Hero hero) {
		Char ch = Actor.findChar(bolt.collisionPos);
		if (ch != null) {
			if (ch != hero && !ch.properties().contains(Char.Property.IMMOVABLE)) {
				int chPos = ch.pos;
				int heroPos = hero.pos;
				ScrollOfTeleportation.appear(ch, heroPos);
				ScrollOfTeleportation.appear(hero, chPos);
			} else {
				GLog.w(Messages.get(this, "tele_fail"));
			}
		} else if (Dungeon.level.passable[bolt.collisionPos]) {
			ScrollOfTeleportation.appear(hero, bolt.collisionPos);
		} else {
			GLog.w(Messages.get(this, "tele_fail"));
		}
		onSpellused();
	}

	@Override
	public int value() {
		return 10 * quantity;
	}

	@Override
	public int energyVal() {
		return 4 * quantity;
	}
}

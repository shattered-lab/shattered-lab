/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * IdentificationBomb: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: blows up every unidentified wand and equipment in the backpack, and hurts the caster, less the more it destroyed.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class IdentificationBomb extends Spell {

	{
		image = LootSheet.IDENTIFY_BOMB;
	}

	@Override
	protected void onCast(Hero hero) {
		Sample.INSTANCE.play(Assets.Sounds.BLAST, 2f);
		detach(hero.belongings.backpack);
		GameScene.flash(0x8000A0FF);
		GLog.i(Messages.get(this, "blast"));
		CellEmitter.center(hero.pos).burst(BlastParticle.FACTORY, 100);
		Catalog.countUse(getClass());

		ArrayList<Item> toDestroy = new ArrayList<>();
		for (Item item : hero.belongings) {
			if (!item.isIdentified() && (item instanceof EquipableItem || item instanceof Wand)) {
				toDestroy.add(item);
			}
		}
		for (Item item : toDestroy) {
			item.detachAll(hero.belongings.backpack);
		}

		hero.damage(Math.max(0, Math.round(hero.HT * (0.66f * (float) Math.pow(0.9, toDestroy.size())))), new Bomb.ConjuredBomb());
		if (hero.isAlive()) {
			Buff.prolong(hero, Blindness.class, Blindness.DURATION);
			Dungeon.observe();
		} else {
			Badges.validateDeathFromFriendlyMagic();
			Dungeon.fail(Bomb.class);
			GLog.n(Messages.get(Bomb.class, "ondeath"));
		}
	}

	@Override
	public int value() {
		return 20 + 50;
	}
}

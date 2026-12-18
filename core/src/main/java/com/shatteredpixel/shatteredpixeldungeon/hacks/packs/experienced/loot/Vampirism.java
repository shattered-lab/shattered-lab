/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * Vampirism: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: steals a third to two thirds of a living target's max health as a healing for the caster.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class Vampirism extends TargetedSpell {

	{
		image = LootSheet.VAMPIRISM;
	}

	@Override
	protected void affectTarget(Ballistica bolt, Hero hero) {
		int cell = bolt.collisionPos;
		Splash.at(cell, 0xCC0022, 15);
		Char target = Actor.findChar(cell);
		if (target != null && target != hero && !target.properties().contains(Char.Property.INORGANIC)) {
			int heal = Random.IntRange(target.HT / 3, target.HT * 2 / 3);
			target.damage(heal, this);
			if (target.isAlive()) {
				target.sprite.emitter().burst(ShadowParticle.CURSE, 10);
			}
			Buff.affect(hero, Healing.class).setHeal(heal, 0, Math.max(1, heal / 10));
			hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 6);
			Sample.INSTANCE.play(Assets.Sounds.CURSED);
		}
		onSpellused();
	}

	@Override
	public int value() {
		return 20 * quantity;
	}

	@Override
	public int energyVal() {
		return 4 * quantity;
	}
}

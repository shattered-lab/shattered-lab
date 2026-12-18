/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * RapidGrowth: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Spell: makes plants burst from the targeted tile. The fork brewed it from a potion of healing; here it only drops.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Regrowth;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class RapidGrowth extends TargetedSpell {

	{
		image = ExtrasSheet.RAPID_GROWTH;
		usesTargeting = true;
		talentChance = 1/8f;
	}

	@Override
	protected void affectTarget(Ballistica bolt, Hero hero) {
		GameScene.add( Blob.seed(bolt.collisionPos, 40, Regrowth.class));
		onSpellused();
	}

	@Override
	public int value() {
		return Math.round(9 * quantity);
	}

	@Override
	public int energyVal() {
		return 2 * quantity;
	}
}

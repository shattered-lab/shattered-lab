/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * FireMaker: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Spell: sets the targeted tile on fire. The fork brewed it from a potion of dragon breath; here it only drops.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class FireMaker extends TargetedSpell {

	{
		image = ExtrasSheet.FIREMAKER;
		usesTargeting = true;
		talentChance = 1/3f;
	}

	@Override
	protected void affectTarget(Ballistica bolt, Hero hero) {
		GameScene.add( Blob.seed(bolt.collisionPos, 3, Fire.class));
		onSpellused();
	}

	@Override
	public int value() {
		return Math.round(30 * quantity);
	}

	@Override
	public int energyVal() {
		return 5 * quantity;
	}
}

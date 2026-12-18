/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * What remains of a fallen Medic in a later run: breaking it gives three helpful pills (the fork's
 * POSITIVE_PILL generator category and its weights). The pills come from the pack rearranged_books.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfAcceleration;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfAntibiotics;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfMindFocus;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfVitamin;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class ShatteredPillbox extends RemainsItem {

	private static final Class<?>[] PILLS = {
			PillOfHealing.class, PillOfMindFocus.class, PillOfAcceleration.class, PillOfInvisibility.class,
			PillOfLevitation.class, PillOfAntibiotics.class, PillOfVitamin.class };
	private static final float[] WEIGHTS = { 2, 2, 2, 2, 2, 2, 1 };

	{
		image = MedicSheet.BROKEN_PILLBOX;
	}

	@Override
	protected void doEffect( Hero hero ) {
		for (int i = 0; i < 3; i++) {
			Item result = (Item) Reflection.newInstance(PILLS[Random.chances(WEIGHTS)]);
			if (!result.collect()) {
				Dungeon.level.drop(result, hero.pos);
			}
		}
	}
}

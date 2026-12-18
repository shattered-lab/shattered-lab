/* Re-ARranged Pixel Dungeon by Hoto-Mocha, based on ARranged PD (GPLv3). */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;

public class LabsStory {
	public static boolean hidden(Document doc){
		return doc == Document.LABS_MEDIC && !Packs.enabled(Packs.byId("rearranged_labs"));
	}
}

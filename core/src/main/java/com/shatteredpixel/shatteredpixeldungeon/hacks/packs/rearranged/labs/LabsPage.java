/* Re-ARranged Pixel Dungeon by Hoto-Mocha, based on ARranged PD (GPLv3). */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.items.journal.DocumentPage;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;

public class LabsPage extends DocumentPage {
	{
		image = RearrangedLabs.PAGE;
	}

	@Override
	public Document document(){
		return Document.LABS_MEDIC;
	}
}

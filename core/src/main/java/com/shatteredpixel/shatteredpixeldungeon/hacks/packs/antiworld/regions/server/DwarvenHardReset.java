// SPDX-License-Identifier: GPL-3.0-or-later
// Equipment progression reward from Antiworld Pixel Dungeon. Keeps the vanilla crown behavior.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.IceShards;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;

public class DwarvenHardReset extends KingsCrown {
	{ image = IceShards.SHEET.base + 12; IceShards.SHEET.size(image, 16, 16); }
}

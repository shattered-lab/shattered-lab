/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/GrayRat.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;

//tier 2 melee minion: its tough fur shrugs off fire, frost and gases
public class GrayRat extends Minion {

	{
		spriteClass = MinionSprites.GrayRatSprite.class;

		immunities.add(Burning.class);
		immunities.add(Blizzard.class);
		immunities.add(CorrosiveGas.class);
		immunities.add(Fire.class);
		immunities.add(Freezing.class);
		immunities.add(Inferno.class);
		immunities.add(StenchGas.class);
		immunities.add(ToxicGas.class);
	}
}

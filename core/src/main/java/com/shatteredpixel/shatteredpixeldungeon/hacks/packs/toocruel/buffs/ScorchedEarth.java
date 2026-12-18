// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's ScorchedEarth (tcpd/actors/buffs/ScorchedEarth.kt), for Domain of Hell: a bomb goes off on the char, a
// random cursed wand effect hits it, and its armor is cursed.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcItems;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

public final class ScorchedEarth {

	private ScorchedEarth(){}

	public static void explode(Char target, Item toCurse){
		new Bomb().explode(target.pos);
		Ballistica bal = new Ballistica(target.pos, target.pos, Ballistica.PROJECTILE);
		CursedWand.CursedEffect effect = CursedWand.randomValidEffect(null, target, bal, false);
		if (effect != null) effect.effect(null, target, bal, false);
		if (toCurse != null) TcItems.curseIfAllowed(toCurse, true);
	}
}

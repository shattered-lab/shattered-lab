// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's BrimstoneNeutralizer (tcpd/actors/buffs/BrimstoneNeutralizer.kt), for Domain of Hell: a hero who stands
// in fire with the Brimstone glyph explodes (ScorchedEarth), his armor is cursed and the fire around him goes out.
// The fork's buff acted once and then never again (it ended its turn as a plain buff does), so the glyph was safe
// after the first turn: here it looks every turn. The Library is left alone.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.watabou.utils.PathFinder;

public class BrimstoneNeutralizer extends Buff {

	{
		revivePersists = true;
	}

	@Override
	public boolean act(){
		if (Dungeon.level != null && !TooCruel.paused()) check(target);
		spend(TICK);
		return true;
	}

	public static void check(Char t){
		Fire fire = (Fire) Dungeon.level.blobs.get(Fire.class);
		if (fire != null && fire.cur != null && fire.cur[t.pos] > 0 && t.glyphLevel(Brimstone.class) >= 0){
			if (t instanceof Hero){
				ScorchedEarth.explode(t, ((Hero) t).belongings.armor());
			} else if (t instanceof ArmoredStatue){
				ScorchedEarth.explode(t, ((ArmoredStatue) t).armor());
			} else {
				ScorchedEarth.explode(t, null);
			}
			for (int o : PathFinder.NEIGHBOURS9){
				int c = t.pos + o;
				if (c >= 0 && c < fire.cur.length) fire.clear(c);
			}
		}
	}
}

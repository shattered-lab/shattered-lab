/*
 * Shattered Lab. Magic Ling Pixel Dungeon by LingASDJ (GPLv3) gives every damage a type; this game has none.
 * Hits: what stands for the two types its newer monsters and the spell swordsman need. Magic is weakened by
 * anti-magic, arcane armor and the ring of elements; true damage passes armor and shields, nothing weakens it.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public abstract class Hits implements Hero.Doom {

	public final Char by;

	protected Hits( Char by ){
		this.by = by;
	}

	@Override
	public void onDeath(){
		Dungeon.fail( by == null ? this : by );
		if (by != null) GLog.n( Messages.capitalize( Messages.get( Char.class, "kill", by.name() ) ) );
	}

	public static class Magic extends Hits {
		public Magic( Char by ){ super( by ); }
		static { AntiMagic.RESISTS.add( Magic.class ); }
	}

	/** A creature whose present blow is true damage. */
	public interface Piercing {
		boolean piercing();
	}

	/** ShieldBuff.processDamage: shields don't stop it. */
	public static boolean passesShields( Object src ){
		return src instanceof True || com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword.SwordMoves.trueBlow( src ) || src instanceof Piercing && ((Piercing) src).piercing();
	}

	/** Magic that no resistance weakens. */
	public static class Unresisted extends Hits {
		public Unresisted( Char by ){ super( by ); }
	}

	public static class True extends Hits {
		public True( Char by ){ super( by ); }
	}
}

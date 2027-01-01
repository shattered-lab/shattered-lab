/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * SpellScript: the small programs that draw her effects (assets/shaders/spellsword), one for each, made when first needed. If a phone refuses one, SpellFx shows plain particles.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.FxScript;

abstract class SpellScript extends FxScript {

	@Override
	protected String dir(){ return "shaders/spellsword/"; }

	public static class Moon extends SpellScript { protected String file(){ return "moon"; } }
	public static class Slash extends SpellScript { protected String file(){ return "slash"; } }
	public static class Blood extends SpellScript { protected String file(){ return "blood"; } }
	public static class Chill extends SpellScript { protected String file(){ return "chill"; } }
	public static class Tear extends SpellScript { protected String file(){ return "tear"; } }
	public static class Ring extends SpellScript { protected String file(){ return "ring"; } }
	public static class Flash extends SpellScript { protected String file(){ return "flash"; } }
	public static class Outline extends SpellScript { protected String file(){ return "outline"; } }
	public static class Sigil extends SpellScript { protected String file(){ return "sigil"; } }
	public static class Shell extends SpellScript { protected String file(){ return "shell"; } }
}

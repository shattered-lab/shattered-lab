// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Thoughtless confirm window (tcpd/modifier/Thoughtless.kt): asked before the hero takes the stairs with
// items that will be destroyed. It ignores taps in its first 0.2 seconds, so a held stairs tap can't answer it.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.thoughtless;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;

public class WndThoughtless extends WndOptions {

	public static final float GUARD = 0.2f;

	private final Hero hero;
	private final int heroPos;
	public final String text;
	public float elapsed = 0f;

	public WndThoughtless(Hero hero, int heroPos, String text){
		super(Messages.get(Tc.class, "thoughtless.ask_title"), text,
				Messages.get(Tc.class, "thoughtless.yes"), Messages.get(Tc.class, "thoughtless.no"));
		this.hero = hero;
		this.heroPos = heroPos;
		this.text = text;
	}

	@Override
	public synchronized void update(){
		super.update();
		elapsed += Game.elapsed;
	}

	@Override
	public void hide(){
		if (elapsed > GUARD){
			super.hide();
		}
	}

	@Override
	protected void onSelect(int index){
		if (index == 0 && elapsed > GUARD){
			if (Party.isHero(hero) && hero.pos == heroPos){
				Thoughtless.confirmed();
				hero.lastAction = new HeroAction.LvlTransition(heroPos);
				hero.resume();
			}
		}
	}
}

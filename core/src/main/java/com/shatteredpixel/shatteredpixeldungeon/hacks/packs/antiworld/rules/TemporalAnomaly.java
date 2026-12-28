/* Adapted from Antiworld Pixel Dungeon by artstrnv-code (GPL-3.0-or-later). */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Camera;
import com.watabou.utils.Bundle;

public class TemporalAnomaly extends ModRule {

	public static final String ID = "antiworld_temporal";
	public static final float INTERVAL = 7f;
	private static volatile float remaining = INTERVAL;

	@Override public String id(){ return ID; }
	public static float remaining(){ return remaining; }

	public static void resetForAction(Hero hero, float time){
		if (time > 0 && Party.isHero(hero) && ModRules.on(ID)) remaining = INTERVAL;
	}

	public static boolean tick(float dt, boolean paused){
		if (!ModRules.on(ID) || paused) return false;
		remaining -= Math.max(0, dt);
		if (remaining > .0001f) return false;
		remaining = INTERVAL;
		return true;
	}

	public static void attach(GameScene scene, Camera camera, float x, float y){
		if (!ModRules.on(ID) || Dungeon.level instanceof LibraryLevel || Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor.ReactorLevel) return;
		com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock clock = PixelScene.renderTextBlock("", 6);
		clock.camera = camera;
		clock.setPos(x, y);
		scene.add(clock);
		scene.add(new com.watabou.noosa.Gizmo(){
			private int previous = -1;
			@Override public void update(){
				Hero hero = Party.isCoop() ? Party.waiting() : Party.first();
				if (Party.first() == null || !Party.anyHero(h -> h.isAlive())) return;
				boolean paused = hero == null || GameScene.showingWindow() || !hero.ready || hero.curAction != null;
				if (tick(Gdx.graphics.getDeltaTime(), paused) && !Net.isClient()) Party.about(hero, () -> hero.rest(false));
				int seconds = (int) Math.ceil(remaining());
				if (seconds != previous) {
					previous = seconds;
					clock.text(Integer.toString(seconds));
				}
			}
		});
	}

	@Override public void store(Bundle bundle){ bundle.put("antiworld_temporal_seconds", remaining); }

	@Override public void restore(Bundle bundle){
		remaining = bundle.contains("antiworld_temporal_seconds")
				? Math.max(0, Math.min(INTERVAL, bundle.getFloat("antiworld_temporal_seconds"))) : INTERVAL;
	}
}

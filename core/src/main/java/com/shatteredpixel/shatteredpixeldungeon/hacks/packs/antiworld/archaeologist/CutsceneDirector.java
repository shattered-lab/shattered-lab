/*
 * Shattered Lab, content pack "Antiworld: Archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * CutsceneDirector: an ordered timeline of shots; each gets its progress from 0 to 1 every frame.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import java.util.ArrayList;

public final class CutsceneDirector {

	//java.util.function.Consumer needs Android 7
	public interface Render {
		void at(float progress);
	}

	private static class Shot {
		final float duration;
		final Render render;

		Shot(float duration, Render render){
			this.duration = duration;
			this.render = render;
		}
	}

	private final ArrayList<Shot> shots = new ArrayList<>();
	private int index;
	private float time;

	public CutsceneDirector shot(float seconds, Render draw){
		if (seconds <= 0) throw new IllegalArgumentException("duration");
		shots.add(new Shot(seconds, draw));
		return this;
	}

	public int shots(){
		return shots.size();
	}

	//true once every shot is over
	public boolean tick(float dt){
		time += Math.max(0, dt);
		while (index < shots.size() && time >= shots.get(index).duration){
			shots.get(index).render.at(1f);
			time -= shots.get(index++).duration;
		}
		if (index == shots.size()) return true;
		Shot s = shots.get(index);
		s.render.at(time / s.duration);
		return false;
	}
}

/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Watchtower: lends the hero its sight (4 tiles, 6 with the talent at +2) and draws the attention of
 * every enemy that sees it. Its sight joins the hero's in Level.updateFieldOfView (AdventurerHooks).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

public class WatchTower extends Structure {

	{
		HP = HT = 15;
		spriteClass = BuildingSprites.WatchTowerSprite.class;
		actPriority = HERO_PRIO+1;
		viewDistance = 4;
	}

	public void updateFOV() {
		viewDistance = talent(Talent.WATCHTOWER) > 1 ? 6 : 4;
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView(this, fieldOfView);
	}

	@Override
	public void onBuilt() {
		updateFOV();
		Dungeon.observe();
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 5);
	}

	//is this enemy going for any watchtower already?
	private static boolean targetsTower(Mob m){
		for (Char ch : Actor.chars()){
			if (ch instanceof WatchTower && m.isTargeting(ch)) return true;
		}
		return false;
	}

	@Override
	protected boolean act() {
		viewDistance = talent(Talent.WATCHTOWER) > 1 ? 6 : 4;
		for (Char ch : Actor.chars()) {
			if (ch instanceof Mob && ch.alignment == Alignment.ENEMY) {
				Mob enemy = (Mob)ch;
				if (!targetsTower(enemy)
						&& enemy.fieldOfView != null
						&& enemy.fieldOfView[this.pos]) {
					enemy.aggro(this);
				}
			}
		}
		return super.act();
	}

	@Override
	public void destroy() {
		super.destroy();
		if (Dungeon.hero != null) {
			Dungeon.observe();
			GameScene.updateFog(pos, viewDistance+1);
		}
	}
}

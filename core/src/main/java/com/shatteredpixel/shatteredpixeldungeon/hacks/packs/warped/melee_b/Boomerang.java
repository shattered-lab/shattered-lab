/*
 * Shattered Lab, content pack "Warped: weapons II".
 * Boomerang: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from SPS-PD.
 * Tier 2 unique boomerang that never wears out and returns like the vanilla heavy boomerang; now and then a hit shakes a dewdrop loose.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSharpshooting;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.watabou.utils.PointF;

public class Boomerang extends HeavyBoomerang {

	{
		image = MeleeBSheet.BOOMERANG;
		tier = 2;
		unique = true;
		bones = false;
		stackable = false;
		baseUses = 100; //never wears out in practice
	}

	@Override
	public int defaultQuantity() {
		return 1;
	}

	@Override
	public int min(int lvl) {
		return 5 + 2*lvl;
	}

	@Override
	public int max(int lvl) {
		return 10 + 4*lvl;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//1 in 50 hits shakes a dewdrop loose from the target
		if (Random.Int(50) == 0){
			Dungeon.level.drop(new Dewdrop(), defender.pos).sprite.drop();
		}
		return super.proc(attacker, defender, damage);
	}
}


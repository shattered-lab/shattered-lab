/*
 * Shattered Lab.
 * MissileFlight: how the packs' shots fly. MissileSprite spins everything it does not know, so arrows and bullets
 * of the packs are listed here: they fly point first, at the speed their fork gave them. Looks only, no rules.
 * By class and not by instance: a guest in a co-op game gets many shots without their item (MissileLook).
 * Changes from the forks: honey arrows (Warped), the rat archers' and the Multirat's arrows and Cupid's arrow
 * (Antiworld) and the blinking man's arrow (Summoning) spun there, here they fly straight like every other arrow.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms.BetrayerMissiles;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.Multirat;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing.FishingSpear;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer.BuildingSprites;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer.ArcherMissile;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.FT;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.GL;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.Gun;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.LG;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.RebelSprite;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.SWATSprite;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.SoldierSprite;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.TankSprite;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicShot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.SwordAura;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss.AbyssSprites;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles.ForestDart;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles.HoneyArrow;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles.MindArrow;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import java.util.Map;

public final class MissileFlight {

	private MissileFlight(){}

	private static final Class<?>[] STRAIGHT = {
			//Re-ARranged
			ArcherMissile.class, Gun.Bullet.class, MedicShot.class,
			SoldierSprite.SoldierShot.class, SWATSprite.SWATShot.class, RebelSprite.RebelShot.class, TankSprite.TankShot.class,
			BuildingSprites.CannonShot.class, BuildingSprites.MachineGunBullet.class, BuildingSprites.MineShot.class,
			//Warped, Experienced
			ForestDart.class, MindArrow.class, HoneyArrow.class, FishingSpear.class,
			//Antiworld, Summoning
			Multirat.Arrow.class, BetrayerMissiles.CupidArrow.class, AbyssSprites.BlinkingManSprite.TenguJavelin.class
	};

	public static void straight( Map<Class<? extends Item>, Integer> spins ){
		for (Class<?> c : STRAIGHT) spins.put( c.asSubclass( Item.class ), 0 );
	}

	/** how much faster than a thrown item it flies, 1 for everything which is not listed */
	public static float speed( Item item, Class<?> kind ){
		if (kind == null) return 1f;
		if (item instanceof MedicShot) return ((MedicShot) item).flightSpeed();
		if (is( kind, FT.FTBullet.class, LG.LGBullet.class )) return 1000f;
		if (is( kind, GL.GLBullet.class )) return 1.2f;
		if (is( kind, Gun.Bullet.class, ArcherMissile.class, BuildingSprites.CannonShot.class, BuildingSprites.MachineGunBullet.class )) return 3f;
		if (is( kind, SwordAura.Aura.class )) return 5f;
		if (is( kind, SoldierSprite.SoldierShot.class, SWATSprite.SWATShot.class, RebelSprite.RebelShot.class, TankSprite.TankShot.class )) return 1.5f;
		if (is( kind, BuildingSprites.MineShot.class )) return 0.7f;
		return 1f;
	}

	private static boolean is( Class<?> kind, Class<?>... of ){
		for (Class<?> c : of) if (c.isAssignableFrom( kind )) return true;
		return false;
	}
}

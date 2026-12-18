/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the pack's game hooks, called from mod code only.
 * - onEnemyDeath (SproutedHooks.onEnemyDeath): the "Monster meat" rule, and Goo's Mr Destructo (F Goo: half of
 *   its kills, with the "pack loot" rule).
 * - transmute (the Warped pantry's well of transmutation): F WaterOfTransmutation recharges an inactive
 *   Mr Destructo and upgrades an active one to Mr Destructo 2.0.
 * - berry, regrowth: the rat boss's loot, items of other packs only while those packs are on.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackLoot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory.ScrollOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blackberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blueberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Cloudberry;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

public class ItemHooks {

	//F Goo: loot ActiveMrDestructo at 0.5
	public static final float GOO_TURRET = 0.5f;

	//with the pack on; no random number unless the rule or the pack loot rule asks for one
	public static void onEnemyDeath( Mob mob ) {
		MeatDrops.onEnemyDeath( mob );
		if (mob instanceof Goo && ModRules.on( PackLoot.ID ) && Random.Float() < GOO_TURRET) {
			Dungeon.level.drop( new ActiveMrDestructo(), mob.pos ).sprite.drop();
		}
	}

	//the well of transmutation; null for any other item
	public static Item transmute( Item item ) {
		if (item instanceof InactiveMrDestructo2) return new ActiveMrDestructo2();
		if (item instanceof InactiveMrDestructo) return new ActiveMrDestructo();
		if (item instanceof ActiveMrDestructo2) return null;
		if (item instanceof ActiveMrDestructo) return new ActiveMrDestructo2();
		return null;
	}

	//F Generator.Category.BERRY: blackberry 8, blueberry 2, cloudberry 2, moon berry 1
	public static Item berry() {
		switch (Random.chances( new float[]{8, 2, 2, 1} )) {
			case 0: return pantry( new Blackberry() );
			case 1: return pantry( new Blueberry() );
			case 2: return pantry( new Cloudberry() );
			default: return new Moonberry();
		}
	}

	public static Item regrowth() {
		return SproutedHooks.on( "warped_armory" ) ? new ScrollOfRegrowth() : null;
	}

	private static Item pantry( Item item ) {
		return SproutedHooks.on( MeatDrops.PANTRY ) ? item : null;
	}
}

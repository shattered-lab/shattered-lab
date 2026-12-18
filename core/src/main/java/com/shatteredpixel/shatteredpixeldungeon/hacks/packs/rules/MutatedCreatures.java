/*
 * Shattered Lab
 * Mod rule from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), challenge "gene mutation" (SBSG): every
 * monster that spawns carries one of 6 random mutations (see Mutation). Allies, NPCs and bosses are
 * left alone.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;

public class MutatedCreatures extends ModRule {

	public static final String ID = "magicling_mutations";

	@Override
	public String id(){
		return ID;
	}

	//gives a freshly created monster its mutation. Called by Level.createMob (//SHD hook).
	public static void roll(Mob mob){
		if (!ModRules.on(ID)) return;
		if (mob.alignment != Char.Alignment.ENEMY || mob instanceof NPC) return;
		if (mob.properties().contains(Char.Property.BOSS) || mob.properties().contains(Char.Property.MINIBOSS)) return;
		if (mob.buff(Mutation.class) != null) return;
		Mutation.give(mob);
	}
}

/*
 * Shattered Lab, content pack "Antiworld: enemy alchemy".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * EnemyFamily: the nine families of enemies. Each has a common material and, but for the last, a rare one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;

import java.util.Locale;

//names are saved in items and masteries: never rename one
public enum EnemyFamily {

	RODENT("rat_pelt", "blood_gland", AlchemySheet.RAT_PELT, AlchemySheet.BLOOD_GLAND),
	GNOLL("gnoll_tail_fur", "scent_gland", AlchemySheet.GNOLL_FUR, AlchemySheet.SCENT_GLAND),
	SKELETON("bone_shard", "bone_core", AlchemySheet.BONE_SHARD, AlchemySheet.BONE_CORE),
	SPIDER("spider_chelicera", "spider_silk", AlchemySheet.CHELICERA, AlchemySheet.SPIDER_SILK),
	DEMON("demon_hide", "infernal_heart", AlchemySheet.DEMON_HIDE, AlchemySheet.INFERNAL_HEART),
	UNDEAD("necrotic_fragment", "grave_ash", AlchemySheet.NECROTIC, AlchemySheet.GRAVE_ASH),
	CONSTRUCT("metal_scrap", "arc_core", AlchemySheet.METAL_SCRAP, AlchemySheet.ARC_CORE),
	GENERIC("monster_remnant", null, AlchemySheet.REMNANT, 0),
	ELEMENTAL("elemental_fragment", "elemental_core", AlchemySheet.ELEMENTAL, AlchemySheet.ELEMENTAL_CORE);

	public final String key, rareKey;
	public final int image, rareImage;

	EnemyFamily(String key, String rareKey, int image, int rareImage){
		this.key = key;
		this.rareKey = rareKey;
		this.image = image;
		this.rareImage = rareImage;
	}

	//by the class's name first, as in the fork, then by its properties
	public static EnemyFamily of(Mob mob){
		String name = mob.getClass().getSimpleName().toLowerCase(Locale.ENGLISH);
		if (name.contains("rat")) return RODENT;
		if (name.contains("gnoll")) return GNOLL;
		if (name.contains("skeleton")) return SKELETON;
		if (name.contains("spider") || name.contains("spinner")) return SPIDER;
		if (name.contains("demon") || name.contains("imp")) return DEMON;
		if (name.contains("elemental")) return ELEMENTAL;
		if (Char.hasProp(mob, Char.Property.UNDEAD)) return UNDEAD;
		if (Char.hasProp(mob, Char.Property.INORGANIC)) return CONSTRUCT;
		return GENERIC;
	}

	static EnemyFamily byName(String name){
		for (EnemyFamily f : values()) if (f.name().equals(name)) return f;
		return GENERIC;
	}
}

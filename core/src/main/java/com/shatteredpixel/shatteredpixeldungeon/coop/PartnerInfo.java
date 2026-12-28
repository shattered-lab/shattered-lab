/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * SPD Koop
 * Copyright (C) 2026 ceddie
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.coop;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * What the lists of saved games and rankings show about a hero other than the first one.
 */
public class PartnerInfo {

	public final HeroClass heroClass;
	public final int level;
	public final int tier;

	private PartnerInfo( HeroClass heroClass, int level, int tier ){
		this.heroClass = heroClass;
		this.level = level;
		this.tier = tier;
	}

	//empty alone
	public static ArrayList<PartnerInfo> ofParty(){
		ArrayList<PartnerInfo> result = new ArrayList<>();
		for (int i = 1; i < Party.size(); i++){
			Hero h = Party.get(i);
			result.add( new PartnerInfo( h.heroClass, h.lvl, h.tier() ) );
		}
		return result;
	}

	//games of two heroes have only these
	private static final String CLASS = "coop_class";
	private static final String TIER  = "coop_tier";
	//and the others follow here
	private static final String MORE_CLASSES = "coop_more_classes";
	private static final String MORE_LEVELS  = "coop_more_levels";
	private static final String MORE_TIERS   = "coop_more_tiers";

	//the level of the first partner has another key in rankings and saved games
	public static void store( Bundle bundle, ArrayList<PartnerInfo> partners, String levelKey ){
		if (partners.isEmpty()) return;
		bundle.put( CLASS, partners.get(0).heroClass );
		bundle.put( levelKey, partners.get(0).level );
		bundle.put( TIER, partners.get(0).tier );
		int more = partners.size() - 1;
		if (more == 0) return;
		String[] classes = new String[more];
		int[] levels = new int[more], tiers = new int[more];
		for (int i = 0; i < more; i++){
			PartnerInfo p = partners.get(i + 1);
			classes[i] = p.heroClass.name();
			levels[i] = p.level;
			tiers[i] = p.tier;
		}
		bundle.put( MORE_CLASSES, classes );
		bundle.put( MORE_LEVELS, levels );
		bundle.put( MORE_TIERS, tiers );
	}

	public static ArrayList<PartnerInfo> restore( Bundle bundle, String levelKey ){
		ArrayList<PartnerInfo> result = new ArrayList<>();
		if (!bundle.contains( CLASS )) return result;
		result.add( new PartnerInfo( bundle.getEnum( CLASS, HeroClass.class ), bundle.getInt( levelKey ), bundle.getInt( TIER ) ) );
		if (!bundle.contains( MORE_CLASSES )) return result;
		String[] classes = bundle.getStringArray( MORE_CLASSES );
		int[] levels = bundle.getIntArray( MORE_LEVELS ), tiers = bundle.getIntArray( MORE_TIERS );
		for (int i = 0; i < classes.length; i++){
			result.add( new PartnerInfo( HeroClass.valueOf( classes[i] ), levels[i], tiers[i] ) );
		}
		return result;
	}
}

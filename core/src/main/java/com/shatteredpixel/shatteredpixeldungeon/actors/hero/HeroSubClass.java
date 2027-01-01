/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.Game;

public enum HeroSubClass {

	NONE(HeroIcon.NONE),

	BERSERKER(HeroIcon.BERSERKER),
	GLADIATOR(HeroIcon.GLADIATOR),

	BATTLEMAGE(HeroIcon.BATTLEMAGE),
	WARLOCK(HeroIcon.WARLOCK),
	
	ASSASSIN(HeroIcon.ASSASSIN),
	FREERUNNER(HeroIcon.FREERUNNER),
	
	SNIPER(HeroIcon.SNIPER),
	WARDEN(HeroIcon.WARDEN),

	CHAMPION(HeroIcon.CHAMPION),
	MONK(HeroIcon.MONK),

	PRIEST(HeroIcon.PRIEST),
	PALADIN(HeroIcon.PALADIN),

	//SHD: subclasses of pack classes (hacks/packs/classes), appended only; icons from 1000 are on the class's own sheet
	SLASHER(1000), MASTER(1001), SLAYER(1002),
	KING(2000),
	//Archer (pack rearranged_archer), icons from 5000
	BOWMASTER(5000), JUGGLER(5001), SHARPSHOOTER(5002),
	//Re-ARranged Knight (pack rearranged_knight)
	DEATHKNIGHT(3000), HORSEMAN(3001), CRUSADER(3002),
	//Gunner (pack rearranged_gunner)
	OUTLAW(4000), GUNSLINGER(4001), SPECIALIST(4002),
	//pack rearranged_medic
	SAVIOR(7000), THERAPIST(7001), MEDICALOFFICER(7002),
	//SHD: Adventurer (pack rearranged_adventurer)
	ENGINEER(6000), EXPLORER(6001), RESEARCHER(6002),
	//SHD: Tainted Warrior (pack antiworld_tainted_warrior)
	WEIGHTLIFTER(8000), SUMO(8001),
	//SHD: Heretic (pack antiworld_heretic): the game's priest and paladin icons, as in the fork
	BEGGAR(HeroIcon.PRIEST), DOOMED(HeroIcon.PALADIN), //SHD
	BLOODIED(10000), POSSIBLE(10001), //SHD
	MYCELIUM_MOTHER(HeroIcon.WARDEN), BLIGHTED_QUEEN(HeroIcon.SNIPER), //SHD
	JEWELER(9000), ALCHEMIST(9001), //SHD
	TANK(HeroIcon.CHAMPION), VIAL_MASTER(HeroIcon.MONK), //SHD: Mechanical Hunter
	//SHD: Cram Dungeon (pack cram_yokai): Oni, Kitsune
	KEEPER(14000), SPREADER(14001), CHIMERA(15002), TRUE_FOX(15003), //SHD
	PETRIFIED(16000), PERFECTED(16001), //SHD: Archaeologist (pack antiworld_archaeologist)
	//SHD: Magic Ling (pack magicling_spellsword)
	ARCANE_SWORD_SAINT(17001), OVERLIMIT_MAGIC_WARRIOR(17002); //SHD

	int icon;

	HeroSubClass(int icon){
		this.icon = icon;
	}
	
	public String title() {
		return Messages.get(this, name());
	}

	public String shortDesc() {
		return Messages.get(this, name()+"_short_desc");
	}

	public String desc() {
		//Include the staff effect description in the battlemage's desc if possible
		if (this == BATTLEMAGE){
			String desc = Messages.get(this, name() + "_desc");
			if (Game.scene() instanceof GameScene){
				MagesStaff staff = Party.local().belongings.getItem(MagesStaff.class);
				if (staff != null && staff.wandClass() != null){
					desc += "\n\n" + Messages.get(staff.wandClass(), "bmage_desc");
					desc = desc.replaceAll("_", "");
				}
			}
			return desc;
		} else {
			return Messages.get(this, name() + "_desc");
		}
	}

	public int icon(){
		return icon;
	}

}

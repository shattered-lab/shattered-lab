/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * rule "Monster meat". Monsters drop meat as in Sprouted (F food/Meat and the loot of each monster). Sprouted's
 * meat is the monster meat of the Warped pantry pack (warped_pantry MonsterMeat); its other drops are the
 * game's own meats. A second loot of the fork only rolls when the first fails, so its chance here is the
 * fork's (1 - first) x second:
 *   marsupial rat 50%, albino rat 100%, brown bat, grey rat and spectral rat 50% (Warped's monsters);
 *   gnoll and brute 25%, vampire bat 5/12 (after the healing potion's 1/6), evil eye 45%;
 *   dwarf warlock 8.5%, gnoll shaman 6.7%, monk 9%, succubus 9.5%;
 *   elementals: chargrilled meat 45%; scorpio: mystery meat 26.6%;
 *   sewer crab: mystery meat 50% in all (the game's crab already drops it at 1/6, so the rule adds 40%); the
 *   great crab of the ghost quest one more mystery meat at 50% (its own two stay).
 * The rat boss, the gnoll trickster and the gnoll archer drop no meat (their first loot always comes first).
 * While warped_pantry is off, mystery meat drops in place of monster meat. Hunger is unchanged.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.BrownBat;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.GnollArcher;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.GreyRat;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.SpectralRat;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.MonsterMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.watabou.utils.Random;

public class MeatDrops extends ModRule {

	public static final String ID = "sprouted_meat";

	public static final String PANTRY = "warped_pantry";

	@Override
	public String id() {
		return ID;
	}

	public enum Meat { MONSTER, CHARGRILLED, MYSTERY }

	//the fork's chance of a meat from this monster, 0 for none
	public static float chance( Mob mob ) {
		if (mob instanceof RatBoss || mob instanceof GnollTrickster || mob instanceof GnollArcher) return 0;
		if (mob instanceof Albino) return 1f;
		if (mob instanceof Rat || mob instanceof BrownBat || mob instanceof GreyRat || mob instanceof SpectralRat) return 0.5f;
		if (mob instanceof Gnoll || mob instanceof Brute) return (1 - 0.5f) * 0.5f;
		if (mob instanceof Bat) return (1 - 1 / 6f) * 0.5f;
		if (mob instanceof Eye) return (1 - 0.1f) * 0.5f;
		if (mob instanceof Warlock) return (1 - 0.83f) * 0.5f;
		if (mob instanceof Shaman) return (1 - 0.33f) * 0.1f;
		if (mob instanceof Monk) return (1 - 0.1f) * 0.1f;
		if (mob instanceof Succubus) return (1 - 0.05f) * 0.1f;
		if (mob instanceof Elemental) return (1 - 0.1f) * 0.5f;
		if (mob instanceof Scorpio) return (1 - 0.2f) * 0.333f;
		if (mob instanceof GreatCrab) return 0.5f;
		//the game's 1/6 and this together give the fork's 1/2
		if (mob instanceof Crab) return (0.5f - 1 / 6f) / (1 - 1 / 6f);
		return 0;
	}

	public static Meat meat( Mob mob ) {
		if (mob instanceof Elemental) return Meat.CHARGRILLED;
		if (mob instanceof Scorpio || mob instanceof Crab) return Meat.MYSTERY;
		return Meat.MONSTER;
	}

	public static Item make( Meat meat ) {
		switch (meat) {
			case CHARGRILLED: return new ChargrilledMeat();
			case MYSTERY: return new MysteryMeat();
			default: return SproutedHooks.on( PANTRY ) ? new MonsterMeat() : new MysteryMeat();
		}
	}

	//SproutedHooks.onEnemyDeath with the pack on. Draws no random number while the rule is off or for a monster
	//with no meat.
	public static void onEnemyDeath( Mob mob ) {
		if (!ModRules.on( ID )) return;
		float chance = chance( mob );
		if (chance <= 0 || Random.Float() >= chance) return;
		Dungeon.level.drop( make( meat( mob ) ), mob.pos ).sprite.drop();
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * FireFishSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Unique, cursed (library only). Sometimes hexes and ignites every enemy in sight. Duelist ability: the sword's cleave.
 * The fork's tier is 6; here it is tier 5. Its alchemy link to the ice fish sword is left out.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon.Enchantment;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class FireFishSword extends MLWeapon {

	{
		image = MLSheet.FIRE_FISH;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;
		tier = 5;
		ACC = 2.90f;
		DLY = 1.6f;
		cursed = true;
		enchant( Enchantment.randomCurse() );
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl * 3;
	}

	@Override
	public int max(int lvl) {
		return 6 + lvl * 7;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (attacker instanceof Hero && Random.Int( 10 ) == 3){
			for (Char ch : enemiesNear( (Hero) attacker, 99 )){
				if (ch == defender) continue;
				Buff.prolong( ch, Hex.class, Hex.DURATION );
				Buff.affect( ch, Burning.class ).reignite( ch, 8f );
			}
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	protected int baseChargeUse( Hero hero, Char target ){
		return cleaveChargeUse( hero );
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		Sword.cleaveAbility( hero, target, 1, augment.damageFactor( 7 + buffedLvl() ), this );
	}

	@Override
	public String abilityInfo() {
		return boostInfo( levelKnown ? 7 + buffedLvl() : 7 );
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat( level, 7 + level );
	}
}

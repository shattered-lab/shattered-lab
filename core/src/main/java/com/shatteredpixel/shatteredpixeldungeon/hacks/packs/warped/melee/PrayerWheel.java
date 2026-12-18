/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * PrayerWheel: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class PrayerWheel extends PackWeapon {

	{
		image = MeleeSheet.PRAYER_WHEEL;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.1f;

		tier = 4;
		ACC = 0.8f; //0.8x accuracy
		DLY = 1.2f; //~0.83x speed
	}

	private static final int CHARGE_CAP = 17;
	private int charge = 0;

	@Override
	public int max(int lvl) {
		return  6*(tier+1) +    //30 base, up from 25
				lvl*(tier+1);   //scaling unchanged
	}

	@Override
	public int damageRoll(Char owner) {
		int damage = super.damageRoll(owner);
		if (charge >= CHARGE_CAP) {
			damage *= 5;
			SpatialSound.play(Assets.Sounds.HIT_STRONG, owner);
		}
		return damage;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (charge >= CHARGE_CAP) {
			charge = 0;
		}
		charge++;
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc") + " " + Messages.get(this, "charge", charge, CHARGE_CAP);
	}

	private static final String CHARGE = "charge";

	@Override
	public void storeInBundle(com.watabou.utils.Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CHARGE, charge);
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		charge = bundle.getInt(CHARGE);
	}

	private int blessTurns(int level){ return Math.min( 6, 3 + level / 2 ); }

	@Override
	public String targetingPrompt() {
		return null;
	}

	//the wheel is turned: a blessing, one affliction lifted, and the wheel's own count moves on three
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		beforeAbilityUsed( hero, null );
		Buff.prolong( hero, Bless.class, blessTurns( buffedLvl() ) );
		Class<?>[] afflictions = { Poison.class, Bleeding.class, Burning.class, Cripple.class, Weakness.class,
				Blindness.class, Vertigo.class, Slow.class, Terror.class, Chill.class, Ooze.class };
		for (Class<?> c : afflictions){
			@SuppressWarnings("unchecked")
			Buff b = hero.buff( (Class<? extends Buff>) c );
			if (b != null){
				b.detach();
				break;
			}
		}
		charge = Math.min( CHARGE_CAP, charge + 3 );
		if (hero.sprite != null){
			hero.sprite.emitter().burst( Speck.factory( Speck.LIGHT ), 8 );
			new Flare( 6, 18 ).color( 0xFFE9A0, true ).show( hero.sprite, 0.8f ).angularSpeed = 180;
		}
		SpatialSound.play( Assets.Sounds.CHARMS, hero, 1f, 1.1f );
		hero.sprite.operate( hero.pos );
		hero.next();
		afterAbilityUsed( hero );
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", blessTurns(levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString( blessTurns(level) );
	}
}

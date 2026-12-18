/*
 * Shattered Lab, content pack "Warped: monsters I".
 * ChaosMage: from Warped Pixel Dungeon (GabriWar, GPLv3) and Unleashed Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.watabou.utils.Random;

//Drinks the life out of what it hits and throws whatever curse comes to hand
public class ChaosMage extends Mob {

	{
		spriteClass = MobsASprites.ChaosMageSprite.class;

		HP = HT = 125;
		defenseSkill = 28;
		baseSpeed = 2f;
		viewDistance = 4;

		EXP = 15;
		maxLvl = 30;

		state = HUNTING;

		properties.add( Property.DEMONIC );

		loot = PotionOfExperience.class;
		lootChance = 0.02f;

		resistances.add( Grim.class );
		resistances.add( Vampiric.class );
		resistances.add( WandOfDisintegration.class );
		resistances.add( ScrollOfPsionicBlast.class );
		immunities.add( Terror.class );
		immunities.add( Vertigo.class );
		immunities.add( Charm.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 35 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 40;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 18 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (enemy instanceof Hero) {
			corrupt( (Hero) enemy );
		}
		if (damage > 0) {
			HP = Math.min( HT, HP + Random.IntRange( 0, damage ) );
			if (sprite != null) {
				sprite.emitter().burst( ShadowParticle.UP, 2 );
			}
		}
		return damage;
	}

	private void corrupt( Hero hero ) {
		switch (Random.Int( 7 )) {
			case 0:
				Buff.prolong( hero, Vertigo.class, 4 );
				break;
			case 1:
				Buff.affect( hero, Poison.class ).set( 3 );
				break;
			case 2:
				Buff.affect( hero, Burning.class ).reignite( hero );
				break;
			case 3:
				Buff.prolong( hero, Blindness.class, 4 );
				break;
			case 4:
				Buff.prolong( hero, Slow.class, 6 );
				break;
			default:
				//two cases in seven land nothing at all
				break;
		}
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * ColdMagicRat: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//"Frost Magic Rat": a slow caster of frost bolts that can blind
public class ColdMagicRat extends Mob {

	private static final float TIME_TO_ZAP = 3f;

	{
		spriteClass = NormalSprites.ColdRatSprite.class;

		HP = HT = 30;
		defenseSkill = 4;

		EXP = 9;
		maxLvl = 15;

		loot = Generator.Category.SEED;
		lootChance = 0.6f;

		properties.add( Property.UNDEAD );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 12 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 1, 3 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )) {
			return super.doAttack( enemy );
		} else if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( enemy.pos );
			return false;
		} else {
			zap();
			return true;
		}
	}

	//used so resistances can differentiate between melee and magical attacks
	public static class DarkBolt {}

	private void zap() {
		spend( TIME_TO_ZAP );
		Invisibility.dispel( this );
		Char enemy = this.enemy;
		if (hit( this, enemy, true )) {
			if (Party.isHero(enemy) && Random.Int( 2 ) == 0) {
				Buff.prolong( enemy, Blindness.class, 6f );
				Sample.INSTANCE.play( Assets.Sounds.DEBUFF );
			}
			enemy.damage( Random.NormalIntRange( 10, 12 ), new DarkBolt() );
			if (Party.isHero(enemy) && !enemy.isAlive()) {
				Dungeon.fail( this );
				GLog.n( Messages.get( this, "frost_kill" ) );
			}
		} else {
			enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
		}
	}

	public void onZapComplete() {
		zap();
		next();
	}

	@Override
	public Item createLoot() {
		if (Random.Int( 3 ) == 0) {
			switch (Random.Int( 9 )) {
				case 0: return new PotionOfFrost();
				case 1: return new PotionOfLiquidFlame();
				case 2: return new PotionOfToxicGas();
				case 3: return new PotionOfHaste();
				case 4: return new PotionOfInvisibility();
				case 5: return new PotionOfLevitation();
				case 6: return new PotionOfParalyticGas();
				case 7: return new PotionOfPurity();
				default: return new PotionOfMindVision();
			}
		}
		return Generator.randomUsingDefaults( Generator.Category.SEED );
	}
}

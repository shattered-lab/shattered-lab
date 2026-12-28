/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * IceGolem: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//"Frost Golem": a slow, heavy caster of frost bolts. Its fists sometimes throw the hero across the floor.
public class IceGolem extends Mob {

	private static final float TIME_TO_ZAP = 5f;

	{
		spriteClass = NormalSprites.IceGolemSprite.class;

		HP = HT = Random.Int( 70, 90 );
		defenseSkill = 15;

		EXP = 3;
		maxLvl = 22;

		loot = PotionOfFrost.class;
		lootChance = 0.3f;

		properties.add( Property.ICY );
		properties.add( Property.INORGANIC );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 18 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 15;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 0, 1 );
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

	//a melee hit by the golem sometimes teleports the hero away and hurts a bit more
	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Party.isHero(enemy) && Random.Int( 3 ) == 0) {
			damage += 10;
			ScrollOfTeleportation.teleportChar( enemy );
		}
		return damage;
	}

	//used so resistances can differentiate between melee and magical attacks
	public static class DarkBolt {}

	private void zap() {
		spend( TIME_TO_ZAP );
		Invisibility.dispel( this );
		Char enemy = this.enemy;
		if (hit( this, enemy, true )) {
			if (Party.isHero(enemy) && Random.Int( 2 ) == 0) {
				Buff.affect( enemy, Chill.class, Chill.DURATION );
				Sample.INSTANCE.play( Assets.Sounds.DEBUFF );
			}
			enemy.damage( Random.NormalIntRange( 15, 25 ), new DarkBolt() );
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
		// 1/6 chance for healing, scaling to 0 over 8 drops (shared with the warlock's counter)
		if (Random.Int( 3 ) == 0 && Random.Int( 8 ) > Dungeon.LimitedDrops.WARLOCK_HP.count) {
			Dungeon.LimitedDrops.WARLOCK_HP.count++;
			return new PotionOfHealing();
		}
		Item i;
		do {
			i = Generator.randomUsingDefaults( Generator.Category.POTION );
		} while (i instanceof PotionOfHealing);
		return i;
	}
}

/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * BruteBot: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//"Heavy Armor Jackal": a slow armored brute with a parry focus. It throws bolas or tomahawks from a distance,
//and its death rage (the vanilla brute's) also calls every monster on the floor.
public class BruteBot extends Brute implements Hero.Doom {

	private static final int THROW_RANGE = 7;

	protected float focusCooldown = 0;
	//1: throws bolas (may cripple), 2: throws tomahawks (may make you bleed)
	public int count = Random.NormalIntRange( 1, 2 );

	{
		spriteClass = NormalSprites.BruteBotSprite.class;

		HP = HT = 80;
		defenseSkill = 12;
		baseSpeed = 0.75f;

		EXP = 15;
		maxLvl = 24;

		loot = Generator.Category.WEAPON;
		lootChance = 0.25f;

		properties.add( Property.MINIBOSS );

		immunities.add( Sleep.class );
		immunities.add( Burning.class );
		immunities.add( ToxicGas.class );
	}

	@Override
	protected void triggerEnrage() {
		super.triggerEnrage();
		if (Dungeon.level.heroFOV[pos]) {
			sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "enraged" ) );
			GLog.n( Messages.get( this, "died" ) );
		}
		AlarmTrap trap = new AlarmTrap();
		trap.pos = pos;
		trap.activate();
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		if (buff( Focus.class ) == null && state == HUNTING && focusCooldown <= 0) {
			Buff.affect( this, Focus.class );
		}
		return result;
	}

	@Override
	public int damageRoll() {
		return buff( BruteRage.class ) != null ?
				Random.NormalIntRange( 20, 50 ) :
				Random.NormalIntRange( 15, 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 40;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 8, 12 );
	}

	@Override
	public int defenseSkill( Char enemy ) {
		if (buff( Focus.class ) != null && paralysed == 0 && state != SLEEPING) {
			return INFINITE_EVASION;
		}
		return super.defenseSkill( enemy );
	}

	@Override
	protected void spend( float time ) {
		focusCooldown -= time;
		super.spend( time );
	}

	@Override
	public void move( int step, boolean travelling ) {
		//moving reduces the cooldown by an additional 0.67
		if (travelling) focusCooldown -= 0.67f;
		super.move( step, travelling );
	}

	@Override
	public String defenseVerb() {
		Focus f = buff( Focus.class );
		if (f == null) {
			return super.defenseVerb();
		}
		f.detach();
		if (sprite != null && sprite.visible) {
			Sample.INSTANCE.play( Assets.Sounds.HIT_PARRY, 1, Random.Float( 0.96f, 1.05f ) );
		}
		focusCooldown = Random.NormalFloat( 6, 7 );
		return Messages.get( this, "parried" );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return Dungeon.level.distance( pos, enemy.pos ) <= THROW_RANGE
				&& new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	public void aggro( Char ch ) {
		//cannot be aggroed to something it can't see
		if (ch == null || fieldOfView == null || fieldOfView[ch.pos]) {
			super.aggro( ch );
		}
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 16 ) == 0) {
			if (count == 1) {
				Buff.prolong( enemy, Cripple.class, Cripple.DURATION );
			} else {
				Buff.affect( enemy, Bleeding.class ).set( 5f );
			}
		}
		return damage;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (Dungeon.level.distance( pos, enemy.pos ) <= 1) {
			return super.doAttack( enemy );
		}
		//a throw takes longer, unless the brute is raging
		spend( buff( BruteRage.class ) != null ? 1f : 3f );
		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.attack( enemy.pos );
			return false;
		}
		attack( enemy );
		return true;
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		if (cause != Chasm.class) {
			if (Random.Float() < 0.25f) {
				Dungeon.level.drop( Generator.randomArmor(), pos ).sprite.drop();
			}
			Dungeon.level.drop( new Gold( Random.IntRange( 80, 120 ) ), pos ).sprite.drop();
		}
	}

	@Override
	public void onDeath() {
		Dungeon.fail( this );
		GLog.n( Messages.get( this, "ondeath" ) );
	}

	public static class Focus extends Buff {

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon() {
			return BuffIndicator.MIND_VISION;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 1.5f, 0.25f, 0.25f );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc" );
		}
	}

	private static final String COUNT = "count";
	private static final String FOCUS_COOLDOWN = "focus_cooldown";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( COUNT, count );
		bundle.put( FOCUS_COOLDOWN, focusCooldown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		count = bundle.getInt( COUNT );
		focusCooldown = bundle.getFloat( FOCUS_COOLDOWN );
	}
}

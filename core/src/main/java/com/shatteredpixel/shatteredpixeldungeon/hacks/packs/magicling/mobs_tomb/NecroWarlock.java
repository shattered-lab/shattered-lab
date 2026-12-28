/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * NecroWarlock: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * A necromancer of high rank. Its blows carry a malicious hex: they prolong every debuff the target has by
 * 4-8 turns, or, if it has none, put 4 random ones on it. Each turn it lays a "wicked bone" on the nearest
 * undead or necro (TombMob.Necro) creature that is not an ally of the hero, as the fork does: that creature
 * bursts when it dies and hurts its foes next to it for half its damage roll.
 * It drops a potion (not healing, strength or experience) half the time, rolled as the fork rolls it.
 * Change: the burst hurts only the creature's foes (as the fork's text says; its code hurt everyone).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class NecroWarlock extends TombMob implements TombMob.Necro {

	{
		spriteClass = TombSprites.NecroWarlockSprite.class;

		HP = HT = 60;
		defenseSkill = 18;
		EXP = 13;
		maxLvl = 21;

		properties.add( Property.UNDEAD );

	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 15, 30 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 4 );
	}

	//as in the fork: its own 50% roll, which drop bonuses don't change
	@Override
	public void rollToDropLoot() {
		if (Dungeon.hero().lvl > maxLvl + 2) return;
		if (Random.Float() < 0.5f){
			Item loot = createLoot();
			if (loot != null) Dungeon.level.drop( loot, pos ).sprite.drop();
		}
		super.rollToDropLoot();
	}

	//any potion but healing, strength and experience
	@Override
	public Item createLoot() {
		Item p;
		do {
			p = Generator.randomUsingDefaults( Generator.Category.POTION );
		} while (p instanceof PotionOfHealing || p instanceof PotionOfStrength || p instanceof PotionOfExperience);
		return p;
	}

	//---- the malicious hex

	private static final Class[] DEBUFFS = {
			Slow.class, Paralysis.class, Weakness.class, Vulnerable.class, Cripple.class,
			Terror.class, Vertigo.class, Degrade.class, Frost.class
	};

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (enemy != null && enemy.isAlive()) hex( enemy );
		return super.attackProc( enemy, damage );
	}

	@SuppressWarnings("unchecked")
	public void hex( Char target ){
		float turns = Random.NormalIntRange( 4, 8 );
		boolean had = false;
		for (Buff b : target.buffs()){
			if (!negative( b )) continue;
			had = true;
			if (b instanceof Poison) ((Poison)b).set( turns );
			else if (b instanceof Burning) ((Burning)b).reignite( target, turns );
			else if (b instanceof FlavourBuff) Buff.prolong( target, (Class<? extends FlavourBuff>)b.getClass(), turns );
		}

		if (!had){
			ArrayList<Runnable> left = new ArrayList<>();
			for (final Class c : DEBUFFS){
				if (target.buff( c ) == null) left.add( () -> Buff.affect( target, (Class<? extends FlavourBuff>)c, turns ) );
			}
			if (target.buff( Burning.class ) == null) left.add( () -> Buff.affect( target, Burning.class ).reignite( target, turns ) );
			if (target.buff( Poison.class ) == null) left.add( () -> Buff.affect( target, Poison.class ).set( turns ) );
			Random.shuffle( left );
			for (int i = 0; i < Math.min( 4, left.size() ); i++) left.get( i ).run();
		}

		if (Dungeon.level.heroFOV[target.pos] && target.sprite != null){
			target.sprite.emitter().burst( ShadowParticle.CURSE, had ? 3 : 5 );
			Sample.INSTANCE.play( had ? Assets.Sounds.DEGRADE : Assets.Sounds.CURSED );
		}
	}

	private static boolean negative( Buff b ){
		if (b.type == Buff.buffType.NEGATIVE || b instanceof Poison || b instanceof Burning) return true;
		for (Class c : DEBUFFS) if (c.isInstance( b )) return true;
		return false;
	}

	//---- the wicked bone

	@Override
	protected boolean act() {
		layBone();
		return super.act();
	}

	public static boolean boneTarget( Char ch ){
		return TombMob.isNecro( ch ) || Char.hasProp( ch, Property.UNDEAD );
	}

	private void layBone(){
		Mob closest = null;
		int best = Integer.MAX_VALUE;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m == this || !m.isAlive() || m.alignment == Alignment.ALLY || !boneTarget( m )) continue;
			if (m.buff( WickedBone.class ) != null) continue;
			int d = Dungeon.level.distance( pos, m.pos );
			if (d < best){
				best = d;
				closest = m;
			}
		}
		if (closest != null){
			Buff.affect( closest, WickedBone.class );
			Buff.affect( closest, WickedBoneTimer.class, WickedBoneTimer.DURATION );
			if (Dungeon.level.heroFOV[closest.pos] && closest.sprite != null){
				closest.sprite.emitter().burst( ShadowParticle.UP, 3 );
				Sample.INSTANCE.play( Assets.Sounds.CURSED );
			}
		}
	}

	//the wicked bone wears off after a while
	public static class WickedBoneTimer extends FlavourBuff {

		public static final float DURATION = 100f;

		@Override
		public void detach() {
			super.detach();
			if (target != null && target.isAlive()) Buff.detach( target, WickedBone.class );
		}
	}

	//the damage source of a wicked bone's burst
	public static class BoneBurst implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail( NecroWarlock.class );
			GLog.n( Messages.get( WickedBone.class, "kill" ) );
		}
	}

	public static class WickedBone extends Buff {

		{
			type = buffType.POSITIVE;
		}

		private boolean burst = false;

		@Override
		public int icon() {
			return BuffIndicator.CORRUPT;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 0.6f, 0.35f, 0.9f );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", target == null ? "?" : target.name() );
		}

		//a dead creature's buffs are all detached when it is removed (Char.onRemove): that is the burst
		@Override
		public void detach() {
			if (!burst && target instanceof Mob && !target.isAlive()){
				burst = true;
				burst( (Mob)target );
			}
			super.detach();
		}

		private static void burst( Mob source ){
			if (Dungeon.level == null) return;
			int damage = Math.round( source.damageRoll() * 0.5f );
			for (int n : PathFinder.NEIGHBOURS9){
				int cell = source.pos + n;
				Char ch = Actor.findChar( cell );
				if (ch == null || ch == source || !ch.isAlive() || ch.alignment == source.alignment) continue;
				ch.damage( damage, new BoneBurst() );
				if (Dungeon.level.heroFOV[cell]) CellEmitter.center( cell ).burst( Speck.factory( Speck.BONE ), 2 );
			}
			if (Dungeon.level.heroFOV[source.pos]){
				CellEmitter.center( source.pos ).burst( Speck.factory( Speck.BONE ), 4 );
				Sample.INSTANCE.play( Assets.Sounds.BONES );
			}
		}
	}
}

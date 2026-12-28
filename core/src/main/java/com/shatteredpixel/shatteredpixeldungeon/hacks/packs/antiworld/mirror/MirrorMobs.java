/*
 * Shattered Lab, content pack "Antiworld: Mirror".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * MirrorMobs: the amalgamic monsters of the Mirror, distorted reflections of the game's own (the fork's
 * MirrorMobs). Each keeps its original's way of fighting:
 * - the amalgamic snake (a sewer snake): 75 HP and 450 evasion, never caught by surprise;
 * - the amalgamic thief (a crazy thief): 135 HP, moves 1.6 times as fast and steals;
 * - the amalgamic gnoll warlock (a dwarf warlock): 105 HP; from afar it casts a random cursed wand effect
 *   (fire and frost, gas, an area effect, a plant, an explosion, lightning or a hex) or a 20 damage bolt;
 * - the amalgamic ghoul (a dwarven ghoul): 150 HP, comes in pairs that raise each other;
 * - the amalgamic evil eye: 120 HP, flies; from afar it marks a line and fires a 45-65 death ray down it
 *   the next turn.
 * You calls the amalgam ghost (110 HP) and the amalgam bee (42 HP, flies, poisons); they give no experience.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class MirrorMobs {

	private MirrorMobs(){}

	//the Mirror's own monsters: what its floors spawn
	public static Mob random(){
		switch (Random.Int( 5 )){
			case 0: return new Serpent();
			case 1: return new Robber();
			case 2: return new Sorcerer();
			case 3: return new Revenant();
			default: return new Gaze();
		}
	}

	public static boolean isNative( Mob m ){
		return m instanceof Serpent || m instanceof Robber || m instanceof Sorcerer || m instanceof Revenant || m instanceof Gaze;
	}

	public static class Serpent extends Snake {
		{
			spriteClass = MirrorSprites.Snake.class;
			HP = HT = 75;
			defenseSkill = 450;
			EXP = 12;
			maxLvl = 30;
		}

		@Override
		public int damageRoll(){
			return Random.NormalIntRange( 20, 32 );
		}

		@Override
		public int attackSkill( Char target ){
			return 36;
		}

		@Override
		public boolean surprisedBy( Char enemy, boolean attacking ){
			return false;
		}
	}

	public static class Robber extends Thief {
		{
			spriteClass = MirrorSprites.Thief.class;
			HP = HT = 135;
			defenseSkill = 32;
			EXP = 13;
			maxLvl = 30;
			baseSpeed = 1.6f;
		}

		@Override
		public int damageRoll(){
			return Random.NormalIntRange( 18, 28 );
		}

		@Override
		public int attackSkill( Char target ){
			return 34;
		}
	}

	public static class Sorcerer extends Warlock {
		{
			spriteClass = MirrorSprites.Warlock.class;
			HP = HT = 105;
			defenseSkill = 28;
			EXP = 15;
			maxLvl = 30;
		}

		@Override
		protected boolean doAttack( Char enemy ){
			if (Dungeon.level.adjacent( pos, enemy.pos )) return super.doAttack( enemy );
			spend( 1f );
			if (sprite != null && sprite.visible){
				sprite.zap( enemy.pos, () -> {
					curse( enemy );
					next();
				} );
				return false;
			}
			curse( enemy );
			return true;
		}

		//a random effect of a cursed wand along the bolt, or a 20 damage dark bolt where the effect can't happen
		private void curse( Char enemy ){
			if (enemy == null || !enemy.isAlive()) return;
			Ballistica bolt = new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT );
			Wand origin = new WandOfMagicMissile();
			CursedWand.CursedEffect effect;
			switch (Random.Int( 7 )){
				case 0: effect = new CursedWand.BurnAndFreeze(); break;
				case 1: effect = new CursedWand.RandomGas(); break;
				case 2: effect = new CursedWand.RandomAreaEffect(); break;
				case 3: effect = new CursedWand.RandomPlant(); break;
				case 4: effect = new CursedWand.Explosion(); break;
				case 5: effect = new CursedWand.LightningBolt(); break;
				default: effect = new CursedWand.CurseEquipment();
			}
			if (effect.valid( origin, this, bolt, false )) effect.effect( origin, this, bolt, false );
			else enemy.damage( 20, new Warlock.DarkBolt() );
			if (Party.isHero(enemy) && !enemy.isAlive()) Dungeon.fail( this );
		}
	}

	public static class Revenant extends Ghoul {
		{
			spriteClass = MirrorSprites.Ghoul.class;
			HP = HT = 150;
			defenseSkill = 27;
			EXP = 14;
			maxLvl = 30;
		}

		@Override
		public int damageRoll(){
			return Random.NormalIntRange( 26, 42 );
		}

		@Override
		public int attackSkill( Char target ){
			return 36;
		}

		//the game's ghoul makes a ghoul partner; this one makes an amalgamic one (the fork's Ghoul.createPartner)
		@Override
		protected boolean act(){
			if (partnerID == -1){
				ArrayList<Integer> candidates = new ArrayList<>();
				int[] neighbours = { pos + 1, pos - 1, pos + Dungeon.level.width(), pos - Dungeon.level.width() };
				for (int n : neighbours){
					if (Dungeon.level.passable[n] && Actor.findChar( n ) == null
							&& (!Char.hasProp( this, Property.LARGE ) || Dungeon.level.openSpace[n])){
						candidates.add( n );
					}
				}
				if (!candidates.isEmpty()){
					Revenant child = new Revenant();
					child.partnerID = this.id();
					this.partnerID = child.id();
					if (state != SLEEPING) child.state = child.WANDERING;
					child.pos = Random.element( candidates );
					GameScene.add( child );
					Dungeon.level.occupyCell( child );
					if (sprite != null && sprite.visible) Actor.add( new Pushing( child, pos, child.pos ) );
					for (Buff b : buffs()){
						if (b.revivePersists) Buff.affect( child, b.getClass() );
					}
				}
			}
			return super.act();
		}
	}

	public static class Gaze extends Mob {
		{
			spriteClass = MirrorSprites.Eye.class;
			HP = HT = 120;
			defenseSkill = 29;
			EXP = 16;
			maxLvl = 30;
			flying = true;
			properties.add( Property.DEMONIC );
		}

		//the cell the ray is aimed at, -1 when not charging
		private int charge = -1;

		public int charge(){
			return charge;
		}

		@Override
		public int damageRoll(){
			return Random.NormalIntRange( 28, 42 );
		}

		@Override
		public int attackSkill( Char target ){
			return 38;
		}

		@Override
		protected boolean canAttack( Char enemy ){
			Ballistica b = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID );
			return b.dist > 0 && b.subPath( 1, b.dist ).contains( enemy.pos );
		}

		@Override
		protected boolean doAttack( Char enemy ){
			if (Dungeon.level.adjacent( pos, enemy.pos )) return super.doAttack( enemy );
			charge = enemy.pos;
			GameScene.targetedCell( charge, 1f );
			if (sprite instanceof MirrorSprites.Eye) ((MirrorSprites.Eye) sprite).chargeArt();
			spend( 1f );
			return true;
		}

		@Override
		protected boolean act(){
			if (charge >= 0){
				int p = charge;
				charge = -1;
				Ballistica b = new Ballistica( pos, p, Ballistica.STOP_SOLID );
				if (sprite != null && sprite.visible && sprite.parent != null){
					sprite.parent.add( new Beam.DeathRay( sprite.center(), DungeonTilemap.raisedTileCenterToWorld( b.collisionPos ) ) );
					sprite.zap( p, () -> sprite.idle() );
				}
				for (int c : b.subPath( 1, b.dist )){
					Char ch = Actor.findChar( c );
					if (ch != null && ch.alignment != alignment){
						ch.damage( Random.NormalIntRange( 45, 65 ), new Eye.DeathGaze() );
						if (Party.isHero(ch) && !ch.isAlive()) Dungeon.fail( this );
					}
				}
				spend( 1f );
				return true;
			}
			return super.act();
		}

		private static final String CHARGE = "charge";

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle( bundle );
			bundle.put( CHARGE, charge );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle( bundle );
			charge = bundle.contains( CHARGE ) ? bundle.getInt( CHARGE ) : -1;
		}
	}

	//You's summons
	public static class Ghost extends Mob {
		{
			spriteClass = MirrorSprites.Ghost.class;
			HP = HT = 110;
			defenseSkill = 25;
			EXP = 0;
			maxLvl = 30;
			properties.add( Property.BOSS_MINION );
		}

		@Override
		public int damageRoll(){
			return Random.NormalIntRange( 27, 43 );
		}

		@Override
		public int attackSkill( Char target ){
			return 35;
		}
	}

	public static class Bee extends Mob {
		{
			spriteClass = MirrorSprites.Bee.class;
			HP = HT = 42;
			defenseSkill = 28;
			EXP = 0;
			maxLvl = 30;
			flying = true;
			baseSpeed = 1.5f;
			properties.add( Property.BOSS_MINION );
		}

		@Override
		public int damageRoll(){
			return Random.NormalIntRange( 18, 28 );
		}

		@Override
		public int attackSkill( Char target ){
			return 34;
		}

		@Override
		public int attackProc( Char enemy, int damage ){
			Buff.affect( enemy, Poison.class ).set( 6f );
			return super.attackProc( enemy, damage );
		}
	}
}

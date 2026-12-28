/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * WashCrime: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 5, slow, reach 3. It grows with every kill (up to 100) and calls ghostly allies. The fork's ghost is a Wraith
 * that vanishes when no enemy is in sight; here it lives for a fixed number of turns. Duelist ability: a swing at everything in reach.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class WashCrime extends MLWeapon {

	private static final int MAX_GHOSTS = 5;

	private int kills;

	{
		image = MLSheet.WASH_CRIME;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.1f;

		tier = 5;
		RCH = 3;    //lots of extra reach
		DLY = 2.17f;
	}

	public float spawnChance(){
		return 0.3f + buffedLvl()*0.05f;
	}

	@Override
	public int min(int lvl) {
		return  2 + lvl + Math.min(kills / 2, 26);
	}

	@Override
	public int max(int lvl) {
		return  25 + lvl*6 + Math.min(kills / 2, 26);
	}

	@Override
	public float delayFactor( Char owner ) {
		//2.17 turns per swing, down to 1.5 after 100 kills
		DLY = 2.17f - kills*0.0067f;
		return super.delayFactor( owner );
	}

	@Override
	public int STRReq(int lvl) {
		int req = (9 + tier * 2) - (int)(Math.sqrt(8 * lvl + 1) - 1)/2;
		if (masteryPotionBonus){
			req -= 2;
		}
		return req;
	}

	@Override
	public String statsInfo() {
		return Messages.get( this, "stats_desc", kills );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		kills = bundle.getInt( "kills" );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "kills", kills );
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		final Char target = defender;
		//the kill is counted once the blow has landed
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}
			@Override
			protected boolean act() {
				if (!target.isAlive() && kills < 100) kills++;
				Actor.remove( this );
				return true;
			}
		} );

		if (Party.isHero(attacker) && kills >= 2 && Random.Float() < spawnChance()){
			int ghosts = 0;
			for (Mob m : Dungeon.level.mobs){
				if (m instanceof DiedGhost) ghosts++;
			}
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS9) {
				int cell = defender.pos + i;
				if (Dungeon.level.solid[cell] || Dungeon.level.pit[cell] || Actor.findChar( cell ) != null) continue;
				candidates.add( cell );
			}
			if (ghosts < MAX_GHOSTS && !candidates.isEmpty()){
				DiedGhost ghost = new DiedGhost();
				ghost.setBoost( kills / 10 );
				ghost.pos = Random.element( candidates );
				ghost.aggro( defender );
				GameScene.add( ghost );
				Dungeon.level.occupyCell( ghost );
				CellEmitter.get( ghost.pos ).burst( Speck.factory( Speck.EVOKE ), 4 );
			}
		}

		if (defender.isAlive() && Random.Int( 4 ) == 0) Buff.prolong( defender, Cripple.class, 8f );

		return super.proc( attacker, defender, damage );
	}

	public static class DiedGhost extends Wraith {

		private int boost;
		private int life = 25;

		{
			alignment = Alignment.ALLY;
			state = WANDERING;
		}

		public void setBoost( int boost ){
			this.boost = boost;
			HP = HT = 5 + boost;
			defenseSkill = 4 + boost;
		}

		@Override
		public int drRoll() {
			return Random.NormalIntRange( 3 + boost, 6 + boost );
		}

		@Override
		protected boolean act() {
			if (--life <= 0){
				die( null );
				return true;
			}
			return super.act();
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( "boost", boost );
			bundle.put( "life", life );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			boost = bundle.getInt( "boost" );
			life = bundle.getInt( "life" );
			defenseSkill = 4 + boost;
		}
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		sweep( hero, null );
	}

	@Override
	public String abilityInfo() {
		if (levelKnown){
			return Messages.get(this, "ability_desc", augment.damageFactor(min()), augment.damageFactor(max()));
		} else {
			return Messages.get(this, "typical_ability_desc", min(0), max(0));
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return augment.damageFactor(min(level)) + "-" + augment.damageFactor(max(level));
	}
}

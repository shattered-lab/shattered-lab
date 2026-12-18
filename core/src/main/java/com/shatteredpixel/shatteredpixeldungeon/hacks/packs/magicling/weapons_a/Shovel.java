/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * Shovel: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 2. Slain enemies may leave a pile of bones with an item in it. Duelist ability: dig for a chest (a few digs per floor;
 * the fork counts them on its level class, here the shovel counts them itself). The tomb-wraith suppression is left out.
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
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

public class Shovel extends MLWeapon {

	private static final int DIGS_PER_FLOOR = 3;

	private int digDepth = -1;
	private int digsLeft = DIGS_PER_FLOOR;

	{
		image = MLSheet.SHOVEL;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;
		tier = 2;
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 15 + lvl * 3;
	}

	private int digs(){
		if (digDepth != Dungeon.depth){
			digDepth = Dungeon.depth;
			digsLeft = DIGS_PER_FLOOR;
		}
		return digsLeft;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "dig_depth", digDepth );
		bundle.put( "digs_left", digsLeft );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		digDepth = bundle.getInt( "dig_depth" );
		digsLeft = bundle.getInt( "digs_left" );
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		final Char def = defender;
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}
			@Override
			protected boolean act() {
				if (!def.isAlive() && def instanceof Mob && ((Mob) def).EXP > 0 && Random.Float() < 0.2f + 0.03f * buffedLvl()){
					int cell = findCell( def.pos, false );
					if (cell != -1){
						Heap heap = Dungeon.level.drop( Generator.random(), cell );
						heap.setHauntedIfCursed();
						heap.type = Heap.Type.SKELETON;
						heap.sprite.view( heap );
					}
				}
				Actor.remove( this );
				return true;
			}
		} );
		return super.proc( attacker, defender, damage );
	}

	@Override
	protected int baseChargeUse( Hero hero, Char target ){
		return 2;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		if (digs() <= 0){
			GLog.w( Messages.get( this, "fail_to_find_treasure_0" ) );
			return;
		}
		int chestCell = findCell( hero.pos, true );
		if (chestCell == -1){
			GLog.w( Messages.get( this, "no_space" ) );
			return;
		}
		beforeAbilityUsed( hero, null );
		hero.sprite.operate( hero.pos );
		hero.spendAndNext( 1 );
		digsLeft--;
		if (Random.Float() >= (digsLeft + 1) / 4f){
			GLog.w( Messages.get( this, "fail_to_find_treasure_1" ) );
			afterAbilityUsed( hero );
			return;
		}
		boolean golden = Random.Float() < 0.05f;
		Item reward;
		do {
			reward = chestItem();
		} while (golden && !valuable( reward ));
		GLog.p( Messages.get( this, "success_to_find_treasure" ) );
		Heap heap = Dungeon.level.drop( reward, chestCell );
		heap.type = Heap.Type.CHEST; //a lucky dig (golden in the fork) just turns up better loot
		heap.setHauntedIfCursed();
		heap.sprite.view( heap );
		heap.sprite.drop();
		afterAbilityUsed( hero );
	}

	private int findCell( int origin, boolean wholeLevel ) {
		if (canPlace( origin )) return origin;
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = origin + i;
			if (canPlace( cell ) && Actor.findChar( cell ) == null) return cell;
		}
		if (!wholeLevel) return -1;
		int best = -1, bestDist = Integer.MAX_VALUE;
		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			if (canPlace( cell ) && Actor.findChar( cell ) == null){
				int dist = Dungeon.level.distance( origin, cell );
				if (dist < bestDist){
					bestDist = dist;
					best = cell;
				}
			}
		}
		return best;
	}

	private boolean canPlace( int cell ) {
		if (cell < 0 || cell >= Dungeon.level.length() || !Dungeon.level.passable[cell]) return false;
		Heap heap = Dungeon.level.heaps.get( cell );
		return heap == null || heap.type == Heap.Type.HEAP;
	}

	private Item chestItem() {
		Item reward = null;
		while (reward == null){
			switch (Random.Int( 5 )) {
				case 0:  reward = new Gold().random();                       break;
				case 1:  reward = Generator.randomMissile();                 break;
				case 2:  reward = Generator.randomArmor();                   break;
				case 3:  reward = Generator.randomWeapon();                  break;
				default: reward = Generator.random( Generator.Category.RING ); break;
			}
		}
		return reward;
	}

	private boolean valuable( Item item ) {
		return (item instanceof Artifact && Random.Int( 2 ) == 0)
				|| (item.isUpgradable() && Random.Int( 4 - Math.min( 3, item.level() ) ) == 0);
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, levelKnown ? "ability_desc" : "typical_ability_desc", digs() );
	}

	@Override
	public String statsInfo() {
		return Messages.get( this, "stats_desc", 20 + 3 * buffedLvl() );
	}
}

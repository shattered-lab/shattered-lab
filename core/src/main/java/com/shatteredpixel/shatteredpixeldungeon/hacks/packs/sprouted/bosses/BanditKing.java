/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/BanditKing.java, the lair half of it): the shadow bandit, a floating thief twice as fast as
 * the hero. It steals nothing: its hit marks its enemy with the countdown (CountDown) and it runs. A third
 * of them drop loot: the first a master thieves' armband, the rest 100 to 250 gold, and one in ten a berry
 * (the fork's thief loot).
 * Port notes: the fork's bandit below its floor 25 (stealing, blinding, the spork) was the Tengu den's and is
 * not ported. Its thief base is 4.0.2's, without the undead property 4.0.2 gave thieves; slowing works on it
 * (the fork's fixed speed ignored it).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.KeyHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blackberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blueberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Cloudberry;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.watabou.utils.Random;

public class BanditKing extends Thief {

	public static final String ARMBAND = "bandit_armband";

	{
		spriteClass = BossSprites.BanditKing.class;

		HP = HT = 200;
		EXP = 10;
		maxLvl = 25;

		flying = true;
		baseSpeed = 2f;

		lootChance = 0.333f;
		defenseSkill = 20;

		properties.remove( Property.UNDEAD );
	}

	@Override
	public float spawningWeight() {
		return 0f;
	}

	//the fork's thief: 1 to 7
	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 7 );
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 0, 20 );
	}

	//the fork's own lootChance, not 4.0.2's thief drops that grow rarer
	@Override
	public float lootChance() {
		return super.lootChance() / (float) Math.pow( 1 / 3f, Dungeon.LimitedDrops.THEIF_MISC.count );
	}

	@Override
	public Item createLoot() {
		SproutedState s = SproutedState.get();
		if (!s.dropped.contains( ARMBAND ) && Generator.removeArtifact( MasterThievesArmband.class )) {
			s.drop( ARMBAND );
			return new MasterThievesArmband().identify();
		}
		return new Gold( Random.NormalIntRange( 100, 250 ) );
	}

	//the fork's thief also dropped a berry one time in ten (its BERRY category: 8 blackberry, 2 blueberry,
	//2 cloudberry, 1 moonberry; the moonberry comes with sprouted_items)
	@Override
	public void rollToDropLoot() {
		super.rollToDropLoot();
		if (Dungeon.hero() == null || Dungeon.hero().lvl > maxLvl + 2) return;
		if (Random.Float() < 0.1f) {
			Item berry;
			switch (Random.chances( new float[]{8, 2, 2, 1} )) {
				case 0: default: berry = new Blackberry(); break;
				case 1: berry = new Blueberry(); break;
				case 2: berry = new Cloudberry(); break;
				case 3: berry = KeyHooks.later( "items.Moonberry" ); break;
			}
			if (berry != null) Dungeon.level.drop( berry, pos ).sprite.drop();
		}
	}

	@Override
	protected boolean steal( Hero hero ) {
		return false;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (enemy.buff( CountDown.class ) == null) {
			Buff.affect( enemy, CountDown.class );
			state = FLEEING;
		}
		return damage;
	}
}

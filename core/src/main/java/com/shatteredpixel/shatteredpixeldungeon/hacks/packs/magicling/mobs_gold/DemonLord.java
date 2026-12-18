/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * DemonLord: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Random;

//Reaches two cells and hits harder for every status effect (with an icon) on its target
public class DemonLord extends Mob {

	{
		spriteClass = GoldSprites.DemonLordSprite.class;

		HP = HT = 120;
		defenseSkill = 30;

		EXP = 14;
		maxLvl = 29;

		properties.add( Property.DEMONIC );

		loot = Random.oneOf( new PotionOfExperience(), new ScrollOfTransmutation(), new StoneOfEnchantment() );
		lootChance = 0.3f;
	}

	private int buffCnt = 0;

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy )
				|| (Dungeon.level.distance( pos, enemy.pos ) <= 2
				&& new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos);
	}

	private double damageBoost( int count ) {
		return Math.pow( 1.15, count ) - 1;
	}

	@Override
	public String description() {
		return super.description() + "\n\n" + Messages.get( this, "damage_boost", (int) (damageBoost( buffCnt ) * 100) );
	}

	@Override
	public int damageRoll() {
		buffCnt = 0;
		if (enemy != null) {
			for (Buff b : enemy.buffs()) {
				if (b.icon() != BuffIndicator.NONE) buffCnt++;
			}
			if (enemy.buff( Light.class ) != null) buffCnt--;
		}
		buffCnt = Math.max( buffCnt, 0 );
		return (int) (Random.NormalIntRange( 40, 45 ) * (1 + damageBoost( buffCnt )));
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 1, 10 );
	}
}

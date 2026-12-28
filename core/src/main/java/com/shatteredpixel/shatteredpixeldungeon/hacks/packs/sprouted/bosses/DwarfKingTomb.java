/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later),
 * a fork of Shattered Pixel Dungeon 0.2.4c.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew.RedDewdrop;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.DwarfLich;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

public class DwarfKingTomb extends Mob {

	{
		spriteClass = SproutedCourtSprites.Tomb.class;
		HP = HT = 600;
		defenseSkill = 5;
		EXP = 10;
		maxLvl = 30;
		state = PASSIVE;
		loot = RedDewdrop.class;
		lootChance = 0.05f;
		properties.add(Property.INORGANIC);
		properties.add(Property.IMMOVABLE);
	}

	@Override public void beckon(int cell){}
	@Override public boolean add(Buff buff){ return false; }
	@Override public int damageRoll(){ return 0; }
	@Override public int attackSkill(Char target){ return 0; }
	@Override public int drRoll(){ return 18; }

	public boolean kingLives(){
		if (Dungeon.level == null) return false;
		for (Mob mob : Dungeon.level.mobs) if (mob instanceof SproutedKing && mob.isAlive()) return true;
		return false;
	}

	@Override
	public void damage(int damage, Object source){
		if (kingLives()) yell(Messages.get(this, "immortal"));
		else super.damage(damage, source);
	}

	@Override
	public void die(Object cause){
		if (kingLives()) return;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob instanceof DwarfLich || mob instanceof SproutedKing.Undead || mob instanceof Wraith) mob.die(cause);
		}
		for (int i = Party.copies(h -> true); i > 0; i--) Dungeon.level.drop(new KingsCrown(), pos).sprite.drop();
		Dungeon.level.drop(new Gold(Random.Int(4900, 10000)), pos).sprite.drop();
		super.die(cause);
		if (Dungeon.level instanceof SproutedKingLevel) ((SproutedKingLevel) Dungeon.level).complete();
	}
}

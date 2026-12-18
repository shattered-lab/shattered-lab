/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (actors/mobs/minions/Wizard.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Arrays;

//tier 4 support minion: from afar its dark bolts only weaken enemies (no damage); up close it hits.
//Elemental harm (fire, frost, poison, acid, ooze) hurts it less at higher ranks
public class Wizard extends Minion {

	{
		spriteClass = MinionSprites.WizardSprite.class;
		stats.baseDefense = 8;

		properties.add(Property.UNDEAD);
		resistances.add(Grim.class);
	}

	public static final LinkedHashMap<Class<? extends FlavourBuff>, Float> DEBUFFS = new LinkedHashMap<>();
	static {
		DEBUFFS.put(Cripple.class,   4f);
		DEBUFFS.put(Weakness.class,  3f);
		DEBUFFS.put(Blindness.class, 4f);
		DEBUFFS.put(Slow.class,      3f);
		DEBUFFS.put(Vertigo.class,   3f);
		DEBUFFS.put(Amok.class,      2f);
	}

	//the fork's Buff.ELEMENT_RESISTS, the ones that deal damage
	public static final List<Class<?>> ELEMENTS = Arrays.asList(
			Burning.class, Chill.class, Frost.class, Ooze.class, Poison.class, Corrosion.class, FrostBurn.class);

	//per rank: how long a debuff lasts, how much elemental damage it takes, its attack delay
	public static final int[] DEBUFF_TURNS = {8, 5, 2};
	public static final float[] MAGIC_TAKEN = {0.75f, 0.6f, 0.45f};
	public static final float[] DELAY = {1f, 0.66f, 0.5f};

	static int r(int lvl){
		return Math.max(0, Math.min(2, lvl));
	}

	@Override
	protected boolean canAttack(Char enemy){
		return Dungeon.level.adjacent(pos, enemy.pos) || AllyBolt.clearShot(this, enemy);
	}

	@Override
	protected boolean doAttack(Char enemy){
		if (Dungeon.level.adjacent(pos, enemy.pos)){
			return super.doAttack(enemy);
		}
		if (sprite != null && (sprite.visible || enemy.sprite.visible)){
			sprite.zap(enemy.pos);
			return false;
		}
		zap();
		return true;
	}

	private void zap(){
		spend(attackDelay());
		if (enemy == null) return;
		if (hit(this, enemy, true)){
			Class<? extends FlavourBuff> debuff = Random.chances(DEBUFFS);
			if (debuff != null && enemy.isAlive()) Buff.prolong(enemy, debuff, DEBUFF_TURNS[r(lvl())]);
		} else if (enemy.sprite != null){
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
	}

	public void onZapComplete(){
		zap();
		next();
	}

	@Override
	public void damage(int dmg, Object src){
		if (src != null && dmg > 0){
			for (Class<?> c : ELEMENTS){
				if (c.isAssignableFrom(src.getClass())){
					dmg = Math.round(dmg * MAGIC_TAKEN[r(lvl())]);
					break;
				}
			}
		}
		super.damage(dmg, src);
	}

	@Override
	public float attackDelay(){
		return super.attackDelay() * DELAY[r(lvl())];
	}
}

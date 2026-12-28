/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * SpectreRat: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (actors/mobs/SpectreRat.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.Arrays;
import java.util.List;

public class SpectreRat extends AbyssalMob implements Callback {

	private static final float TIME_TO_ZAP = 1f;

	private static final List<Class<? extends FlavourBuff>> ZAP_DEBUFFS = Arrays.asList(
			Blindness.class, Slow.class, Vulnerable.class, Hex.class,
			Weakness.class, Degrade.class, Cripple.class
	);

	{
		spriteClass = AbyssSprites.SpectreRatSprite.class;

		HP = HT = 100;
		defenseSkill = 23;
		viewDistance = Light.DISTANCE;

		EXP = 20;
		maxLvl = 30;

		loot = Generator.Category.POTION;
		lootChance = 0.33f;

		properties.add(Property.DEMONIC);
		properties.add(Property.UNDEAD);
	}

	@Override
	public int attackSkill(Char target) {
		return 36 + abyssLevel();
	}

	@Override
	public int drRoll() {
		int n = 10 + abyssLevel() * 10;
		return super.drRoll() + Random.NormalIntRange(Math.round(0.2f * n), Math.round(0.8f * n));
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack(Char enemy) {
		if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
			sprite.zap(enemy.pos);
			return false;
		} else {
			zap();
			return true;
		}
	}

	public static class DarkBolt {}

	public void zap() {
		spend(TIME_TO_ZAP);
		Invisibility.dispel(this);
		Char enemy = this.enemy;
		if (enemy == null) return;

		if (hit(this, enemy, true)) {
			if (Party.isHero(enemy) && Random.Int(2) == 0) {
				Buff.prolong(enemy, Random.element(ZAP_DEBUFFS), Degrade.DURATION);
				Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
			}

			int dmg = Random.NormalIntRange(19 + abyssLevel() * 6, 25 + abyssLevel() * 9);
			if (buff(TimedShrink.class) != null || enemy.buff(TimedShrink.class) != null) {
				dmg = (int) (dmg * 0.6f);
			}
			enemy.damage(dmg, new DarkBolt());

			if (Party.isHero(enemy) && !enemy.isAlive()) {
				Badges.validateDeathFromEnemyMagic();
				Dungeon.fail(this);
				GLog.n(Messages.get(this, "bolt_kill"));
			}
		} else if (enemy.sprite != null) {
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
	}

	public void onZapComplete() {
		zap();
		next();
	}

	@Override
	public void call() {
		next();
	}

	@Override
	public Item createLoot() {
		AbyssBranch.AbyssDrops drops = AbyssBranch.drops();
		int count = drops != null ? drops.spectreRatDrops : 0;
		if (Random.Int(3) == 0 && Random.Int(10) > count) {
			if (drops != null) drops.spectreRatDrops++;
			return new PotionOfHealing();
		} else {
			Item i = Generator.random(Generator.Category.POTION);
			int healingTried = 0;
			while (i instanceof PotionOfHealing) {
				healingTried++;
				i = Generator.random(Generator.Category.POTION);
			}

			if (healingTried > 0) {
				for (int j = 0; j < Generator.Category.POTION.classes.length; j++) {
					if (Generator.Category.POTION.classes[j] == PotionOfHealing.class) {
						Generator.Category.POTION.probs[j] += healingTried;
					}
				}
			}

			return i;
		}
	}
}

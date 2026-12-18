/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * Harp: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Harp extends PackWeapon {

	{
		image = MeleeSheet.HARP;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.3f;

		tier = 5;
		RCH = 2;    //extra reach
	}

	@Override
	public int max(int lvl) {
		return  4*(tier+1) +    //24 base, down from 30
				lvl*(tier);     //+5 per level, down from +6
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//the harp's resonance strikes everyone else adjacent to the target for a quarter of a damage roll
		resonate(attacker, defender, 4);
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	private int requiemDamage(){
		return augment.damageFactor(Random.NormalIntRange(min(), max())) / 2;
	}

	private int requiemHeal(int level){
		return 2 + level / 2;
	}

	private int requiemSlow(int level){
		return 3 + level / 3;
	}

	//a requiem: every enemy in view takes a resonant hit and is slowed, every ally in view is mended a little
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		java.util.ArrayList<Char> enemies = new java.util.ArrayList<>();
		java.util.ArrayList<Char> allies = new java.util.ArrayList<>();
		for (Char ch : Actor.chars()){
			if (ch == hero || !Dungeon.level.heroFOV[ch.pos] || !ch.isAlive()) continue;
			if (ch.alignment == Char.Alignment.ENEMY && !hero.isCharmedBy(ch)) enemies.add(ch);
			else if (ch.alignment == Char.Alignment.ALLY) allies.add(ch);
		}
		if (enemies.isEmpty() && allies.isEmpty() && hero.HP >= hero.HT){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_no_target"));
			return;
		}
		beforeAbilityUsed(hero, null);
		hero.sprite.operate(hero.pos);
		hero.sprite.emitter().burst(Speck.factory(Speck.NOTE), 8);
		new Flare(6, 22).color(0xCCDDFF, true).show(hero.sprite, 0.9f).angularSpeed = 45;
		SpatialSound.play(Assets.Sounds.CHARMS, hero, 1f, 0.8f);
		SpatialSound.playDelayed(Assets.Sounds.CHARMS, 0.25f, hero, 1f, 1.2f);
		int slow = requiemSlow(buffedLvl());
		for (Char ch : enemies){
			ch.damage(requiemDamage(), this);
			if (ch.sprite != null) ch.sprite.emitter().burst(Speck.factory(Speck.BLUE_LIGHT), 3);
			if (ch.isAlive()){
				Buff.prolong(ch, Slow.class, slow);
			} else {
				onAbilityKill(hero, ch);
			}
		}
		int heal = requiemHeal(buffedLvl());
		allies.add(hero);
		for (Char ch : allies){
			int healed = Math.min(heal, ch.HT - ch.HP);
			if (healed <= 0) continue;
			ch.HP += healed;
			if (ch.sprite != null){
				ch.sprite.emitter().burst(Speck.factory(Speck.HEALING), 3);
				ch.sprite.showStatusWithIcon(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.POSITIVE, Integer.toString(healed), FloatingText.HEALING);
			}
		}
		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		if (levelKnown){
			return Messages.get(this, "ability_desc", augment.damageFactor(min())/2, augment.damageFactor(max())/2, requiemSlow(buffedLvl()), requiemHeal(buffedLvl()));
		} else {
			return Messages.get(this, "typical_ability_desc", min(0)/2, max(0)/2, 3, 2);
		}
	}

	@Override
	public String upgradeAbilityStat(int level){
		return augment.damageFactor(min(level))/2 + "-" + augment.damageFactor(max(level))/2 + ", " + requiemSlow(level) + ", " + requiemHeal(level);
	}
}

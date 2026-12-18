/*
 * Shattered Lab, content pack "Re-ARranged: Samurai".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability: the samurai throws a kunai at an enemy for the damage of his weapon, leaving it vulnerable.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.SamuraiClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.SamuraiSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Kunai;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class KunaiThrow extends ArmorAbility {

	{
		baseChargeUse = 75f;
	}

	@Override
	public String targetingPrompt(){
		return Messages.get(this, "prompt");
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target){
		if (target == null){
			return;
		}
		if (Actor.findChar(target) == hero){
			GLog.w(Messages.get(this, "self_target"));
			return;
		}

		Ballistica b = new Ballistica(hero.pos, target, Ballistica.STOP_SOLID);
		final Char enemy = findChar(b, hero);
		if (enemy == null){
			GLog.w(Messages.get(this, "no_target"));
			return;
		}

		armor.charge -= chargeUse(hero);
		Item.updateQuickslot();

		Callback callback = new Callback(){
			@Override
			public void call(){
				float accMulti = 1f + 0.25f * hero.pointsInTalent(Talent.MYSTICAL_KUNAI);
				hero.attack(enemy, 1f, 0, accMulti);
				if (enemy.isAlive()){
					Buff.affect(enemy, Vulnerable.class, 20f);
					if (hero.hasTalent(Talent.KUNAI_OF_DOOM) && Random.Int(20) < hero.pointsInTalent(Talent.KUNAI_OF_DOOM)){
						Buff.affect(enemy, Doom.class);
					}
					if (hero.hasTalent(Talent.CORROSIVE_KUNAI)){
						if (enemy.properties().contains(Char.Property.BOSS)
								|| enemy.properties().contains(Char.Property.MINIBOSS)){
							Buff.affect(enemy, Corrosion.class).set(3f, 2 * hero.pointsInTalent(Talent.CORROSIVE_KUNAI));
						} else {
							Buff.affect(enemy, Corrosion.class).set(5f, 2 * hero.pointsInTalent(Talent.CORROSIVE_KUNAI));
						}
					}
					if (hero.hasTalent(Talent.MYSTICAL_KUNAI)){
						int dur = 5 + 5 * hero.pointsInTalent(Talent.MYSTICAL_KUNAI);
						Buff.append(hero, TalismanOfForesight.CharAwareness.class, dur).charID = enemy.id();
					}
				}
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
			}
		};

		MissileSprite m = ((MissileSprite) hero.sprite.parent.recycle(MissileSprite.class));
		m.reset(hero.sprite, enemy.pos, new Kunai(), callback);
		m.hardlight(0.6f, 1f, 1f);
		m.alpha(0.8f);

		hero.sprite.zap(enemy.pos);
		hero.busy();
	}

	//the first enemy on the path
	private Char findChar(Ballistica path, Hero hero){
		for (int cell : path.path){
			Char ch = Actor.findChar(cell);
			if (ch != null && ch != hero && ch.alignment != Char.Alignment.ALLY){
				return ch;
			}
			if (Dungeon.level.solid[cell]){
				return null;
			}
		}
		return null;
	}

	@Override
	public int icon(){
		return SamuraiClass.ICONS + SamuraiSheet.ICON_KUNAI;
	}

	@Override
	public Talent[] talents(){
		return new Talent[]{Talent.KUNAI_OF_DOOM, Talent.MYSTICAL_KUNAI, Talent.CORROSIVE_KUNAI, Talent.HEROIC_ENERGY};
	}
}

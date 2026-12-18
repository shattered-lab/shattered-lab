/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability (enroot): roots the chosen enemy for 20 turns. Talents add poison and a spreading regrowth
 * around it, and let the Adventurer target himself for barkskin at double the charge.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Regrowth;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class Root extends ArmorAbility {

	{
		baseChargeUse = 25f;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public void activate( ClassArmor armor, Hero hero, Integer target ) {
		if (target == null){
			return;
		}

		Char ch = Actor.findChar(target);

		if (ch == null){
			GLog.w(Messages.get(this, "no_target"));
			return;
		} else if (ch.alignment != Char.Alignment.ENEMY){
			if (ch == hero && hero.hasTalent(Talent.ROOT_ARMOR)) {
				//root armor: barkskin for twice the charge
				if (armor.charge >= 2*chargeUse( hero ) && hero.belongings.armor() != null) {
					Buff.affect(ch, Barkskin.class).set(Math.round(hero.belongings.armor().DRMax() * 0.125f * hero.pointsInTalent(Talent.ROOT_ARMOR)), 1);
					hero.sprite.operate(ch.pos);
					armor.charge -= 2*chargeUse( hero );
					CellEmitter.get( ch.pos ).burst( LeafParticle.LEVEL_SPECIFIC, 8 );
					Sample.INSTANCE.play( Assets.Sounds.MISS );
				} else {
					GLog.w(Messages.get(this, "no_charge"));
				}
			} else {
				GLog.w(Messages.get(this, "ally_target"));
				return;
			}
		}

		if (ch != hero){
			Buff.prolong(ch, Roots.class, 20f);
			if (hero.hasTalent(Talent.POISONOUS_ROOT)) {
				Buff.affect(ch, Poison.class).set(hero.pointsInTalent(Talent.POISONOUS_ROOT));
			}
			if (hero.hasTalent(Talent.ROOT_SPREAD)) {
				GameScene.add( Blob.seed(ch.pos, 30*hero.pointsInTalent(Talent.ROOT_SPREAD), Regrowth.class));
			}
			CellEmitter.bottom( ch.pos ).start( EarthParticle.FACTORY, 0.05f, 8 );
			hero.sprite.zap(target);
			armor.charge -= chargeUse( hero );
			Sample.INSTANCE.play( Assets.Sounds.PLANT );
		}

		hero.busy();
		armor.updateQuickslot();
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public int icon() {
		return AdventurerClass.ICONS + AdventurerSheet.ICON_ROOT;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.POISONOUS_ROOT, Talent.ROOT_SPREAD, Talent.ROOT_ARMOR, Talent.HEROIC_ENERGY};
	}
}

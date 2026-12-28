/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The knight's shield: carried in the backpack, it gives defense that grows with the hero's level, and it
 * can carry a glyph (a stylus or a curse infusion inscribes it) that works as on armor.
 * Its effects reach the game through KnightClass's hooks (defense, evasion, glyph level, which also gives
 * the glyphs of swiftness, flow, bulk and so on their effect).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class KnightsShield extends Item {

	{
		image = KnightSheet.KNIGHT_SHIELD;
		levelKnown = true;

		bones = false;
		unique = true;
	}

	public Armor.Glyph glyph;
	public boolean curseInfusionBonus = false;

	private static final String GLYPH = "glyph";
	private static final String CURSE_INFUSION_BONUS = "curse_infusion_bonus";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(GLYPH, glyph);
		bundle.put(CURSE_INFUSION_BONUS, curseInfusionBonus);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		glyph = (Armor.Glyph) bundle.get(GLYPH);
		curseInfusionBonus = bundle.getBoolean(CURSE_INFUSION_BONUS);
	}

	@Override
	public ItemSprite.Glowing glowing(){
		return glyph != null ? glyph.glowing() : null;
	}

	@Override
	public String name(){
		return glyph != null ? glyph.name(super.name()) : super.name();
	}

	@Override
	public String info(){
		String info = desc();
		if (Dungeon.hero() != null){
			info += "\n\n" + Messages.get(this, "stats_desc", this.defenseFactor());
		}
		if (glyph != null){
			info += "\n\n" + Messages.capitalize(Messages.get(Armor.class, "inscribed", glyph.name()));
			info += " " + glyph.desc();
		}
		return info;
	}

	//a hit on the owner goes through the glyph as it would through armor
	public int proc(Char attacker, Char defender, int damage){
		if (glyph != null && defender.buff(MagicImmune.class) == null){
			Armor armor = new Armor(0);
			armor.level(this.level());
			damage = glyph.proc(armor, attacker, defender, damage);
		}
		return damage;
	}

	public boolean hasGlyph(Class<? extends Armor.Glyph> type, Char owner){
		return glyph != null && glyph.getClass() == type && owner.buff(MagicImmune.class) == null;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public int level(){
		Hero holder = Party.holder(this);
		int level = holder == null ? 0 : holder.lvl / 5;
		if (curseInfusionBonus) level += 1 + level / 6;
		return level;
	}

	@Override
	public int buffedLvl(){
		//level isn't affected by buffs/debuffs
		return level();
	}

	public int defenseFactor(){
		int additionalArmor = 1 + buffedLvl();
		Hero holder = Party.holder(this);
		if (holder != null && holder.hasTalent(Talent.HARD_SHIELD)){
			additionalArmor += 2 * holder.pointsInTalent(Talent.HARD_SHIELD);
		}
		return additionalArmor;
	}

	//these are not used to process specific glyph effects, so magic immune doesn't affect them
	public boolean hasGoodGlyph(){
		return glyph != null && !glyph.curse();
	}

	//a stylus is used on the shield (hook in Stylus)
	public void stylus(Stylus stylus){
		inscribe(false);

		stylus.detach(curUser.belongings.backpack);
		Catalog.countUse(Stylus.class);

		GLog.w(Messages.get(Stylus.class, "inscribed"));

		curUser.sprite.operate(curUser.pos);
		curUser.sprite.centerEmitter().start(PurpleParticle.BURST, 0.05f, 10);
		Enchanting.show(curUser, this);
		Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.BURNING);

		curUser.spend(2f); //the stylus's own inscribing time
		curUser.busy();
	}

	@SuppressWarnings("unchecked")
	public void inscribe(boolean isCurse){
		if (isCurse){
			if (this.glyph != null){
				//if we are freshly applying curse infusion, don't replace an existing curse
				if (this.hasGoodGlyph() || this.curseInfusionBonus){
					this.glyph = Armor.Glyph.randomCurse(this.glyph.getClass());
				}
			} else {
				this.glyph = Armor.Glyph.randomCurse();
			}
			this.curseInfusionBonus = true;
		} else {
			Class<? extends Armor.Glyph> oldGlyphClass = this.glyph != null ? this.glyph.getClass() : null;
			this.glyph = oldGlyphClass == null ? Armor.Glyph.random() : Armor.Glyph.random(oldGlyphClass);
			this.curseInfusionBonus = false;
		}
		updateQuickslot();
	}
}

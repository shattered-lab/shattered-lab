/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.noosa.Image;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.BossFace;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.IronFan;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.KitsuneArmor;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.KitsuneHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.OfferingCoin;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.RealShape;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.Shifted;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.Tail;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.ThatsHer;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.TuftOfFur;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.Untouched;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import java.util.ArrayList;
import java.util.Collections;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite;

public class KitsuneClass extends PackClass {

	private final ContentPack pack;

	public KitsuneClass(ContentPack pack) {
		this.pack = pack;
	}

	@Override
	public HeroClass cls() {
		return HeroClass.KITSUNE;
	}

	@Override
	public ContentPack pack() {
		return pack;
	}

	@Override
	public int iconBase() {
		return CramSheet.KITSUNE;
	}

	@Override
	public String spritesheet() {
		return Kitsune.SPRITES;
	}

	@Override
	public String splashArt() {
		return Kitsune.SPLASH;
	}

	@Override
	public String avatar() {
		return Kitsune.AVATAR;
	}

	@Override
	public String talentIcons() {
		return CramSheet.TALENT_ICONS;
	}

	@Override
	public String heroIcons() {
		return CramSheet.HERO_ICONS;
	}

	@Override
	public void initHero(Hero hero) {
		(hero.belongings.weapon = new IronFan()).identify();

		Tail tail = Tail.forNewHero();
		tail.identify().collect();

		OfferingCoin coins = new OfferingCoin();
		coins.identify().collect();

		Dungeon.hero().quickslot.setSlot(0, tail);
		Dungeon.hero().quickslot.setSlot(1, coins);

		new PotionOfLevitation().identify();
		new ScrollOfTransmutation().identify();
	}

	@Override
	public ArmorAbility[] armorAbilities() {
		return new ArmorAbility[]{new BossFace(), new ThatsHer(), new RealShape()};
	}

	@Override
	public ClassArmor classArmor() {
		return new KitsuneArmor();
	}

	@Override
	public RemainsItem remains() {
		return new TuftOfFur();
	}

	@Override
	public void classTalents(int tier, ArrayList<Talent> out) {
		switch (tier) {
			case 1:
				Collections.addAll(out, Talent.OFFERING, Talent.FOX_NOSE, Talent.SURPRISE, Talent.FLUFFY);
				break;
			case 2:
				Collections.addAll(out, Talent.SNACK, Talent.SHED_SKIN, Talent.NEW_LOOK, Talent.FAMILIAR_SMELL, Talent.OLD_PRAYERS);
				break;
			case 3:
				Collections.addAll(out, Talent.LONG_TAIL, Talent.TAIL_SLAP);
				break;
		}
	}

	@Override
	public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out) {
		if (sub == HeroSubClass.CHIMERA) {
			Collections.addAll(out, Talent.EWW, Talent.NOTHING_TO_WASTE, Talent.EXTRA_PADDING);
		} else if (sub == HeroSubClass.TRUE_FOX) {
			Collections.addAll(out, Talent.SHOWING_OFF, Talent.DONT_TOUCH, Talent.MISSED_ME);
		}
	}

	@Override
	public int heroicEnergyIcon() {
		return CramSheet.KITSUNE + 53;
	}

	@Override
	public Image icon() {
		return new ItemSprite(CramSheet.KITSUNE_TAIL);
	}

	@Override
	public Image tabIcon() {
		return new ItemSprite(CramSheet.IRON_FAN, null);
	}

	@Override
	public Image[] infoIcons() {
		return new Image[]{new ItemSprite(CramSheet.KITSUNE_TAIL),
				new RatSprite(),
				new ItemSprite(CramSheet.IRON_FAN),
				new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
	}

	//the cheat hero editor: her tail comes and goes with her
	@Override
	public void onClassSet(Hero hero, boolean gained) {
		if (gained) {
			if (hero.belongings.getItem(Tail.class) == null) Tail.forNewHero().collect(hero.belongings.backpack);
		} else {
			Buff.detach(hero, Shifted.class);
			Buff.detach(hero, Untouched.class);
			Buff.detach(hero, BossFace.Boss.class);
			Buff.detach(hero, RealShape.Goddess.class);
			Tail tail = hero.belongings.getItem(Tail.class);
			if (tail != null) tail.detachAll(hero.belongings.backpack);
		}
	}

	//---------------- hooks ----------------

	@Override
	public int attackProc(Hero hero, Char enemy, int dmg) {
		return KitsuneHooks.is(hero) ? dmg + KitsuneHooks.hitBonus(hero) : dmg;
	}

	@Override
	public int drRoll(Hero hero, int dr) {
		return KitsuneHooks.is(hero) ? dr + KitsuneHooks.armor(hero) : dr;
	}

	@Override
	public float stealth(Hero hero, float stealth) {
		return stealth + KitsuneHooks.stealth(hero);
	}

	@Override
	public float speed(Hero hero, float speed) {
		return speed * KitsuneHooks.speed(hero);
	}

	@Override
	public float lootFactor(Hero hero, Mob mob) {
		return KitsuneHooks.loot(hero);
	}

	@Override
	public void onTalentUpgraded(Hero hero, Talent talent) {
		KitsuneHooks.learned(hero, talent);
	}

	@Override
	public boolean quickMeal(Hero hero) {
		return hero.hasTalent(Talent.SNACK);
	}

	@Override
	public void onFoodEaten(Hero hero, float foodVal, Item food) {
		KitsuneHooks.ate(hero);
	}

	@Override
	public void onScrollUsed(Hero hero, float factor) {
		KitsuneHooks.read(hero);
	}
}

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
import com.watabou.noosa.Image;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.BallBuff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.BallCurse;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.BurstBall;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.CursedBall;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.Dodgeball;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.KagomeKagome;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.Kanabo;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.OniArmor;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.OniHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.StrawDoll;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import java.util.ArrayList;
import java.util.Collections;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class OniClass extends PackClass {

	private final ContentPack pack;

	public OniClass(ContentPack pack) {
		this.pack = pack;
	}

	@Override
	public HeroClass cls() {
		return HeroClass.ONI;
	}

	@Override
	public ContentPack pack() {
		return pack;
	}

	@Override
	public int iconBase() {
		return CramSheet.ONI;
	}

	@Override
	public String spritesheet() {
		return Oni.SPRITES;
	}

	@Override
	public String splashArt() {
		return Oni.SPLASH;
	}

	@Override
	public String avatar() {
		return Oni.AVATAR;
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
		(hero.belongings.weapon = new Kanabo()).identify();

		CursedBall ball = CursedBall.forNewHero();
		ball.identify().collect();
		Buff.affect(hero, BallBuff.class);

		Dungeon.hero().quickslot.setSlot(0, ball);

		new PotionOfHaste().identify();
		new ScrollOfTerror().identify();
	}

	@Override
	public ArmorAbility[] armorAbilities() {
		return new ArmorAbility[]{new Dodgeball(), new KagomeKagome(), new StrawDoll()};
	}

	@Override
	public ClassArmor classArmor() {
		return new OniArmor();
	}

	@Override
	public RemainsItem remains() {
		return new BurstBall();
	}

	@Override
	public void classTalents(int tier, ArrayList<Talent> out) {
		switch (tier) {
			case 1:
				Collections.addAll(out, Talent.COMFORT_FOOD, Talent.TAKES_ONE_TO_KNOW_ONE, Talent.KICK_THEM, Talent.CATCH);
				break;
			case 2:
				Collections.addAll(out, Talent.QUICK_BITE, Talent.CLINGY, Talent.MISREAD, Talent.WANNA_PLAY, Talent.WATCH_YOUR_STEP);
				break;
			case 3:
				Collections.addAll(out, Talent.HIDE_AND_SEEK, Talent.GRUDGE);
				break;
		}
	}

	@Override
	public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out) {
		if (sub == HeroSubClass.KEEPER) {
			Collections.addAll(out, Talent.MINE, Talent.SHARE_THE_MISERY, Talent.SMUG);
		} else if (sub == HeroSubClass.SPREADER) {
			Collections.addAll(out, Talent.HOT_POTATO, Talent.BUTTERFINGERS, Talent.PILE_UP);
		}
	}

	@Override
	public int heroicEnergyIcon() {
		return CramSheet.ONI + 26;
	}

	@Override
	public Image icon() {
		return new ItemSprite(CramSheet.CURSED_BALL);
	}

	@Override
	public Image tabIcon() {
		return new ItemSprite(CramSheet.KANABO, null);
	}

	@Override
	public Image[] infoIcons() {
		return new Image[]{new ItemSprite(CramSheet.CURSED_BALL),
				BallCurse.FIRE.plainIcon(),
				new ItemSprite(CramSheet.KANABO),
				new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
	}

	//the cheat hero editor: her ball comes and goes with her
	@Override
	public void onClassSet(Hero hero, boolean gained) {
		if (gained) {
			Buff.affect(hero, BallBuff.class);
			if (hero.belongings.getItem(CursedBall.class) == null) CursedBall.forNewHero().collect(hero.belongings.backpack);
		} else {
			Buff.detach(hero, BallBuff.class);
			CursedBall ball = hero.belongings.getItem(CursedBall.class);
			if (ball != null) ball.detachAll(hero.belongings.backpack);
		}
	}

	//---------------- hooks ----------------

	@Override
	public int attackProc(Hero hero, Char enemy, int dmg) {
		return OniHooks.is(hero) ? dmg + OniHooks.hitBonus(hero, enemy) : dmg;
	}

	@Override
	public void onTalentUpgraded(Hero hero, Talent talent) {
		if (talent == Talent.TAKES_ONE_TO_KNOW_ONE) OniHooks.arrived(hero);
	}

	@Override
	public boolean quickMeal(Hero hero) {
		return hero.hasTalent(Talent.QUICK_BITE);
	}

	@Override
	public void onFoodEaten(Hero hero, float foodVal, Item food) {
		OniHooks.ate(hero);
	}

	@Override
	public void onScrollUsed(Hero hero, float factor) {
		OniHooks.read(hero);
	}

	@Override
	public void onItemEquipped(Hero hero, Item item) {
		OniHooks.equipped(hero, item);
	}
}

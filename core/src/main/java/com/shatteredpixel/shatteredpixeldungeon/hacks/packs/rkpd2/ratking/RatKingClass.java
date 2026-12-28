/*
 * Shattered Lab, content pack "RKPD2: Rat King".
 * Ported from Rat King Pixel Dungeon (rkpd2) by Zrp200 (GPLv3), based on Shattered Pixel Dungeon by Evan
 * Debenham, itself based on Pixel Dungeon by Watabou. Hero sprite by Zrp200 after Evan's Rat King; splash art
 * by Prolich Art, as credited by rkpd2.
 *
 * The Rat King (HeroClass.RAT_KING): the kit of the first four classes, merged talents that stand for theirs
 * (RatKingTalents), and one subclass, the King, with all eight of their subclasses' mechanics (RatKing.isSub).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;

import java.util.ArrayList;
import java.util.Collections;

public class RatKingClass extends PackClass {

	//first icon number of the Rat King's icon sheets
	public static final int ICONS = 2000;

	private final ContentPack pack;

	public RatKingClass(ContentPack pack){
		this.pack = pack;
	}

	@Override
	public HeroClass cls(){
		return HeroClass.RAT_KING;
	}

	@Override
	public ContentPack pack(){
		return pack;
	}

	@Override
	public int iconBase(){
		return ICONS;
	}

	//rkpd2's HeroClass.initRatKing: the Warrior's seal on his armor, the Mage's staff, the Rogue's cloak and
	//the Huntress's bow
	@Override
	public void initHero(Hero hero){
		if (new PotionBandolier().collect()) Dungeon.LimitedDrops.POTION_BANDOLIER.drop();
		if (new ScrollHolder().collect()) Dungeon.LimitedDrops.SCROLL_HOLDER.drop();
		if (new MagicalHolster().collect()) Dungeon.LimitedDrops.MAGICAL_HOLSTER.drop();

		if (hero.belongings.armor != null){
			hero.belongings.armor.affixSeal(new BrokenSeal());
			Catalog.setSeen(BrokenSeal.class); //as it's not added to the inventory
		}

		MagesStaff staff = new MagesStaff(new WandOfMagicMissile());
		(hero.belongings.weapon = staff).identify();
		hero.belongings.weapon.activate(hero);

		CloakOfShadows cloak = new CloakOfShadows();
		(hero.belongings.artifact = cloak).identify();
		hero.belongings.artifact.activate(hero);

		SpiritBow bow = new SpiritBow();
		bow.identify().collect();

		Dungeon.hero().quickslot.setSlot(0, bow);
		Dungeon.hero().quickslot.setSlot(1, cloak);
		Dungeon.hero().quickslot.setSlot(2, staff);
	}

	//Ratmogrify, Wrath and Omni-Ability, in rkpd2's order
	@Override
	public ArmorAbility[] armorAbilities(){
		return new ArmorAbility[]{new Ratmogrify(), new Wrath(), new OmniAbility()};
	}

	@Override
	public ClassArmor classArmor(){
		return new RatKingArmor();
	}

	@Override
	public void classTalents(int tier, ArrayList<Talent> out){
		switch (tier){
			case 1:
				Collections.addAll(out, Talent.ROYAL_PRIVILEGE, Talent.ROYAL_INTUITION, Talent.KINGS_WISDOM, Talent.NOBLE_CAUSE);
				break;
			case 2:
				Collections.addAll(out, Talent.ROYAL_MEAL, Talent.RESTORATION, Talent.POWER_WITHIN, Talent.KINGS_VISION, Talent.PURSUIT);
				break;
			default:
				//no tier 3 class talents: the Rat King's are the King's
				break;
		}
	}

	@Override
	public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out){
		if (sub == HeroSubClass.KING){
			Collections.addAll(out, Talent.RK_BERSERKER, Talent.RK_GLADIATOR, Talent.RK_BATTLEMAGE, Talent.RK_WARLOCK,
					Talent.RK_ASSASSIN, Talent.RK_FREERUNNER, Talent.RK_SNIPER, Talent.RK_WARDEN);
		}
	}

	@Override
	public int heroicEnergyIcon(){
		return ICONS + RatKingSheet.TALENT_HEROIC_ENERGY;
	}

	//---------------- looks ----------------

	@Override
	public String spritesheet(){
		return RatKingSheet.HERO;
	}

	@Override
	public boolean ownFrames(){
		return true;
	}

	//rkpd2's RatKingHeroSprite: one row of 16x17 frames, the same in every armor
	@Override
	public MovieClip.Animation[] heroAnimations(int tier){
		TextureFilm film = new TextureFilm(TextureCache.get(RatKingSheet.HERO), RatKingSheet.FRAME_W, RatKingSheet.FRAME_H);

		MovieClip.Animation idle = new MovieClip.Animation(2, true);
		idle.frames(film, 0, 0, 0, 1);

		MovieClip.Animation run = new MovieClip.Animation(20, true);
		run.frames(film, 6, 7, 8, 9, 10);

		MovieClip.Animation die = new MovieClip.Animation(10, false);
		die.frames(film, 11, 12, 13, 14);

		MovieClip.Animation attack = new MovieClip.Animation(15, false);
		attack.frames(film, 2, 3, 4, 5, 0);

		MovieClip.Animation zap = attack.clone();

		MovieClip.Animation operate = new MovieClip.Animation(8, false);
		operate.frames(film, 2, 6, 2, 6);

		MovieClip.Animation fly = new MovieClip.Animation(1, true);
		fly.frames(film, 0);

		MovieClip.Animation read = operate.clone();

		return new MovieClip.Animation[]{idle, run, die, attack, zap, operate, fly, read};
	}

	@Override
	public Image heroStill(int tier){
		return new Image(RatKingSheet.HERO, 0, 0, RatKingSheet.FRAME_W, RatKingSheet.FRAME_H);
	}

	@Override
	public String splashArt(){
		return RatKingSheet.SPLASH;
	}

	@Override
	public String avatar(){
		return RatKingSheet.AVATAR;
	}

	@Override
	public String talentIcons(){
		return RatKingSheet.TALENT_ICONS;
	}

	@Override
	public String heroIcons(){
		return RatKingSheet.HERO_ICONS;
	}

	@Override
	public Image icon(){
		return new ItemSprite(RatKingSheet.ARMOR_RAT_KING);
	}

	//one per paragraph of rat_king_desc: the crown, the seal, the staff, the cloak, the bow, the talents
	@Override
	public Image[] infoIcons(){
		return new Image[]{new ItemSprite(RatKingSheet.ARMOR_RAT_KING),
				new ItemSprite(ItemSpriteSheet.SEAL),
				new ItemSprite(ItemSpriteSheet.MAGES_STAFF),
				new ItemSprite(ItemSpriteSheet.ARTIFACT_CLOAK),
				new ItemSprite(ItemSpriteSheet.SPIRIT_BOW),
				new com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon(Talent.ROYAL_PRIVILEGE)};
	}

	@Override
	public void onClassSet(Hero hero, boolean gained){
		if (!gained) RatKingActions.drop(null);
	}

	//---------------- hooks ----------------

	//the game's own effects of a talent the merged talent stands for, e.g. identifying worn armor at 2 points
	@Override
	public void onTalentUpgraded(Hero hero, Talent talent){
		if (talent == Talent.ROYAL_INTUITION && hero.pointsInTalent(talent) == 2){
			for (com.shatteredpixel.shatteredpixeldungeon.items.Item item : hero.belongings){
				if (item.isEquipped(hero) && !item.isIdentified()) Talent.onItemEquipped(hero, item);
			}
		}
		for (Talent t : RatKingTalents.standsFor(talent)){
			Talent.onTalentUpgraded(hero, t);
		}
	}

	@Override
	public int attackProc(Hero hero, Char enemy, int dmg){
		return Wrath.onBladeAttackProc(hero, enemy, dmg);
	}
}

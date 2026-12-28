/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Medic (HeroClass.MEDIC): her kit, talents and looks, and the class's game hooks. The rest of the
 * fork's code in the game's own classes is in MedicHooks.
 *
 * Her kit: a scalpel (pack warped_melee), the gamma ray gun, and the first aid kit artifact (pack
 * rearranged_extras). Her pills come from the pack rearranged_books.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.artifacts.MedicKit;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.abilities.AngelWing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.abilities.GammaRayEmmit;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.abilities.HealingGenerator;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs.Command;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs.FirstAidBuff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.MeleeSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.Scalpel;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

public class MedicClass extends PackClass {

	//first icon number of the Medic's icon sheets
	public static final int ICONS = 7000;

	private final ContentPack pack;

	public MedicClass( ContentPack pack ){
		this.pack = pack;
	}

	@Override
	public HeroClass cls(){
		return HeroClass.MEDIC;
	}

	@Override
	public ContentPack pack(){
		return pack;
	}

	@Override
	public int iconBase(){
		return ICONS;
	}

	@Override
	public void initHero( Hero hero ){
		Scalpel scalpel = new Scalpel();
		(hero.belongings.weapon = scalpel).identify();
		hero.belongings.weapon.activate(hero);

		GammaRayGun gammaRayGun = new GammaRayGun();
		gammaRayGun.collect();
		Dungeon.hero().quickslot.setSlot(0, gammaRayGun);

		MedicKit kit = new MedicKit();
		(hero.belongings.artifact = kit).identify();
		hero.belongings.artifact.activate( hero );
		Dungeon.hero().quickslot.setSlot(1, kit);

		new ScrollOfMirrorImage().identify();
		new PotionOfHealing().identify();
	}

	@Override
	public ArmorAbility[] armorAbilities(){
		return new ArmorAbility[]{new HealingGenerator(), new AngelWing(), new GammaRayEmmit()};
	}

	@Override
	public ClassArmor classArmor(){
		return new MedicArmor();
	}

	@Override
	public RemainsItem remains(){
		return new ShatteredPillbox();
	}

	@Override
	public void classTalents( int tier, ArrayList<Talent> out ){
		switch (tier){
			case 1:
				Collections.addAll(out, Talent.SCAR_ATTACK, Talent.DOCTORS_INTUITION, Talent.FINISH_ATTACK,
						Talent.FIRST_AID_TREAT, Talent.BREAKTHROUGH);
				break;
			case 2:
				Collections.addAll(out, Talent.HEALING_MEAL, Talent.RECYCLING, Talent.HIGH_POWER,
						Talent.RADIATION, Talent.STRONG_HEALPOWER, Talent.DIET);
				break;
			case 3:
				Collections.addAll(out, Talent.STRONG_NEXUS, Talent.TARGET_SET);
				break;
		}
	}

	@Override
	public void subclassTalents( HeroSubClass sub, ArrayList<Talent> out ){
		switch (sub){
			case SAVIOR:
				Collections.addAll(out, Talent.RECRUIT, Talent.DELAYED_HEALING, Talent.APPEASE,
						Talent.ADRENALINE, Talent.STIMPACK, Talent.MEDICAL_RAY);
				break;
			case THERAPIST:
				Collections.addAll(out, Talent.OINTMENT, Talent.COMPRESS_BANDAGE, Talent.ANTIBIOTICS,
						Talent.QUICK_PREPARE, Talent.SPLINT, Talent.DEFIBRILLATOR);
				break;
			case MEDICALOFFICER:
				Collections.addAll(out, Talent.MOVE_CMD, Talent.STIMPACK_CMD, Talent.ENGINEER_CMD,
						Talent.PROMOTE_CMD, Talent.EXPLOSION_CMD, Talent.CAS_CMD);
				break;
			default:
				break;
		}
	}

	@Override
	public int heroicEnergyIcon(){
		return ICONS + MedicSheet.TALENT_HEROIC_ENERGY;
	}

	@Override
	public String spritesheet(){
		return MedicSheet.HERO;
	}

	@Override
	public String splashArt(){
		return MedicSheet.SPLASH;
	}

	@Override
	public String avatar(){
		return MedicSheet.AVATAR;
	}

	@Override
	public String talentIcons(){
		return MedicSheet.TALENT_ICONS;
	}

	@Override
	public String heroIcons(){
		return MedicSheet.HERO_ICONS;
	}

	@Override
	public Image icon(){
		return new ItemSprite(MedicSheet.GAMMA_RAY_GUN);
	}

	@Override
	public Image tabIcon(){
		return new ItemSprite(MedicSheet.GAMMA_RAY_GUN, null);
	}

	//the fork's: the gun, buffs, a pill, the scalpel and a scroll (for the five paragraphs of her description)
	@Override
	public Image[] infoIcons(){
		return new Image[]{new ItemSprite(MedicSheet.GAMMA_RAY_GUN),
				Icons.BUFFS.get(),
				new ItemSprite(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.BooksSheet.PILL_AWAKENING),
				new ItemSprite(MeleeSheet.SCALPEL),
				new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
	}

	@Override
	public void onClassSet( Hero hero, boolean gained ){
		if (!gained){
			Buff.detach(hero, FirstAidBuff.class);
			Buff.detach(hero, FirstAidBuff.FirstAidBuffCooldown.class);
			Buff.detach(hero, Command.class);
		}
	}

	//---------------- hooks ----------------

	//the Medical Officer gets her command authority once she has the subclass (the fork's Tengu's mask)
	@Override
	public void act( Hero hero ){
		if (hero.subClass == HeroSubClass.MEDICALOFFICER && hero.buff(Command.class) == null){
			Buff.affect(hero, Command.class);
		}
	}

	//the fork's Talent.onAttackProc for the Medic's talents, and the regenerator
	@Override
	public int attackProc( Hero hero, Char enemy, int damage ){
		if (hero.hasTalent(Talent.SCAR_ATTACK)) {
			//the fork counts every buff of the enemy, not only its debuffs
			int debuffs = enemy.buffs().size();
			if (debuffs > 0) {
				damage += debuffs * Random.NormalIntRange(1, hero.pointsInTalent(Talent.SCAR_ATTACK));
			}
		}

		if (hero.hasTalent(Talent.FINISH_ATTACK) && enemy.HP <= enemy.HT*0.25f) {
			damage += 1 + hero.pointsInTalent(Talent.FINISH_ATTACK);
			Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
		}

		if (hero.hasTalent(Talent.STRONG_NEXUS)) {
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (mob.alignment == Char.Alignment.ALLY && Dungeon.level.heroFOV[mob.pos]) {
					int healAmt = 3 * hero.pointsInTalent(Talent.STRONG_NEXUS) - Dungeon.level.distance(hero.pos, mob.pos) + 1;
					if (healAmt > 0) {
						MedicHooks.heal(mob, healAmt);
					}
				}
			}
		}

		if (hero.hasTalent(Talent.TARGET_SET) && hero.belongings.attackingWeapon() instanceof MissileWeapon) {
			int duration = hero.pointsInTalent(Talent.TARGET_SET);
			if (enemy.alignment != Char.Alignment.ENEMY) duration *= 5;
			Buff.prolong(enemy, StoneOfAggression.Aggression.class, duration);
		}

		HealingGenerator.RegenBuff regenBuff = hero.buff(HealingGenerator.RegenBuff.class);
		if (regenBuff != null) {
			regenBuff.attackProc();
		}

		return damage;
	}

	//talent healing meal: eating takes 1 turn
	@Override
	public boolean quickMeal( Hero hero ){
		return hero.hasTalent(Talent.HEALING_MEAL);
	}

	//talent healing meal: eating cures debuffs, or heals 3 at +2 if there are none
	@Override
	public void onFoodEaten( Hero hero, float foodVal, Item food ){
		if (hero.hasTalent(Talent.HEALING_MEAL)) {
			boolean debuffed = false;
			for (Buff b : hero.buffs()) {
				if (MedicHooks.isDebuff(b)) {
					debuffed = true;
					break;
				}
			}
			if (debuffed) {
				PotionOfCleansing.cleanse(hero);
			} else if (hero.pointsInTalent(Talent.HEALING_MEAL) > 1) {
				MedicHooks.heal(hero, 3);
			}
		}
	}

	//talent doctor's intuition: identifies 3/5 random potions when taken
	@Override
	public void onTalentUpgraded( Hero hero, Talent talent ){
		if (talent == Talent.DOCTORS_INTUITION) {
			WndDoctorsIntuition.identifyPotions(1 + 2*hero.pointsInTalent(talent));
		}
	}
}

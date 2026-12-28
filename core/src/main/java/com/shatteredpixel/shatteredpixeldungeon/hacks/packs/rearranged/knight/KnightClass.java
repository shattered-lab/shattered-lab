/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Knight (HeroClass.KNIGHT): his kit, talents and looks, and the game hooks of his shield, talents,
 * subclasses (Death Knight, Horseman, Crusader) and armor abilities (the fork's code in Hero, Char, Mob,
 * Armor and Talent).
 *
 * Shield: the knight's shield sits in the backpack and adds 0 to (1 + level/5) points of damage reduction,
 * more with the hard shield talent; a glyph on it works as on armor (see KnightsShield).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.abilities.HolyShield;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.abilities.StimPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight.abilities.UnstableAnkh;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.Saber;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.MeleeSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfArcana;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

public class KnightClass extends PackClass {

	//first icon number of the knight's icon sheets
	public static final int ICONS = 3000;

	private final ContentPack pack;

	public KnightClass(ContentPack pack){
		this.pack = pack;
	}

	@Override
	public HeroClass cls(){
		return HeroClass.KNIGHT;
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
	public void initHero(Hero hero){
		Saber saber = new Saber();
		(hero.belongings.weapon = saber).identify();
		hero.belongings.weapon.activate(hero);

		KnightsShield shield = new KnightsShield();
		shield.collect();

		ThrowingStone stones = new ThrowingStone();
		stones.identify().collect();
		Dungeon.hero().quickslot.setSlot(0, stones);

		new ScrollOfRemoveCurse().identify();
		new PotionOfParalyticGas().identify();
	}

	@Override
	public ArmorAbility[] armorAbilities(){
		return new ArmorAbility[]{new HolyShield(), new StimPack(), new UnstableAnkh()};
	}

	@Override
	public ClassArmor classArmor(){
		return new KnightArmor();
	}

	@Override
	public RemainsItem remains(){
		return new BrokenShield();
	}

	@Override
	public void classTalents(int tier, ArrayList<Talent> out){
		switch (tier){
			case 1:
				Collections.addAll(out, Talent.TOUGH_MEAL, Talent.KNIGHTS_INTUITION, Talent.KINETIC_BATTLE,
						Talent.HARD_SHIELD, Talent.WAR_CRY);
				break;
			case 2:
				Collections.addAll(out, Talent.IMPREGNABLE_MEAL, Talent.SMITHING_SPELL, Talent.ARMOR_ADAPTION,
						Talent.CHIVALRY, Talent.PROTECTION, Talent.FLAG_OF_CONQUEST);
				break;
			case 3:
				Collections.addAll(out, Talent.CRAFTMANS_SKILLS, Talent.TACKLE);
				break;
		}
	}

	@Override
	public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out){
		switch (sub){
			case DEATHKNIGHT:
				Collections.addAll(out, Talent.ARMY_OF_DEATH, Talent.DEATHS_CHILL, Talent.OVERCOME,
						Talent.RESENTMENT, Talent.UNDEAD, Talent.DEATHS_FEAR);
				break;
			case HORSEMAN:
				Collections.addAll(out, Talent.SHOCKWAVE, Talent.ARMORED_HORSE, Talent.DASH_ENHANCE,
						Talent.BUFFER, Talent.PARKOUR, Talent.PILOTING);
				break;
			case CRUSADER:
				Collections.addAll(out, Talent.HOLY_SHIELD, Talent.PRAY_FOR_DEAD, Talent.GODS_JUDGEMENT,
						Talent.CLEANSING_PRAY, Talent.PUNISHMENT, Talent.ANTI_DEMON);
				break;
			default:
				break;
		}
	}

	@Override
	public int heroicEnergyIcon(){
		return ICONS + KnightSheet.TALENT_HEROIC_ENERGY;
	}

	@Override
	public String spritesheet(){
		return KnightSheet.HERO;
	}

	@Override
	public String splashArt(){
		return KnightSheet.SPLASH;
	}

	@Override
	public String avatar(){
		return KnightSheet.AVATAR;
	}

	@Override
	public String talentIcons(){
		return KnightSheet.TALENT_ICONS;
	}

	@Override
	public String heroIcons(){
		return KnightSheet.HERO_ICONS;
	}

	@Override
	public Image icon(){
		return new ItemSprite(KnightSheet.KNIGHT_SHIELD);
	}

	@Override
	public Image tabIcon(){
		return new ItemSprite(KnightSheet.KNIGHT_SHIELD, null);
	}

	@Override
	public Image[] infoIcons(){
		return new Image[]{new ItemSprite(KnightSheet.KNIGHT_SHIELD),
				new ItemSprite(MeleeSheet.SABER),
				new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
	}

	@Override
	public void onClassSet(Hero hero, boolean gained){
		if (!gained){
			Class[] mine = {HorseRiding.class, HorseRiding.RidingCooldown.class, KnightBuffs.HorseGranted.class, Pray.class,
					Pray.Praying.class, Pray.Punishment.class, SoulCollect.class, Undead.class, KnightBuffs.ArmorEmpower.class,
					KnightBuffs.KineticBattle.class, KnightBuffs.ArmorEnhance.class, KnightBuffs.WeaponEnhance.class,
					BrokenShield.DRBuff.class};
			for (Class c : mine) Buff.detach(hero, c);
			ActionIndicator.clearAction();
		}
	}

	//---------------- helpers ----------------

	//the fork's Char.heal: heals up to full health with a floating number; shouldAlive false also works at 0 HP
	public static void heal(Char ch, int amount, boolean shouldAlive){
		amount = Math.min(amount, ch.HT - ch.HP);
		if (amount > 0 && (!shouldAlive || ch.isAlive())){
			ch.HP += amount;
			if (ch.sprite != null){
				ch.sprite.emitter().start(Speck.factory(Speck.HEALING), 0.4f, 1);
				ch.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(amount), FloatingText.HEALING);
			}
		}
	}

	//the fork's Hero.expUsed: spends experience points, false if the hero hasn't that many
	public static boolean useExp(Hero hero, int use){
		if (hero.exp < use) return false;
		hero.exp = Math.max(hero.exp - use, 0);
		hero.sprite.showStatusWithIcon(CharSprite.NEGATIVE, Integer.toString(-use), FloatingText.EXPERIENCE);
		return true;
	}

	private static KnightsShield shield(Hero hero){
		return hero.belongings.getItem(KnightsShield.class);
	}

	//---------------- hooks ----------------

	@Override
	public int drRoll(Hero hero, int dr){
		KnightsShield shield = shield(hero);
		if (shield != null){
			int shieldDr = Random.NormalIntRange(0, shield.defenseFactor());
			if (shieldDr > 0) dr += shieldDr;
		}
		//the shield already gives knights this one
		if (hero.heroClass != HeroClass.KNIGHT && hero.hasTalent(Talent.HARD_SHIELD)){
			dr += Random.NormalIntRange(0, 2 * hero.pointsInTalent(Talent.HARD_SHIELD));
		}
		return dr;
	}

	@Override
	public float evasion(Hero hero, Armor armor, float evasion, int excessStr){
		KnightsShield shield = shield(hero);
		if (shield != null && shield.hasGlyph(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.magic.Afterimage.class, hero)){
			evasion *= Math.pow(1.2f, shield.buffedLvl()) * RingOfArcana.enchantPowerMultiplier(hero);
		}
		return evasion;
	}

	@Override
	public int armorMax(Hero hero, Armor armor, int lvl, int max){
		KnightsShield shield = shield(hero);
		if (shield != null && shield.hasGlyph(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.magic.Afterimage.class, hero)){
			//the glyph lowers the armor's tier by 1
			max -= 2 + lvl;
		}
		if (hero.hasTalent(Talent.ARMOR_ADAPTION) && armor.STRReq() < hero.STR()){
			max += Math.round((hero.STR() - armor.STRReq()) * (0.5f + 0.5f * hero.pointsInTalent(Talent.ARMOR_ADAPTION)));
		}
		return max;
	}

	@Override
	public int itemBoost(Hero hero, Item item){
		int boost = 0;
		if (item instanceof Armor){
			KnightBuffs.ArmorEnhance enhance = hero.buff(KnightBuffs.ArmorEnhance.class);
			if (enhance != null) boost = enhance.armorLevel(boost);
			boost += hero.pointsInTalent(Talent.CRAFTMANS_SKILLS);
		} else if (item instanceof Weapon){
			KnightBuffs.WeaponEnhance enhance = hero.buff(KnightBuffs.WeaponEnhance.class);
			if (enhance != null) boost = enhance.weaponLevel(boost);
		}
		return boost;
	}

	@Override
	public float speed(Hero hero, float speed){
		//the shield's glyphs of swiftness, flow and bulk work through glyphLevel
		if (hero.buff(HorseRiding.class) != null
				&& hero.hasTalent(Talent.PILOTING)
				&& hero.belongings.armor != null
				&& hero.STR() > hero.belongings.armor.STRReq()){
			int aEnc = hero.STR() - hero.belongings.armor.STRReq();
			speed *= Math.pow(1 + 0.03f * hero.pointsInTalent(Talent.PILOTING), aEnc);
		}
		return speed;
	}

	@Override
	public int glyphLevel(Hero hero, Class<? extends Armor.Glyph> glyph){
		KnightsShield shield = shield(hero);
		if (shield != null && shield.hasGlyph(glyph, hero)
				&& !(hero.belongings.armor() != null && hero.belongings.armor().hasGlyph(glyph, hero))){
			return shield.buffedLvl();
		}
		return -1;
	}

	@Override
	public int defenseProc(Hero hero, Char enemy, int damage){
		KnightsShield shield = shield(hero);
		if (shield != null){
			damage = shield.proc(enemy, hero, damage);
		}

		KnightBuffs.ArmorEmpower empower = hero.buff(KnightBuffs.ArmorEmpower.class);
		if (empower != null){
			damage = empower.proc(damage);
		}

		Pray.Praying praying = hero.buff(Pray.Praying.class);
		if (praying != null){
			praying.defenseProc(enemy, damage);
		}

		HorseRiding riding = hero.buff(HorseRiding.class);
		if (riding != null){
			riding.onDamage(damage);
		}

		KnightBuffs.ArmorEnhance enhance = hero.buff(KnightBuffs.ArmorEnhance.class);
		if (enhance != null){
			enhance.defenseProc();
		}

		BrokenShield.DRBuff broken = hero.buff(BrokenShield.DRBuff.class);
		if (broken != null){
			damage = 0;
			broken.detach();
		}
		return damage;
	}

	//~17%/~33% damage reduction, proportional to the hero's lost health
	@Override
	public int damageTaken(Hero hero, int dmg, Object src){
		if (hero.hasTalent(Talent.PROTECTION)){
			dmg = (int) Math.ceil(dmg * (1 - hero.pointsInTalent(Talent.PROTECTION) / 6f * ((float) (hero.HT - hero.HP) / hero.HT)));
		}
		return dmg;
	}

	@Override
	public float resist(Hero hero, Class effect){
		if (hero.buff(Pray.Praying.class) != null){
			return Pray.Praying.resist(hero, effect);
		}
		return 1f;
	}

	@Override
	public boolean preventDeath(Hero hero, Object cause){
		if (hero.hasTalent(Talent.UNDEAD) && !(cause instanceof Undead)){
			Buff.affect(hero, Undead.class, hero.pointsInTalent(Talent.UNDEAD));
			return true;
		}

		SoulCollect souls = hero.buff(SoulCollect.class);
		if (souls != null && souls.soulUsed(hero)){
			return true;
		}
		return false;
	}

	@Override
	public boolean aliveAtZero(Hero hero){
		return hero.buff(Undead.class) != null;
	}

	@Override
	public void onLevelUp(Hero hero){
		if (hero.hasTalent(Talent.FLAG_OF_CONQUEST)){
			//deals 50/75% of the maximum health of every enemy in sight
			for (Char ch : Actor.chars()){
				if (Dungeon.level.heroFOV[ch.pos] && ch.alignment == Char.Alignment.ENEMY
						&& !ch.properties().contains(Char.Property.BOSS) && !ch.properties().contains(Char.Property.MINIBOSS)){
					ch.sprite.emitter().burst(ShadowParticle.UP, 10);
					ch.damage(Math.round(0.25f * (1 + hero.pointsInTalent(Talent.FLAG_OF_CONQUEST)) * ch.HT), hero);
					com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.flash(0x30FFFF40);
					Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.BLAST);
				}
			}
		}

		HorseRiding riding = hero.buff(HorseRiding.class);
		if (riding != null){
			riding.onLevelUp();
		}
	}

	@Override
	public boolean takesHitFor(Hero hero, Char ally){
		return hero.hasTalent(Talent.CHIVALRY);
	}

	@Override
	public float hitForMulti(Hero hero){
		return hero.pointsInTalent(Talent.CHIVALRY) > 1 ? 0.5f : 1f;
	}

	@Override
	public void act(Hero hero){
		if (hero.buff(Undead.class) != null){
			hero.HP = 0;
		}

		//a horseman starts mounted, a crusader gets his prayer button; the buffs come back if lost
		if (hero.subClass == HeroSubClass.HORSEMAN && hero.buff(KnightBuffs.HorseGranted.class) == null){
			Buff.affect(hero, KnightBuffs.HorseGranted.class);
			if (hero.buff(HorseRiding.class) == null && hero.buff(HorseRiding.RidingCooldown.class) == null){
				boolean horse = false;
				for (Char ch : Actor.chars()){
					if (ch instanceof HorseRiding.HorseAlly) horse = true;
				}
				if (!horse) Buff.affect(hero, HorseRiding.class).set();
			}
		}
		if (hero.subClass == HeroSubClass.CRUSADER && hero.buff(Pray.class) == null){
			Buff.affect(hero, Pray.class);
		}
	}

	@Override
	public int attackProc(Hero hero, Char enemy, int dmg){
		KnightBuffs.KineticBattle kinetic = hero.buff(KnightBuffs.KineticBattle.class);
		if (kinetic != null){
			dmg = kinetic.proc(dmg);
		}

		if (hero.hasTalent(Talent.TACKLE) && Dungeon.level.adjacent(enemy.pos, hero.pos) && hero.belongings.armor != null
				&& (hero.belongings.attackingWeapon() instanceof MeleeWeapon || hero.belongings.attackingWeapon() == null)){
			dmg += Math.round(hero.belongings.armor.DRMax() * 0.05f * hero.pointsInTalent(Talent.TACKLE));
		}

		if (hero.hasTalent(Talent.WAR_CRY) && enemy.buff(KnightBuffs.WarCryTracker.class) == null){
			Buff.affect(enemy, KnightBuffs.WarCryTracker.class);
			Buff.prolong(hero, Adrenaline.class, hero.pointsInTalent(Talent.WAR_CRY));
		}

		if (hero.hasTalent(Talent.ANTI_DEMON) && hero.buff(Bless.class) != null
				&& (Char.hasProp(enemy, Char.Property.DEMONIC) || Char.hasProp(enemy, Char.Property.UNDEAD))){
			dmg = Math.round(dmg * (1f + hero.pointsInTalent(Talent.ANTI_DEMON) / 3f));
		}

		if (hero.hasTalent(Talent.ARMY_OF_DEATH)){
			float procChance = 0.1f * hero.pointsInTalent(Talent.ARMY_OF_DEATH);
			if (dmg >= enemy.HP
					&& Random.Float() < procChance
					&& !enemy.isImmune(Corruption.class)
					&& enemy.buff(Corruption.class) == null
					&& enemy instanceof Mob
					&& enemy.isAlive()){
				Corruption.corruptionHeal(enemy);
				AllyBuff.affectAndLoot((Mob) enemy, hero, Corruption.class);
				dmg = 0;
			}
		}

		if (hero.subClass == HeroSubClass.CRUSADER && hero.buff(Bless.class) != null){
			int healAmt = Math.round(dmg * 0.4f);
			int excessHeal = healAmt - (hero.HT - hero.HP);
			heal(hero, healAmt, true);
			if (hero.hasTalent(Talent.HOLY_SHIELD) && excessHeal > 0){
				int maxShield = Math.round(hero.HT * 0.2f * hero.pointsInTalent(Talent.HOLY_SHIELD));
				Barrier barrier = hero.buff(Barrier.class);
				if (barrier != null){
					if (barrier.shielding() + excessHeal > maxShield){
						excessHeal = maxShield - barrier.shielding();
					}
					Buff.affect(hero, Barrier.class).setShield(excessHeal);
				} else {
					Buff.affect(hero, Barrier.class).setShield(Math.min(excessHeal, maxShield));
				}
			}
		}

		//divine judgement: an enemy marked while the hero prayed dies to the next blow if it is weak enough
		KnightBuffs.JudgementTracker judgement = enemy.buff(KnightBuffs.JudgementTracker.class);
		if (judgement != null){
			if (enemy.isAlive() && enemy.alignment != hero.alignment && !Char.hasProp(enemy, Char.Property.BOSS)
					&& !Char.hasProp(enemy, Char.Property.MINIBOSS)
					&& (enemy.HP - dmg) / (float) enemy.HT <= 0.4f * hero.pointsInTalent(Talent.GODS_JUDGEMENT) / 3f){
				dmg = Math.max(dmg, enemy.HP + enemy.shielding());
				if (enemy.sprite != null){
					enemy.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(KnightBuffs.JudgementTracker.class, "executed"));
					enemy.sprite.parent.addToFront(new Lightning(hero.pos, enemy.pos, null));
					enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
				}
			}
			judgement.detach();
		}

		Pray.Punishment punishment = hero.buff(Pray.Punishment.class);
		if (punishment != null){
			punishment.hit(enemy, dmg);
		}

		KnightBuffs.WeaponEnhance enhance = hero.buff(KnightBuffs.WeaponEnhance.class);
		if (enhance != null){
			enhance.attackProc();
		}

		return dmg;
	}

	@Override
	public void onKill(Hero hero, Mob mob){
		if (hero.hasTalent(Talent.PRAY_FOR_DEAD)){
			Buff.affect(hero, KnightBuffs.PrayForDeadTracker.class, KnightBuffs.PrayForDeadTracker.DURATION);
		}

		HorseRiding.RidingCooldown cooldown = hero.buff(HorseRiding.RidingCooldown.class);
		if (cooldown != null){
			cooldown.kill();
		}

		if (hero.hasTalent(Talent.KINETIC_BATTLE)){
			Buff.affect(hero, KnightBuffs.KineticBattle.class).set();
		}

		if (hero.subClass == HeroSubClass.DEATHKNIGHT){
			Buff.affect(hero, SoulCollect.class).killMob(mob);
		}

		Saddle.kill(mob);
	}

	@Override
	public boolean quickMeal(Hero hero){
		return hero.hasTalent(Talent.IMPREGNABLE_MEAL);
	}

	@Override
	public void onFoodEaten(Hero hero, float foodVal, Item food){
		if (hero.hasTalent(Talent.TOUGH_MEAL)){
			Buff.affect(hero, KnightBuffs.ArmorEmpower.class).set(3, 1 + hero.pointsInTalent(Talent.TOUGH_MEAL));
		}
		if (hero.hasTalent(Talent.IMPREGNABLE_MEAL)){
			Buff.affect(hero, KnightBuffs.ArmorEnhance.class).set(hero.pointsInTalent(Talent.IMPREGNABLE_MEAL), 3);
		}
	}

	@Override
	public void onScrollUsed(Hero hero, float factor){
		if (hero.hasTalent(Talent.SMITHING_SPELL)){
			Buff.affect(hero, KnightBuffs.WeaponEnhance.class).set(hero.pointsInTalent(Talent.SMITHING_SPELL), Math.round(10 * factor));
			Buff.affect(hero, KnightBuffs.ArmorEnhance.class).set(hero.pointsInTalent(Talent.SMITHING_SPELL), Math.round(10 * factor));
		}
	}

	@Override
	public void onTalentUpgraded(Hero hero, Talent talent){
		if (talent == Talent.KNIGHTS_INTUITION && hero.belongings.armor != null && !ShardOfOblivion.passiveIDDisabled()){
			hero.belongings.armor.identify();
		}
	}

	@Override
	public void onItemEquipped(Hero hero, Item item){
		if (hero.hasTalent(Talent.KNIGHTS_INTUITION) && item instanceof Armor){
			identify(item);
		}
	}

	@Override
	public void onItemCollected(Hero hero, Item item){
		if (hero.pointsInTalent(Talent.KNIGHTS_INTUITION) == 2 && item instanceof Armor){
			item.cursedKnown = true;
		}
	}

	private static void identify(Item item){
		if (ShardOfOblivion.passiveIDDisabled()){
			if (item instanceof Armor) ((Armor) item).setIDReady();
		} else {
			item.identify();
		}
	}
}

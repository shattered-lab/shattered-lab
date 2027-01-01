/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * SpellswordClass: the spell swordswoman Faltaya: what she starts with, her talents and what they do in the game's hooks.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.Hits;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a.ImperialExorcism;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.Collections;

public class SpellswordClass extends PackClass {

	private final ContentPack pack;

	SpellswordClass( ContentPack pack ){ this.pack = pack; }

	@Override
	public HeroClass cls(){ return HeroClass.SPELLSWORD; }

	@Override
	public ContentPack pack(){ return pack; }

	@Override
	public int iconBase(){ return SpellSheet.ICONS; }

	@Override
	public String spritesheet(){ return SpellSheet.DIR + "hero.png"; }

	@Override
	public String splashArt(){ return "splashes/packs/magicling_spellsword.jpg"; }

	@Override
	public String avatar(){ return SpellSheet.DIR + "avatar.png"; }

	@Override
	public String talentIcons(){ return SpellSheet.DIR + "talent_icons.png"; }

	@Override
	public String heroIcons(){ return SpellSheet.DIR + "hero_icons.png"; }

	@Override
	public void initHero( Hero hero ){
		(hero.belongings.weapon = new ImperialExorcism()).identify();
		MagicFlyBlade blade = new MagicFlyBlade();
		blade.identify().collect( hero.belongings.backpack );
		Dungeon.hero().quickslot.setSlot( 0, blade );
		Buff.affect( hero, MagicPower.class );
		new PotionOfFrost().identify();
		new ScrollOfRecharging().identify();
	}

	@Override
	public ArmorAbility[] armorAbilities(){
		return new ArmorAbility[]{ new TenThousandFrosts(), new DimensionalRift(), new DemonicWill() };
	}

	@Override
	public ClassArmor classArmor(){ return new SpellSwordArmor(); }

	@Override
	public void classTalents( int tier, ArrayList<Talent> out ){
		switch (tier){
			case 1: Collections.addAll( out, Talent.MAGIC_COMPRESSION, Talent.MAGICDAMAGE_MELEE, Talent.ICE_LIBERATION, Talent.COLD_HARDY_CONSTITUTION, Talent.MALICIOUS_SPECULATION ); break;
			case 2: Collections.addAll( out, Talent.MAGICPOWER_FOOD, Talent.BONELESS_BARB, Talent.HIGHMAGIC_ANKH, Talent.BLOOD_RIVER, Talent.SHIELD_POWER ); break;
			case 3: Collections.addAll( out, Talent.MANA_NUTRITION, Talent.MANA_RECYCLE ); break;
		}
	}

	@Override
	public void subclassTalents( HeroSubClass sub, ArrayList<Talent> out ){
		if (sub == HeroSubClass.ARCANE_SWORD_SAINT) Collections.addAll( out, Talent.SWORD_MOMENTUM, Talent.SWORD_MIND, Talent.SWORD_WILL_ASCENSION );
		else if (sub == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR) Collections.addAll( out, Talent.ENCHANTED_BODY, Talent.MAGIC_POWER_BURST, Talent.SPIRIT_TOUCH );
	}

	@Override
	public int heroicEnergyIcon(){ return SpellSheet.ICONS + 27; }

	@Override
	public Image icon(){ return new ItemSprite( SpellSheet.EMBLEM, null ); }

	@Override
	public Image tabIcon(){ return new ItemSprite( SpellSheet.SWORD_SAINT, null ); }

	@Override
	public Image[] infoIcons(){
		return new Image[]{ new ItemSprite( SpellSheet.SWORD_SAINT, null ), new BuffIcon( SpellSheet.BUFF_MAGIC, true ),
				new ItemSprite( SpellSheet.FLY_BLADE, null ), new ItemSprite( ItemSpriteSheet.SCROLL_ISAZ ) };
	}

	@Override
	public void onClassSet( Hero hero, boolean gained ){
		if (gained){
			Buff.affect( hero, MagicPower.class );
			if (hero.belongings.getItem( MagicFlyBlade.class ) == null) new MagicFlyBlade().identify().collect( hero.belongings.backpack );
		} else {
			for (Class<? extends Buff> c : OWN) Buff.detach( hero, c );
			MagicFlyBlade blade = hero.belongings.getItem( MagicFlyBlade.class );
			if (blade != null) blade.detachAll( hero.belongings.backpack );
		}
	}

	@SuppressWarnings("unchecked")
	private static final Class<? extends Buff>[] OWN = new Class[]{ OverlimitForm.class, SwordMoves.Ultimate.class, SwordWill.class,
			SwordMoves.Cooldowns.class, SwordMoves.Insight.class, SwordMoves.Parry.class, MagicPower.IceMagic.class,
			MagicPower.IceCooldown.class, MagicPower.ShieldDelay.class, MagicPower.class };

	// what the game asks

	/** The sword she starts with, or a weapon it was built into. */
	static boolean imperial( KindOfWeapon weapon ){
		return weapon instanceof ImperialExorcism || weapon instanceof Weapon && ((Weapon) weapon).imperialBlade != null;
	}

	/** ImperialExorcism.image: her subclass shows on the sword. */
	public static int sword( Hero hero, int plain ){
		if (hero == null) return plain;
		if (hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT) return SpellSheet.SWORD_SAINT;
		return hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR ? SpellSheet.SWORD_OVERLIMIT : plain;
	}

	private static float mind( Hero hero ){
		int points = hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT ? hero.pointsInTalent( Talent.SWORD_MIND ) : 0;
		SwordWill will = points == 0 ? null : hero.buff( SwordWill.class );
		return will == null ? 0 : will.will() * (points >= 3 ? 3 : 2);
	}

	@Override
	public float accuracy( Hero hero, Char target, float accuracy ){
		float flat = mind( hero );
		//a hero's own accuracy is 9 and 1 more for each level
		if (flat > 0) accuracy += flat / (9 + hero.lvl);
		if (hero.belongings.attackingWeapon() instanceof MissileWeapon && OverlimitForm.points( hero, Talent.SPIRIT_TOUCH ) >= 2) accuracy *= 1.5f;
		return accuracy;
	}

	@Override
	public float evasionBonus( Hero hero ){ return mind( hero ); }

	@Override
	public int armorRoll( Hero hero, int dr ){
		return dr > 0 && OverlimitForm.points( hero, Talent.ENCHANTED_BODY ) >= 1 ? Math.round( dr * 1.3f ) : dr;
	}

	@Override
	public int damageRoll( Hero hero, KindOfWeapon wep, int dmg ){
		SwordWill will = wep instanceof MissileWeapon ? null : will( hero );
		return will == null ? dmg : dmg + will.damageBonus();
	}

	private static SwordWill will( Hero hero ){
		return hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT ? hero.buff( SwordWill.class ) : null;
	}

	@Override
	public int attackerDr( Hero hero, Char enemy, int dr ){
		//magic doesn't care for armor
		if (SwordMoves.magicBlow( hero ) || OverlimitForm.on( hero )) return 0;
		KindOfWeapon weapon = hero.belongings.attackingWeapon();
		return weapon instanceof HuntingFlyBlade ? ((HuntingFlyBlade) weapon).pierce( dr ) : dr;
	}

	@Override
	public int attackProc( Hero hero, Char enemy, int dmg ){
		if (hero.buff( MagicPower.IceMagic.class ) != null && Random.Float() < 0.35f) Buff.affect( enemy, Chill.class, 5f );
		KindOfWeapon weapon = hero.belongings.attackingWeapon();
		SwordWill will = weapon instanceof MissileWeapon ? null : will( hero );
		if (will != null && will.will() > 0){
			if (weapon == null) dmg += will.damageBonus();
			float spent = will.spendAll();
			will.add( spent * 0.1f * hero.pointsInTalent( Talent.SWORD_MOMENTUM ) );
			will.usedNow = spent;
		}
		if (OverlimitForm.on( hero ) && imperial( weapon )){
			MagicPower magic = MagicPower.of( hero );
			if (magic != null) magic.gain( 0.1f, false );
		}
		return dmg;
	}

	@Override
	public boolean attackUsesTurn( Hero hero ){
		SwordWill will = will( hero );
		if (will == null || will.usedNow <= 0) return true;
		will.usedNow = 0;
		return !SwordMoves.freeTurn( hero );
	}

	@Override
	public void afterAttack( Hero hero, Char target, boolean hit ){
		if (hit) magicEdge( hero, target );
	}

	/** Magic edge: a part of her mana as magic damage with every melee hit. */
	static void magicEdge( Hero hero, Char target ){
		int points = hero.pointsInTalent( Talent.MAGICDAMAGE_MELEE );
		MagicPower magic = points == 0 ? null : MagicPower.of( hero );
		if (magic == null || target == null || !target.isAlive() || hero.belongings.attackingWeapon() instanceof MissileWeapon) return;
		int dmg = Math.round( magic.magic() * 0.06f * points );
		if (dmg > 0) target.damage( dmg, OverlimitForm.points( hero, Talent.MAGIC_POWER_BURST ) >= 3 ? new Hits.Unresisted( hero ) : new Hits.Magic( hero ) );
	}

	@Override
	public float damageDealt( Hero hero, Char target, Object src ){
		if (target == hero || OverlimitForm.points( hero, Talent.MAGIC_POWER_BURST ) < 2) return 1f;
		return src == hero || src instanceof Hits.Unresisted || AntiMagic.RESISTS.contains( src.getClass() ) ? 1.1f : 1f;
	}

	@Override
	public boolean evades( Hero hero, Char attacker, boolean magic ){
		return SwordMoves.insight( hero, attacker ) || SwordMoves.parry( hero, attacker, !magic );
	}

	@Override
	public int defenseProc( Hero hero, Char enemy, int damage ){
		return OverlimitForm.Focus.blocks( hero, damage ) ? 0 : damage;
	}

	@Override
	public int damageTaken( Hero hero, int dmg, Object src ){
		if (dmg <= 0 || src instanceof Hunger) return dmg;
		boolean real = Hits.passesShields( src ), magic = !real && AntiMagic.RESISTS.contains( src.getClass() );
		Char by = src instanceof Char ? (Char) src : src instanceof Hits ? ((Hits) src).by : null;
		if (hero.buff( SwordMoves.Parry.class ) != null
				&& SwordMoves.parry( hero, by, src instanceof Char && Dungeon.level.adjacent( by.pos, hero.pos ) )) return -1000;
		int river = hero.pointsInTalent( Talent.BLOOD_RIVER );
		if (river > 0 && dmg >= hero.HT * (river >= 2 ? 0.1f : 0.15f) && hero.buff( MagicPower.BloodRiver.class ) == null)
			Buff.affect( hero, MagicPower.BloodRiver.class, 3f );
		if (real) return dmg;
		int ankh = hero.pointsInTalent( Talent.HIGHMAGIC_ANKH );
		MagicPower power = ankh == 0 ? null : MagicPower.of( hero );
		if (power != null) dmg = Math.max( 1, dmg - Math.min( ankh >= 2 ? 3 : 2, (int) (power.magic() / (ankh >= 2 ? 10 : 16)) ) );
		if (OverlimitForm.points( hero, Talent.ENCHANTED_BODY ) >= 3){
			if (magic) dmg = (int) Math.ceil( dmg * 0.8f );
			else if (src instanceof Char) dmg = (int) Math.ceil( dmg * 0.9f );
		}
		return dmg;
	}

	@Override
	public float debuffDuration( Hero hero, Char target, Class<?> buff ){
		return buff == Chill.class && target == hero && hero.pointsInTalent( Talent.COLD_HARDY_CONSTITUTION ) == 1 && Random.Int( 2 ) == 0 ? 0f : 1f;
	}

	@Override
	public float regeneration( Hero hero ){
		int points = hero.pointsInTalent( Talent.MANA_NUTRITION );
		MagicPower magic = points == 0 ? null : MagicPower.of( hero );
		return magic == null ? 1f : 1f + points * magic.max() / 100f;
	}

	@Override
	public void onMobDie( Hero hero, Mob mob, Object cause ){
		DemonicPossession.died( mob );
		int points = hero.pointsInTalent( Talent.MANA_RECYCLE );
		MagicPower magic = points == 0 || mob.alignment != Char.Alignment.ENEMY || cause == null || cause == Chasm.class ? null : MagicPower.of( hero );
		if (magic != null) magic.gain( 2 * points, false );
	}

	@Override
	public boolean quickMeal( Hero hero ){ return hero.hasTalent( Talent.MAGICPOWER_FOOD ); }

	@Override
	public void onFoodEaten( Hero hero, float foodVal, Item food ){
		int points = hero.pointsInTalent( Talent.MAGICPOWER_FOOD );
		MagicPower magic = points == 0 ? null : MagicPower.of( hero );
		if (magic != null && magic.magic() <= magic.max()) magic.gain( 2 + 2 * points, true );
	}

	@Override
	public void onTalentUpgraded( Hero hero, Talent talent ){
		if (talent == Talent.COLD_HARDY_CONSTITUTION && hero.pointsInTalent( talent ) >= 2) Buff.detach( hero, Chill.class );
	}

	@Override
	public void onMove( Hero hero ){ DimensionalRift.Kinetic.step( hero ); }

	@Override
	public float viewDistance( Hero hero ){
		if (OverlimitForm.points( hero, Talent.SPIRIT_TOUCH ) < 1) return 1f;
		int plain = Math.max( 1, hero.viewDistance );
		return (plain + 2f) / plain;
	}

	@Override
	public boolean seesThroughWalls( Hero hero ){ return MagicFlyBlade.throughWalls( hero ); }

	@Override
	public float identifySpeed( Hero hero, Item item ){
		return item instanceof Weapon || item instanceof Armor ? 1f + 0.25f * hero.pointsInTalent( Talent.MALICIOUS_SPECULATION ) : 1f;
	}

	@Override
	public boolean refusesEquip( Hero hero, Item item ){
		int points = hero.pointsInTalent( Talent.MALICIOUS_SPECULATION );
		if (points == 0 || !item.cursed || item.cursedKnown) return false;
		if (!(item instanceof Weapon || item instanceof Armor || points >= 2 && (item instanceof Ring || item instanceof Artifact))) return false;
		MagicPower.Suspicion suspicion = Buff.affect( hero, MagicPower.Suspicion.class );
		if (suspicion.uses >= (points >= 2 ? 6 : 3)) return false;
		suspicion.uses++;
		item.cursedKnown = true;
		Item.updateQuickslot();
		if (hero == Party.local()) GameScene.show( new WndTitledMessage( new ItemSprite( item ), Messages.titleCase( Talent.MALICIOUS_SPECULATION.title() ),
				Messages.get( this, "suspicion", item.name() ) ) );
		return true;
	}
}

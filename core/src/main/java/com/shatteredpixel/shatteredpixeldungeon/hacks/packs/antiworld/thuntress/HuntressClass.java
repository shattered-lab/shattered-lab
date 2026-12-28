/* Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tainted.TaintedClass;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.HuntressArmor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Collections;

public class HuntressClass extends TaintedClass {
	private final ContentPack pack;

	public HuntressClass(ContentPack pack) {
		this.pack = pack;
	}

	@Override public HeroClass cls() { return HeroClass.TAINTED_HUNTRESS; }
	@Override public HeroClass base() { return HeroClass.HUNTRESS; }
	@Override public ContentPack pack() { return pack; }
	@Override public int iconBase() { return 11000; }

	@Override public void initHero(Hero hero) {
		bareKit(hero);
		hero.STR = 8;
		hero.HP = hero.HT = 12;
		(hero.belongings.weapon = new LightGlove()).identify();
		hero.belongings.weapon.activate(hero);
		LightFungalGrowths armor = new LightFungalGrowths();
		if (!Challenges.isItemBlocked(armor)) (hero.belongings.armor = armor).identify();
		SporeBag bag = new SporeBag();
		bag.collect(hero.belongings.backpack);
		Dungeon.hero().quickslot.setSlot(0, bag);
		Buff.affect(hero, Colony.class);
	}

	@Override public ArmorAbility[] armorAbilities() {
		return new ArmorAbility[]{new HuntressCrown.MushroomPoison(), new HuntressCrown.ColossumDerum(), new HuntressCrown.ZergRush()};
	}

	@Override public RemainsItem remains() { return new SproutedBag(); }

	@Override public ClassArmor classArmor() { return new HuntressArmor(); }

	@Override public void classTalents(int tier, ArrayList<Talent> out) {
		if (tier == 1) Collections.addAll(out, Talent.MUSHROOM_STRENGTH, Talent.SPORE_POP, Talent.SPORE_SHIELD);
		if (tier == 2) Collections.addAll(out, Talent.DESTROY_MUSHROOMS, Talent.HIVE_POWER, Talent.SWARM_BOOST);
	}

	@Override public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out) {
		if (sub == HeroSubClass.MYCELIUM_MOTHER) Collections.addAll(out, Talent.THEY_GROW, Talent.THEY_GROW_INSIDE, Talent.THEY_SPRAY);
		if (sub == HeroSubClass.BLIGHTED_QUEEN) Collections.addAll(out, Talent.BAG_BOMB, Talent.MUSHROOM_BOOST, Talent.RAKING);
	}

	@Override public int heroicEnergyIcon() { return 11000; }
	@Override public String spritesheet() { return HuntressSheet.DIR + "tainted_huntress.png"; }
	@Override public String avatar() { return HuntressSheet.DIR + "avatar.png"; }
	@Override public String talentIcons() { return HuntressSheet.DIR + "talent_icons.png"; }
	@Override public String heroIcons() { return HuntressSheet.DIR + "hero_icons.png"; }
	@Override public Image icon() { return new Image(HuntressSheet.DIR + "emblem.png"); }
	@Override public Image tabIcon() { return new ItemSprite(HuntressSheet.SPORE_BAG, null); }
	@Override public Image[] infoIcons() {
		return new Image[]{new ItemSprite(HuntressSheet.SPORE_BAG, null),
				new ItemSprite(HuntressSheet.FUNGAL_GROWTHS, null), new ItemSprite(HuntressSheet.SHROOMED, null)};
	}

	@Override public int strBonus(Hero hero) { return Colony.units(hero) / 2000; }
	@Override public int htBonus(Hero hero) { return is(hero) ? -8 + Colony.units(hero) / 200 : 0; }
	@Override public int damageRoll(Hero hero, KindOfWeapon weapon, int damage) { return damage + Colony.damage(hero); }

	@Override public int drRoll(Hero hero, int dr) {
		return is(hero) && hero.hasTalent(Talent.SPORE_SHIELD) && Dungeon.level != null
				&& Blob.volumeAt(hero.pos, SporeCloud.class) > 0 ? dr + 2 : dr;
	}

	@Override public void onSpend(Hero hero, float time) {
		Colony state = Colony.state(hero);
		if (state != null) state.turn(time);
	}

	@Override public void onMobDie(Hero hero, Mob mob, Object cause) {
		Colony.mobDied(Colony.owner(), mob);
	}

	@Override public void onLevelUp(Hero hero) { if (is(hero)) Colony.refresh(); }
	@Override public void onTalentUpgraded(Hero hero, Talent talent) {
		if (is(hero) && talent == Talent.MUSHROOM_STRENGTH) Colony.refresh();
	}

	private static boolean rake(Hero hero, Char target) {
		return Colony.huntress(hero) && target != null && hero.hasTalent(Talent.RAKING)
				&& hero.belongings.thrownWeapon == null && Dungeon.level.adjacent(hero.pos, target.pos);
	}

	@Override public int attackProc(Hero hero, Char enemy, int damage) {
		if (rake(hero, enemy)) Colony.infect(enemy);
		return damage;
	}

	@Override public void afterAttack(Hero hero, Char enemy, boolean hit) {
		if (hit && rake(hero, enemy)) SporeBag.release(hero, enemy.pos, SporeBag.SPRAY);
	}
}

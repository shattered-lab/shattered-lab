/*
 * Shattered Lab, content pack "Antiworld: archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The Archaeologist (HeroClass.ARCHAEOLOGIST): a battle stone, a throwing stone, cloth armor and the well
 * (ArchaeologyWell). He has no crown abilities and no tier 4 talents, as in the fork. There he is unlocked by
 * the quest of this pack (ArchaeologyQuest); here the pack on means he can be chosen.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms.VampireWeapons;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.WarriorArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Collections;

public class ArchaeologistClass extends PackClass {

	public static final int ICONS = 16000;

	//an action of wands: binds the wand to the well (autolamp)
	public static final String AC_BIND = "ARCHAEOLOGY_BIND";

	private final ContentPack pack;

	public ArchaeologistClass(ContentPack pack){
		this.pack = pack;
	}

	@Override
	public HeroClass cls(){
		return HeroClass.ARCHAEOLOGIST;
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
		(hero.belongings.weapon = new VampireWeapons.BattleStone()).identify();
		ThrowingStone stones = new ThrowingStone();
		stones.identify().collect();
		Dungeon.hero().quickslot.setSlot(0, stones);
	}

	@Override
	public ArmorAbility[] armorAbilities(){
		return new ArmorAbility[0];
	}

	@Override
	public boolean hasTalentTier(Hero hero, int tier){
		return tier != 4 || !ArchaeologyWell.active(hero);
	}

	//never made: the crown does nothing for him
	@Override
	public ClassArmor classArmor(){
		return new WarriorArmor();
	}

	@Override
	public void classTalents(int tier, ArrayList<Talent> out){
		if (tier == 1) Collections.addAll(out, Talent.SEALED_MAGIC, Talent.BEWITCHMENT, Talent.DEMONISM);
		if (tier == 2) Collections.addAll(out, Talent.PUSH_MY_SCROLL, Talent.INFERNAL_K, Talent.ARCHAEOLOGY_CURSE, Talent.MAGIC_POOL);
	}

	@Override
	public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out){
		if (sub == HeroSubClass.PETRIFIED) Collections.addAll(out, Talent.ROCK_STABILITY, Talent.LAZY_COMPUTATION, Talent.INFERNAL_SLEEP);
		if (sub == HeroSubClass.PERFECTED) Collections.addAll(out, Talent.ART_OF_MAGIC, Talent.AUTOLAMP, Talent.CHIAROSCURO);
	}

	@Override
	public int heroicEnergyIcon(){
		//the game's own picture: he has no tier 4 talents
		return 26;
	}

	@Override
	public String spritesheet(){
		return ArchaeologistSheet.HERO;
	}

	//the fork has no splash of his own: it shows the warrior's
	@Override
	public String splashArt(){
		return HeroClass.WARRIOR.splashArt();
	}

	@Override
	public String avatar(){
		return ArchaeologistSheet.AVATAR;
	}

	@Override
	public String talentIcons(){
		return ArchaeologistSheet.TALENT_ICONS;
	}

	@Override
	public String heroIcons(){
		return ArchaeologistSheet.HERO_ICONS;
	}

	@Override
	public Image icon(){
		return new Image(ArchaeologistSheet.EMBLEM);
	}

	@Override
	public Image[] infoIcons(){
		return new Image[]{icon()};
	}

	@Override
	public void onClassSet(Hero hero, boolean gained){
		if (!gained){
			Buff.detach(hero, ArchaeologyWell.class);
			Buff.detach(hero, Afterglow.class);
		}
	}

	//---------------- hooks ----------------

	@Override
	public void act(Hero hero){
		ArchaeologistRewards.turn(hero);
	}

	@Override
	public boolean endsAct(Hero hero){
		ArchaeologyWell well = ArchaeologyWell.of(hero);
		if (well == null) return false;
		well.maintain();
		return well.burst();
	}

	@Override
	public int damageRoll(Hero hero, KindOfWeapon wep, int dmg){
		return dmg + ArchaeologyWell.damageBonus(hero);
	}

	@Override
	public int drRoll(Hero hero, int dr){
		return dr + ArchaeologyWell.defenseBonus(hero);
	}

	@Override
	public void onDamaged(Hero hero, int damage, Object src){
		ArchaeologyWell.damaged(hero, damage);
		ArchaeologyQuest.damaged(hero, damage, src);
	}

	@Override
	public void onMobSpotted(Hero hero){
		ArchaeologyWell.spotted(hero);
	}

	@Override
	public void onPotionDrunk(Hero hero, Potion potion, boolean mustThrow, boolean wasFull){
		ArchaeologyWell.drunk(hero, potion);
	}

	@Override
	public void onThrown(Hero hero, Item item, Char enemy, int cell){
		//a potion that fell into a well or a pit did not break
		if (ArchaeologyWell.active(hero) && item instanceof Potion && Dungeon.level.map[cell] != Terrain.WELL && !Dungeon.level.pit[cell]){
			ArchaeologyWell.shattered(hero, (Potion) item);
		}
	}

	@Override
	public void itemActions(Hero hero, Item item, ArrayList<String> actions){
		if (ArchaeologyWell.canBind(hero, item)) actions.add(AC_BIND);
	}

	@Override
	public void itemExecute(Hero hero, Item item, String action){
		if (AC_BIND.equals(action) && item instanceof Wand) ArchaeologyWell.bind(hero, (Wand) item);
	}
}

/*
 * Shattered Lab, content pack "Re-ARranged: Gunner".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Gunner (HeroClass.GUNNER): his kit, talents and looks, and the game hooks of his talents, subclasses
 * and armor abilities that don't act on guns (the fork's code in Hero, Talent, Mob, Level, Dungeon, Hunger,
 * HighGrass, MeleeWeapon, Armor and LiquidMetal). The talents that act on guns are in the gun pack
 * (rearranged/guns/GunTalents), where the fork had them in Gun.
 *
 * He needs the guns of the pack rearranged_guns, so he is offered only while that pack is on too.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.abilities.FirstAidKit;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.abilities.ReinforcedArmor;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.abilities.Riot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.AR_T1;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.BulletBelt;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.BulletItem;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.Gun;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.GunSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.PocketKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

public class GunnerClass extends PackClass {

	//first icon number of the gunner's icon sheets
	public static final int ICONS = 4000;

	public static final String GUNS_PACK = "rearranged_guns";

	private final ContentPack pack;

	public GunnerClass(ContentPack pack){
		this.pack = pack;
	}

	@Override
	public HeroClass cls(){
		return HeroClass.GUNNER;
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
	public String[] needsPacks(){
		return new String[]{GUNS_PACK};
	}

	@Override
	public void initHero(Hero hero){
		(hero.belongings.weapon = new AR_T1()).identify();
		hero.belongings.weapon.activate(hero);

		BulletBelt belt = new BulletBelt();
		belt.quantity(5).collect();

		PocketKnife knife = new PocketKnife();
		knife.identify().collect();

		Dungeon.hero().quickslot.setSlot(0, hero.belongings.weapon);
		Dungeon.hero().quickslot.setSlot(1, knife);
		Dungeon.hero().quickslot.setSlot(2, belt);

		new PotionOfHaste().identify();
		new ScrollOfTeleportation().identify();
	}

	@Override
	public ArmorAbility[] armorAbilities(){
		return new ArmorAbility[]{new Riot(), new ReinforcedArmor(), new FirstAidKit()};
	}

	@Override
	public ClassArmor classArmor(){
		return new GunnerArmor();
	}

	@Override
	public RemainsItem remains(){
		return new SpareMagazine();
	}

	@Override
	public void classTalents(int tier, ArrayList<Talent> out){
		switch (tier){
			case 1:
				Collections.addAll(out, Talent.RELOADING_MEAL, Talent.GUNNERS_INTUITION, Talent.SPEEDY_MOVE,
						Talent.SAFE_RELOAD, Talent.CLOSE_COMBAT);
				break;
			case 2:
				Collections.addAll(out, Talent.INFINITE_BULLET_MEAL, Talent.INSCRIBED_BULLET, Talent.MIND_VISION,
						Talent.CAMOUFLAGE, Talent.LARGER_MAGAZINE, Talent.BULLET_COLLECT);
				break;
			case 3:
				Collections.addAll(out, Talent.STREET_BATTLE, Talent.FAST_RELOAD);
				break;
		}
	}

	@Override
	public void subclassTalents(HeroSubClass sub, ArrayList<Talent> out){
		switch (sub){
			case OUTLAW:
				Collections.addAll(out, Talent.ROLLING, Talent.PERFECT_FOCUSING, Talent.HONORABLE_SHOT,
						Talent.BULLET_TIME, Talent.INEVITABLE_DEATH, Talent.HEADSHOT);
				break;
			case GUNSLINGER:
				Collections.addAll(out, Talent.QUICK_RELOAD, Talent.MOVING_SHOT, Talent.ELEMENTAL_BULLET,
						Talent.IMPROVISATION, Talent.SOUL_BULLET, Talent.LIGHT_MOVEMENT);
				break;
			case SPECIALIST:
				Collections.addAll(out, Talent.STEALTH_MASTER, Talent.SKILLFUL_RUNNER, Talent.STEALTH,
						Talent.INTO_THE_SHADOW, Talent.RANGED_SNIPING, Talent.TELESCOPE);
				break;
			default:
				break;
		}
	}

	@Override
	public int heroicEnergyIcon(){
		return ICONS + GunnerSheet.TALENT_HEROIC_ENERGY;
	}

	@Override
	public String spritesheet(){
		return GunnerSheet.HERO;
	}

	@Override
	public String splashArt(){
		return GunnerSheet.SPLASH;
	}

	@Override
	public String avatar(){
		return GunnerSheet.AVATAR;
	}

	@Override
	public String talentIcons(){
		return GunnerSheet.TALENT_ICONS;
	}

	@Override
	public String heroIcons(){
		return GunnerSheet.HERO_ICONS;
	}

	@Override
	public Image icon(){
		return new ItemSprite(GunnerSheet.HG_T1);
	}

	@Override
	public Image tabIcon(){
		return new ItemSprite(GunSheet.SR_T5, null);
	}

	@Override
	public Image[] infoIcons(){
		return new Image[]{new ItemSprite(GunSheet.SR_T5),
				new ItemSprite(GunSheet.BULLET),
				new ItemSprite(GunSheet.BULLET_BELT),
				new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
	}

	@Override
	public void onClassSet(Hero hero, boolean gained){
		if (!gained){
			Buff.detach(hero, RouletteOfDeath.class);
			Buff.detach(hero, Cloaking.class);
			Buff.detach(hero, FireBullet.class);
			Buff.detach(hero, FrostBullet.class);
			Buff.detach(hero, ElectroBullet.class);
			Buff.detach(hero, InfiniteBullet.class);
			Buff.detach(hero, Riot.RiotTracker.class);
			Buff.detach(hero, ReinforcedArmor.ReinforcedArmorTracker.class);
			Buff.detach(hero, RollingTracker.class);
			Buff.detach(hero, HonorableShotTracker.class);
			Buff.detach(hero, JustMoved.class);
		}
	}

	//---------------- trackers (the fork's Talent.*Tracker and *Cooldown) ----------------

	//on an enemy the gunner has attacked: "speedy move" works once per enemy
	public static class SpeedyMoveTracker extends Buff {}

	//"rolling": a step within these turns after a shot loads a round
	public static class RollingTracker extends FlavourBuff {}

	//"honorable shot": the Outlaw has just dodged with half a roulette
	public static class HonorableShotTracker extends FlavourBuff {}

	//the Gunslinger's last action was a step (the fork's Hero.justMoved): his next shot takes no time
	public static class JustMoved extends Buff {}

	public static class SkillfulRunnerCooldown extends FlavourBuff {
		public int icon(){ return BuffIndicator.TIME; }
		public void tintIcon(Image icon){ icon.hardlight(0xFFFF00); }
		public float iconFadePercent(){ return Math.max(0, 1 - visualcooldown() / 30); }
	}

	public static class IntoTheShadowCooldown extends FlavourBuff {
		public int icon(){ return BuffIndicator.TIME; }
		public void tintIcon(Image icon){ icon.hardlight(0x7FA9D2); }
		public float iconFadePercent(){ return Math.max(0, 1 - visualcooldown() / 15); }
	}

	public static boolean justMoved(Hero hero){
		return hero.buff(JustMoved.class) != null;
	}

	//---------------- hooks ----------------

	//"moving shot": the Gunslinger's ranged attacks right after a step have 25% accuracy, more with the talent
	@Override
	public float accuracy(Hero hero, Char target, float accuracy){
		if (hero.subClass == HeroSubClass.GUNSLINGER && justMoved(hero)
				&& hero.belongings.attackingWeapon() instanceof MissileWeapon){
			accuracy *= 0.25f * (1 + 0.5f * hero.pointsInTalent(Talent.MOVING_SHOT));
		}
		return accuracy;
	}

	@Override
	public void onDodge(Hero hero){
		RouletteOfDeath roulette = hero.buff(RouletteOfDeath.class);
		if (hero.hasTalent(Talent.HONORABLE_SHOT) && roulette != null && roulette.overHalf()){
			Buff.prolong(hero, HonorableShotTracker.class, 1f);
		}
	}

	@Override
	public int drRoll(Hero hero, int dr){
		ReinforcedArmor.ReinforcedArmorTracker armor = hero.buff(ReinforcedArmor.ReinforcedArmorTracker.class);
		if (armor != null) dr += armor.blockingRoll(hero);
		return dr;
	}

	@Override
	public int attackProc(Hero hero, Char enemy, int dmg){
		if (hero.hasTalent(Talent.SPEEDY_MOVE) && enemy instanceof Mob && enemy.buff(SpeedyMoveTracker.class) == null){
			Buff.affect(enemy, SpeedyMoveTracker.class);
			Buff.affect(hero, GreaterHaste.class).set(2 + hero.pointsInTalent(Talent.SPEEDY_MOVE));
		}
		if (hero.hasTalent(Talent.BAYONET) && hero.buff(ReinforcedArmor.ReinforcedArmorTracker.class) != null
				&& hero.belongings.attackingWeapon() instanceof Gun){
			Buff.affect(enemy, Bleeding.class).set(4 + hero.pointsInTalent(Talent.BAYONET));
		}
		if (hero.belongings.attackingWeapon() instanceof Gun && hero.hasTalent(Talent.BULLET_COLLECT)){
			if (Random.Float() < 0.05f * hero.pointsInTalent(Talent.BULLET_COLLECT)){
				((Gun) hero.belongings.attackingWeapon()).manualReload(1, true);
			}
		}
		return dmg;
	}

	@Override
	public int mindVisionRange(Hero hero, int range){
		if (hero.hasTalent(Talent.TACTICAL_SIGHT) && hero.buff(ReinforcedArmor.ReinforcedArmorTracker.class) != null){
			range += 1 + hero.pointsInTalent(Talent.TACTICAL_SIGHT);
		}
		return range;
	}

	@Override
	public boolean quickMeal(Hero hero){
		return hero.hasTalent(Talent.INFINITE_BULLET_MEAL);
	}

	@Override
	public void onTalentUpgraded(Hero hero, Talent talent){
		if (talent == Talent.GUNNERS_INTUITION && hero.belongings.weapon instanceof Gun && !ShardOfOblivion.passiveIDDisabled()){
			hero.belongings.weapon.identify();
		}
		if (talent == Talent.LARGER_MAGAZINE){
			Item.updateQuickslot();
		}
		if (talent == Talent.TELESCOPE){
			Dungeon.observe();
		}
	}

	@Override
	public void onFoodEaten(Hero hero, float foodVal, Item food){
		if (hero.hasTalent(Talent.RELOADING_MEAL) && hero.belongings.weapon instanceof Gun){
			Gun gun = (Gun) hero.belongings.weapon;
			gun.quickReload();
			if (hero.pointsInTalent(Talent.RELOADING_MEAL) > 1){
				gun.manualReload(1, true);
			}
		}
		if (hero.hasTalent(Talent.INFINITE_BULLET_MEAL)){
			Buff.affect(hero, InfiniteBullet.class, 1 + hero.pointsInTalent(Talent.INFINITE_BULLET_MEAL));
		}
	}

	@Override
	public void onScrollUsed(Hero hero, float factor){
		if (hero.hasTalent(Talent.INSCRIBED_BULLET)){
			int n = (int) (factor * 5 * hero.pointsInTalent(Talent.INSCRIBED_BULLET));
			if (n > 0) new BulletItem(n).doPickUp(hero);
		}
	}

	@Override
	public void onItemEquipped(Hero hero, Item item){
		if (hero.hasTalent(Talent.GUNNERS_INTUITION) && item instanceof Gun){
			identify(item);
		}
	}

	@Override
	public void onItemCollected(Hero hero, Item item){
		if (hero.pointsInTalent(Talent.GUNNERS_INTUITION) == 2 && item instanceof Gun){
			item.cursedKnown = true;
		}
	}

	private static void identify(Item item){
		if (ShardOfOblivion.passiveIDDisabled()){
			if (item instanceof Weapon) ((Weapon) item).setIDReady();
		} else {
			item.identify();
		}
	}

	@Override
	public float speed(Hero hero, float speed){
		if (hero.buff(ReinforcedArmor.ReinforcedArmorTracker.class) != null && hero.hasTalent(Talent.PLATE_ADD)){
			speed *= (1 - hero.pointsInTalent(Talent.PLATE_ADD) / 8f);
		}
		if (hero.buff(Riot.RiotTracker.class) != null && hero.hasTalent(Talent.HASTE_MOVE)){
			speed *= 1f + 0.25f * hero.pointsInTalent(Talent.HASTE_MOVE);
		}
		//5% per point of the talent and per point of strength above the armor's requirement
		if (hero.hasTalent(Talent.LIGHT_MOVEMENT) && hero.belongings.armor() != null){
			int excess = hero.STR() - hero.belongings.armor().STRReq();
			if (excess > 0){
				speed *= 1 + 0.05f * hero.pointsInTalent(Talent.LIGHT_MOVEMENT) * excess;
			}
		}
		return speed;
	}

	@Override
	public float stealth(Hero hero, float stealth){
		return stealth + hero.pointsInTalent(Talent.STEALTH);
	}

	@Override
	public float viewDistance(Hero hero){
		return 1f + 0.25f * hero.pointsInTalent(Talent.TELESCOPE);
	}

	//"stealth master" +3: no hunger while cloaked
	@Override
	public boolean noHunger(Hero hero){
		return hero.pointsInTalent(Talent.STEALTH_MASTER) > 2 && hero.buff(Cloaking.class) != null;
	}

	//the Specialist cloaks by waiting in furrowed grass with no monster next to him
	@Override
	public void onRest(Hero hero, boolean fullRest){
		if (fullRest || hero.subClass != HeroSubClass.SPECIALIST || Dungeon.level.map[hero.pos] != Terrain.FURROWED_GRASS){
			return;
		}
		boolean adjacentMob = false;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (Dungeon.level.adjacent(hero.pos, mob.pos)){
				adjacentMob = true;
				break;
			}
		}
		if (hero.pointsInTalent(Talent.STEALTH_MASTER) > 1){
			adjacentMob = false;
		}
		if (!adjacentMob){
			if (hero.hasTalent(Talent.INTO_THE_SHADOW) && hero.buff(IntoTheShadowCooldown.class) == null){
				Buff.affect(hero, Invisibility.class, 3f * hero.pointsInTalent(Talent.INTO_THE_SHADOW));
				Buff.affect(hero, IntoTheShadowCooldown.class, 15);
			} else {
				Buff.affect(hero, Cloaking.class);
			}
		}
	}

	//a step: "rolling" and "quick reload" load a round from the pack, "prediction" may give mind vision
	@Override
	public void onMove(Hero hero){
		if (hero.buff(RollingTracker.class) != null && hero.belongings.weapon instanceof Gun
				&& BulletItem.count(hero) > 1 && !((Gun) hero.belongings.weapon).isAllLoaded()){
			BulletItem.spend(hero, 1);
			((Gun) hero.belongings.weapon).manualReload();
			hero.buff(RollingTracker.class).detach();
		}
		if (hero.hasTalent(Talent.QUICK_RELOAD)
				&& hero.belongings.weapon instanceof Gun
				&& Random.Float() < 0.03f * hero.pointsInTalent(Talent.QUICK_RELOAD)
				&& BulletItem.count(hero) > 1
				&& !((Gun) hero.belongings.weapon).isAllLoaded()){
			BulletItem.spend(hero, 1);
			((Gun) hero.belongings.weapon).manualReload();
		}
		if (hero.hasTalent(Talent.MIND_VISION) && Random.Float() < 0.01f * hero.pointsInTalent(Talent.MIND_VISION)){
			Buff.affect(hero, MindVision.class, 1f);
		}
		if (hero.subClass == HeroSubClass.GUNSLINGER){
			Buff.affect(hero, JustMoved.class);
		}
	}

	@Override
	public void onSpend(Hero hero, float time){
		JustMoved moved = hero.buff(JustMoved.class);
		if (moved != null) moved.detach();
	}

	@Override
	public boolean keepsGrass(Hero hero){
		return hero.subClass == HeroSubClass.SPECIALIST;
	}

	//"camouflage": stepping into high grass gives a little invisibility
	@Override
	public void onGrassTrampled(Hero hero){
		if (hero.hasTalent(Talent.CAMOUFLAGE)){
			Buff.prolong(hero, Invisibility.class, 1 + hero.pointsInTalent(Talent.CAMOUFLAGE));
			Sample.INSTANCE.play(Assets.Sounds.MELD);
		}
	}

	//"soul bullet": a kill by the hero, his wands or his allies gives infinite bullets
	@Override
	public void onMobDie(Hero hero, Mob mob, Object cause){
		if (mob.alignment != Char.Alignment.ALLY && (cause == hero || cause instanceof Wand || cause instanceof DirectableAlly)
				&& hero.hasTalent(Talent.SOUL_BULLET)){
			Buff.affect(hero, InfiniteBullet.class, hero.pointsInTalent(Talent.SOUL_BULLET));
		}
	}

	@Override
	public void itemActions(Hero hero, Item item, ArrayList<String> actions){
		if (GunnerWorkshop.canScrap(hero, item)){
			actions.add(GunnerWorkshop.AC_SCRAP);
		}
		if (item instanceof LiquidMetal && GunnerWorkshop.isGunner(hero)){
			actions.add(GunnerWorkshop.AC_MAKE);
		}
	}

	@Override
	public void itemExecute(Hero hero, Item item, String action){
		if (action.equals(GunnerWorkshop.AC_SCRAP) && GunnerWorkshop.canScrap(hero, item)){
			GunnerWorkshop.askScrap(hero, item);
		} else if (action.equals(GunnerWorkshop.AC_MAKE) && item instanceof LiquidMetal && GunnerWorkshop.isGunner(hero)){
			GunnerWorkshop.askMake(hero, (LiquidMetal) item);
		}
	}
}

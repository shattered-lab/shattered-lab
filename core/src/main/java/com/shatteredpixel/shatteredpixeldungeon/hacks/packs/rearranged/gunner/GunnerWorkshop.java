/*
 * Shattered Lab, content pack "Re-ARranged: Gunner".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Gunner's workshop: he can SCRAP any melee weapon (but the pickaxe) or armor he isn't wearing into
 * liquid metal and 1-2 energy crystals, and MAKE a random gun from liquid metal. The actions come in through
 * the item action hooks (GunnerClass.itemActions and itemExecute); the fork had them in MeleeWeapon, Armor
 * and LiquidMetal.
 *
 * Scrap: 5 x (tier + 1) x 2^level metal (level counted only when known, at most +3). Armor that is cursed or
 * unidentified gives half (the window shows the full amount, as in the fork).
 * Make: a regular gun costs 25 + 25 x (1 + depth/5) metal; a special one costs twice that, is never cursed,
 * comes one tier band higher and has a 33% chance of an extra upgrade (that may enchant it).
 * The fork drew random weapons from the generator until one was a gun. Guns are not in the generator here,
 * so the gun is drawn with the chances that loop gave: a tier by the game's tier chances of the floor band,
 * weighted by the guns' share of that tier's weapons in the fork, then any gun of that tier.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.AR_T1;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.AR_T2;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.AR_T3;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.AR_T4;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.AR_T5;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.FT_T5;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.GL_T3;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.GL_T5;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.Gun;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.HG_T2;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.HG_T5;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.LG_T5;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.MG_T3;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.MG_T5;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.RL_T4;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.RL_T5;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.SG_T3;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.SG_T5;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.SMG_T2;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.SMG_T4;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.SMG_T5;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.SR_T3;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.SR_T5;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class GunnerWorkshop {

	public static final String AC_SCRAP = "SCRAP";
	public static final String AC_MAKE  = "MAKE";

	//texts of the windows: the fork's keys, under the classes it had them in
	private static String scrapText(String key, Object... args){
		return Messages.get(MeleeWeapon.class, key, args);
	}

	private static String makeText(String key, Object... args){
		return Messages.get(LiquidMetal.class, key, args);
	}

	public static boolean isGunner(Hero hero){
		return hero != null && hero.heroClass == HeroClass.GUNNER;
	}

	//---------------- scrap ----------------

	public static boolean canScrap(Hero hero, Item item){
		if (!isGunner(hero) || item.isEquipped(hero)) return false;
		if (item instanceof MeleeWeapon) return !(item instanceof Pickaxe);
		return item instanceof Armor;
	}

	//metal the window offers
	public static int scrapAmount(Item item){
		int tier = item instanceof MeleeWeapon ? ((MeleeWeapon) item).tier : ((Armor) item).tier;
		int level = item.isIdentified() ? item.level() : 0;
		return Math.round(5 * (tier + 1) * (float) Math.pow(2, Math.min(3, level)));
	}

	//metal the hero gets
	public static int scrapYield(Item item){
		int amount = scrapAmount(item);
		if (item instanceof Armor && (item.cursed || !item.isIdentified())){
			amount /= 2;
		}
		return amount;
	}

	public static void askScrap(final Hero hero, final Item item){
		final int amount = scrapAmount(item);
		Game.runOnRenderThread(() -> GameScene.show(
				new WndOptions(new ItemSprite(item),
						scrapText("scrap_title"),
						scrapText("scrap_desc", amount),
						scrapText("scrap_yes"),
						scrapText("scrap_no")) {

					private float elapsed = 0f;

					@Override
					public synchronized void update(){
						super.update();
						elapsed += Game.elapsed;
					}

					@Override
					public void hide(){
						if (elapsed > 0.2f){
							super.hide();
						}
					}

					@Override
					protected void onSelect(int index){
						if (index == 0 && elapsed > 0.2f){
							scrap(hero, item);
						}
					}
				}));
	}

	public static void scrap(Hero hero, Item item){
		int amount = scrapYield(item);

		LiquidMetal metal = new LiquidMetal();
		metal.quantity(amount);
		if (!metal.doPickUp(hero)){
			Dungeon.level.drop(metal, hero.pos).sprite.drop();
		}

		EnergyCrystal crystal = new EnergyCrystal();
		crystal.quantity(Random.IntRange(1, 2));
		crystal.doPickUp(hero);

		item.detach(hero.belongings.backpack);

		hero.sprite.operate(hero.pos);
		GLog.p(scrapText("scrap", amount));
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);

		Item.updateQuickslot();
	}

	//---------------- make ----------------

	public static int makeCost(){
		return 25 + 25 * (1 + Dungeon.depth / 5);
	}

	public static void askMake(final Hero hero, final LiquidMetal metal){
		Game.runOnRenderThread(() -> GameScene.show(
				new WndOptions(new ItemSprite(metal),
						makeText("make_title"),
						makeText("make_desc", metal.quantity(), makeCost()),
						makeText("make_no_boost"),
						makeText("make_boost"),
						makeText("make_cancel")) {

					private float elapsed = 0f;

					@Override
					public synchronized void update(){
						super.update();
						elapsed += Game.elapsed;
					}

					@Override
					public void hide(){
						if (elapsed > 0.2f){
							super.hide();
						}
					}

					@Override
					protected void onSelect(int index){
						if (elapsed > 0.2f && index < 2){
							make(hero, metal, index == 1);
						}
					}

					@Override
					protected boolean hasInfo(int index){
						return index < 2;
					}

					@Override
					protected void onInfo(int index){
						GameScene.show(new WndTitledMessage(
								Icons.get(Icons.INFO),
								Messages.titleCase(makeText("make_info_title_" + (index + 1))),
								makeText("make_info_desc_" + (index + 1))));
					}

					@Override
					protected boolean enabled(int index){
						switch (index){
							case 0:
								return metal.quantity() >= makeCost();
							case 1:
								return metal.quantity() >= makeCost() * 2;
							default:
								return true;
						}
					}
				}));
	}

	//makes a gun from the metal: false if there is not enough
	public static boolean make(Hero hero, LiquidMetal metal, boolean special){
		int cost = makeCost() * (special ? 2 : 1);
		if (metal.quantity() < cost) return false;

		Gun gun;
		if (special){
			do {
				gun = randomGun(Dungeon.depth / 5 + 1);
			} while (gun.cursed);
			gun.cursedKnown = true;
			if (Random.Float() < 0.33f){
				gun.upgrade(true);
			}
		} else {
			gun = randomGun(Dungeon.depth / 5);
		}

		if (gun.doPickUp(hero)){
			hero.spend(-1); //making it takes no time for the pickup
		} else {
			Dungeon.level.drop(gun, hero.pos).sprite.drop();
		}
		hero.busy();

		metal.quantity(metal.quantity() - cost);
		if (metal.quantity() <= 0){
			metal.detach(hero.belongings.backpack);
		}
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		CellEmitter.center(hero.pos).burst(Speck.factory(Speck.STAR), 7);
		Item.updateQuickslot();
		return true;
	}

	//the fork's weapon tier chances by floor band (Generator.floorSetTierProbs, with its sixth band)
	private static final float[][] TIER_CHANCES = {
			{0, 75, 20,  4,  1},
			{0, 25, 50, 20,  5},
			{0,  0, 40, 50, 10},
			{0,  0, 20, 40, 40},
			{0,  0,  0, 20, 80},
			{0,  0,  0,  0, 100}
	};

	//the guns' share of the fork's weapon weights in each tier (its WEP_T1..WEP_T5 default chances)
	private static final float[] GUN_SHARE = {2 / 18f, 3 / 25f, 5 / 23f, 3 / 21f, 10 / 30f};

	@SuppressWarnings("unchecked")
	private static final Class<? extends Gun>[][] GUNS = new Class[][]{
			{AR_T1.class},
			{AR_T2.class, HG_T2.class, SMG_T2.class},
			{AR_T3.class, MG_T3.class, SG_T3.class, SR_T3.class, GL_T3.class},
			{AR_T4.class, SMG_T4.class, RL_T4.class},
			{AR_T5.class, HG_T5.class, SMG_T5.class, MG_T5.class, SG_T5.class, SR_T5.class, GL_T5.class,
					RL_T5.class, FT_T5.class, LG_T5.class}
	};

	//a random gun of the floor band, rolled as a weapon drop (level, curse, enchantment)
	public static Gun randomGun(int floorSet){
		floorSet = (int) GameMath.gate(0, floorSet, TIER_CHANCES.length - 1);
		float[] chances = new float[5];
		for (int t = 0; t < 5; t++){
			chances[t] = TIER_CHANCES[floorSet][t] * GUN_SHARE[t];
		}
		int tier = Random.chances(chances);
		Gun gun = Reflection.newInstance(Random.element(GUNS[tier]));
		gun.random();
		return gun;
	}

	//guns of a tier (1-5), for tests
	public static ArrayList<Class<? extends Gun>> gunsOfTier(int tier){
		ArrayList<Class<? extends Gun>> out = new ArrayList<>();
		for (Class<? extends Gun> c : GUNS[tier - 1]) out.add(c);
		return out;
	}
}

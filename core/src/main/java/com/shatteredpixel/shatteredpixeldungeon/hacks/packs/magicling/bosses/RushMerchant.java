// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.watabou.noosa.particles.PixelParticle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items.LightFood;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Firebomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.FrostBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MeatPie;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShopkeeperSprite;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Collection;

//Fork: actors/mobs/npcs/NullDiedTO.java (Boss Rush coupon merchant, 24-slot stock).
//Uses the fork's ShopkKingSprite art (sprites/packs/magicling_bosses/rush_merchant.png).
public class RushMerchant extends NPC {

	public static final int SLOTS = 24;

	//Fork ShopkKingSprite: a golden hooded merchant, four idle frames, a coin flipping now and then
	public static class MerchantSprite extends MobSprite {

		private PixelParticle coin;

		public MerchantSprite() {
			super();
			texture("sprites/packs/magicling_bosses/rush_merchant.png");
			TextureFilm film = new TextureFilm(texture, 16, 16);
			idle = new Animation(10, true);
			idle.frames(film, 0, 0, 1, 1, 2, 2, 3, 3, 0, 0);
			die = new Animation(20, false);
			die.frames(film, 0);
			run = idle.clone();
			attack = idle.clone();
			idle();
		}

		@Override
		public void onComplete(Animation anim) {
			super.onComplete(anim);
			if (visible && anim == idle && parent != null) {
				if (coin == null) {
					coin = new PixelParticle();
					parent.add(coin);
				}
				coin.reset(x + (flipHorizontal ? 0 : 13), y + 7, 0x00ffff, 1, 0.5f);
				coin.speed.y = -10;
				coin.acc.y = +110;
			}
		}

		@Override
		public void link(Char ch) {
			super.link(ch);
			//the fork wraps it in its rose shield visual; the vanilla shield shows the same thing
			add(State.SHIELDED);
		}
	}

	{
		spriteClass = MerchantSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	public Item[] stock = new Item[SLOTS];
	public int reloadCount = 0;

	//The stock is rolled once, when a supply floor places the merchant (RushSupplyLevel), and saved with it.
	//Creating the merchant, also while a save loads, draws no Random.

	public void ensureStock() {
		boolean missing = false;
		for (int i = 0; i < SLOTS; i++) {
			if (stock[i] == null) {
				missing = true;
				break;
			}
		}
		if (missing) reloadShop();
	}

	//Fork NullDiedTO.ReloadShop() 24-slot layout (slot 12 WEP_T6 -> WEP_T5, slot 25 DistressSignalNesting cut)
	public void reloadShop() {
		stock[0]  = nonNull(Generator.random(Generator.Category.SCROLL), new ScrollOfIdentify());
		stock[1]  = nonNull(Generator.random(Generator.Category.STONE), new ScrollOfIdentify());
		stock[2]  = nonNull(Generator.random(Generator.Category.WAND), new PotionOfLiquidFlame());
		stock[3]  = nonNull(Generator.random(Generator.Category.ARTIFACT), Generator.random(Generator.Category.RING));
		stock[4]  = nonNull(Generator.random(Generator.Category.RING), new PotionOfHaste());
		stock[5]  = nonNull(Generator.random(Generator.Category.ARMOR), new PotionOfFrost());
		stock[6]  = nonNull(Generator.random(Generator.Category.WEP_T1), new PotionOfFrost());
		stock[7]  = nonNull(Generator.random(Generator.Category.WEP_T2), new PotionOfFrost());
		stock[8]  = nonNull(Generator.random(Generator.Category.WEP_T3), new PotionOfFrost());
		stock[9]  = nonNull(Generator.random(Generator.Category.WEP_T4), new PotionOfFrost());
		stock[10] = nonNull(Generator.random(Generator.Category.WEP_T5), new PotionOfFrost());
		stock[11] = nonNull(Generator.random(Generator.Category.WEP_T5), new PotionOfFrost());
		stock[12] = new PotionOfFrost().quantity(1).identify();
		stock[13] = new PotionOfLiquidFlame().quantity(1).identify();
		stock[14] = new MeatPie();
		stock[15] = new LightFood();
		stock[16] = new ScrollOfIdentify();
		stock[17] = new PotionOfLiquidFlame();
		stock[18] = new PotionOfHaste();
		stock[19] = new ScrollOfRemoveCurse();
		stock[20] = new Pasty().quantity(1).identify();
		stock[21] = new ScrollOfRemoveCurse().quantity(1).identify();
		stock[22] = new Firebomb().quantity(1);
		stock[23] = new FrostBomb().quantity(1);
	}

	private static Item nonNull(Item item, Item fallback) {
		return item != null ? item : fallback;
	}

	@Override
	protected boolean act() {
		if (sprite != null && Dungeon.hero() != null) {
			sprite.turnTo(pos, Dungeon.hero().pos);
		}
		spend(TICK);
		return true;
	}

	@Override
	public int defenseSkill(Char enemy) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage(int dmg, Object src) {
		//invulnerable NPC
	}

	@Override
	public boolean add(Buff buff) {
		if (buff instanceof AscensionChallenge) {
			return false;
		}
		return super.add(buff);
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact(Char c) {
		if (!Party.isHero(c)) return true;
		if (sprite != null) sprite.turnTo(pos, Dungeon.hero().pos);
		ensureStock();
		Game.runOnRenderThread(() -> GameScene.show(new WndRushShop(RushMerchant.this)));
		return true;
	}

	@Override
	public String name() {
		return Messages.get(this, "name");
	}

	@Override
	public String description() {
		return Messages.get(this, "desc");
	}

	private static final String RELOAD_COUNT = "reload_count";
	private static final String STOCK = "stock";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(RELOAD_COUNT, reloadCount);
		ArrayList<Item> list = new ArrayList<>();
		for (int i = 0; i < SLOTS; i++) {
			if (stock[i] != null) list.add(stock[i]);
		}
		bundle.put(STOCK, list);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		reloadCount = bundle.getInt(RELOAD_COUNT);
		Collection<Bundlable> loaded = bundle.getCollection(STOCK);
		if (loaded != null && loaded.size() == SLOTS) {
			int idx = 0;
			for (Bundlable b : loaded) {
				stock[idx++] = (Item) b;
			}
		}
	}
}

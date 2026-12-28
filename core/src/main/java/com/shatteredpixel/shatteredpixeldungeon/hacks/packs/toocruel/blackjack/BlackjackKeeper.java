// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's BlackjackKeeper (tcpd/actors/mobs/npcs/BlackjackKeeper.kt), "the entertainer": stands on every floor
// with the floor's items (Blackjack) and some more, and takes the hero to his shop (BlackjackShopLevel), where
// they are sold for tokens. He leaves the floor once the hero comes back from the shop.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

public class BlackjackKeeper extends NPC {

	{
		spriteClass = BlackjackKeeperSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	public ArrayList<Item> heldItems = new ArrayList<>();
	private boolean seenHero = false;

	@Override
	protected boolean act(){
		if (sprite != null) sprite.turnTo(pos, Dungeon.hero().pos);
		throwItems();
		if (!seenHero && Dungeon.level.heroFOV[pos]){
			if (!(Dungeon.level instanceof BlackjackShopLevel)){
				yell(Messages.get(this, "greeting", Messages.titleCase(Dungeon.hero().name())));
			}
			seenHero = true;
		}
		spend(TICK);
		return super.act();
	}

	public void sayWelcome(){
		yell(Messages.get(this, "welcome"));
	}

	@Override
	public int defenseSkill(Char enemy){
		return INFINITE_EVASION;
	}

	@Override
	public void damage(int dmg, Object src){
		//nothing hurts him
	}

	@Override
	public boolean add(Buff buff){
		return false;
	}

	//leaves the floor (after the hero visited the shop); stays in the shop itself
	public void flee(){
		if (Dungeon.level instanceof BlackjackShopLevel) return;
		yell(Messages.get(this, "goodbye"));
		destroy();
		if (sprite != null){
			sprite.killAndErase();
			if (GameScene.emitter() != null) CellEmitter.get(pos).burst(ElmoParticle.FACTORY, 6);
		}
	}

	@Override
	public boolean reset(){
		return true;
	}

	//2 to 5 more items (2 more if the floor gave him few), worth something and not money
	public void generateExtraLoot(){
		int amount = Random.NormalIntRange(2, 5);
		if (heldItems.size() < 5) amount += 2;
		int attempts = 30;
		while (amount > 0 && attempts-- > 0){
			Item item = Generator.randomUsingDefaults();
			if (item == null || item.value() == 0 || BlackjackToken.isCurrency(item)) continue;
			heldItems.add(item);
			amount--;
		}
	}

	@Override
	public boolean interact(Char c){
		if (!Party.isHero(c)) return true;
		if (Dungeon.level.locked){
			yell(Messages.get(this, "locked"));
			return true;
		}
		if (Dungeon.level instanceof BlackjackShopLevel){
			final BlackjackShopLevel shop = (BlackjackShopLevel) Dungeon.level;
			Game.runOnRenderThread(() -> GameScene.show(new WndOptions(new BlackjackKeeperSprite(),
					Messages.get(BlackjackKeeper.this, "exit_shop"),
					Messages.get(BlackjackKeeper.this, "exit_shop_warn"),
					Messages.get(BlackjackKeeper.this, "exit_shop_confirm"),
					Messages.get(BlackjackKeeper.this, "exit_shop_stay")){
				@Override
				protected void onSelect(int index){
					if (index == 0) leaveShop(shop);
				}
			}));
		} else {
			Game.runOnRenderThread(() -> GameScene.show(new WndOptions(new BlackjackKeeperSprite(),
					Messages.get(BlackjackKeeper.this, "enter_shop"),
					Messages.get(BlackjackKeeper.this, "enter_shop_desc"),
					Messages.get(BlackjackKeeper.this, "enter_shop_confirm"),
					Messages.get(BlackjackKeeper.this, "enter_shop_stay")){
				@Override
				protected void onSelect(int index){
					if (index == 0) enterShop();
				}
			}));
		}
		return true;
	}

	//the window's "Enter shop"
	public void enterShop(){
		Buff.affect(Party.keeper(), BlackjackTracker.class).enterShop();
		BlackjackShopLevel.enter(heldItems);
	}

	//the window's "Leave shop"
	public static void leaveShop(BlackjackShopLevel shop){
		Buff.affect(Party.keeper(), BlackjackTracker.class).leaveShop();
		shop.exitShop();
	}

	//the keeper comes to the hero (after a boss): to the one on the floor, or a new one at pos
	public static void appear(int pos, Collection<Item> items){
		if (Dungeon.level instanceof BlackjackShopLevel) return;
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof BlackjackKeeper){
				((BlackjackKeeper) m).heldItems.addAll(items);
				return;
			}
		}
		BlackjackKeeper k = new BlackjackKeeper();
		k.pos = pos;
		k.heldItems.addAll(items);
		GameScene.add(k);
		if (GameScene.emitter() != null) CellEmitter.get(pos).burst(ElmoParticle.FACTORY, 6);
	}

	private static final String HELD_ITEMS = "held_items";
	private static final String SEEN_HERO = "seen_hero";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(HELD_ITEMS, heldItems);
		bundle.put(SEEN_HERO, seenHero);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		heldItems = new ArrayList<>();
		for (Object o : bundle.getCollection(HELD_ITEMS)) if (o != null) heldItems.add((Item) o);
		seenHero = bundle.getBoolean(SEEN_HERO);
	}
}

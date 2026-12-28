/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the pet tab of windows/WndHero.java (PetTab, feed, checkFood), opened from the whistle.
 *
 * Feed: one food item the pet eats, given while it stands next to the hero, heals it fully and readies its
 * special for the next turn (cooldown 1). Call: the pet comes back to the hero, fighting nothing on the way.
 * Stay: it keeps its place until Release. The fork showed level^3 as the experience to the next level,
 * which levels at 2 x level^2; this window shows the real 2 x level^2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;

public class WndPet extends Window {

	private static final int WIDTH = 120;
	private static final float GAP = 2;

	private float pos;

	public WndPet(){
		super();
		final PET pet = PET.current();

		IconTitle title = new IconTitle();
		if (pet != null){
			title.icon(pet.sprite());
			title.label(Messages.titleCase(Messages.get(WndPet.class, "title", pet.level, pet.name())));
		} else {
			title.icon(new ItemSprite(PetSheet.WHISTLE));
			title.label(Messages.titleCase(Messages.get(WndPet.class, "title_none")));
		}
		title.setRect(0, 0, WIDTH, 0);
		add(title);
		pos = title.bottom() + GAP;

		if (pet == null){
			SproutedState s = SproutedState.peek();
			RenderedTextBlock text = PixelScene.renderTextBlock(
					Messages.get(WndPet.class, s != null && s.hasPet ? "lost" : "none"), 6);
			text.maxWidth(WIDTH);
			text.setPos(0, pos);
			add(text);
			pos = text.bottom() + GAP * 2;
			statSlot(Messages.get(WndPet.class, "pets_lost"), Integer.toString(s == null ? 0 : s.petsLost));
			resize(WIDTH, (int) pos);
			return;
		}

		RedButton feed = new RedButton(Messages.get(WndPet.class, "feed")){
			@Override
			protected void onClick() {
				hide();
				GameScene.selectItem(new WndBag.ItemSelector() {
					@Override
					public String textPrompt() {
						return Messages.get(WndPet.class, "feed_prompt");
					}

					@Override
					public boolean itemSelectable(Item item) {
						return PetFood.any(item);
					}

					@Override
					public void onSelect(Item item) {
						if (item != null) feed(pet, item);
					}
				});
			}
		};
		RedButton call = new RedButton(Messages.get(WndPet.class, "call")){
			@Override
			protected void onClick() {
				hide();
				pet.call();
			}
		};
		RedButton stay = new RedButton(Messages.get(WndPet.class, pet.staying() ? "release" : "stay")){
			@Override
			protected void onClick() {
				hide();
				if (pet.staying()) pet.followHero();
				else pet.stay();
			}
		};
		float bw = (WIDTH - 2) / 3f;
		feed.setRect(0, pos, bw, 16);
		call.setRect(feed.right() + 1, pos, bw, 16);
		stay.setRect(call.right() + 1, pos, bw, 16);
		add(feed);
		add(call);
		add(stay);
		pos = feed.bottom() + GAP * 2;

		statSlot(Messages.get(WndPet.class, "attack"), Integer.toString(pet.attackSkill(null)));
		statSlot(Messages.get(WndPet.class, "health"), pet.HP + "/" + pet.HT);
		statSlot(Messages.get(WndPet.class, "kills"), Integer.toString(pet.kills));
		statSlot(Messages.get(WndPet.class, "exp"), pet.level < PET.MAX_LEVEL
				? pet.experience + "/" + pet.expToLevel() : Messages.get(WndPet.class, "max"));
		if (pet.hasSpecial()){
			statSlot(Messages.get(pet, "stat_name"), pet.cooldown == 0
					? Messages.get(pet, "stat_ready") : Messages.get(WndPet.class, "turns", pet.cooldown));
		}
		SproutedState s = SproutedState.peek();
		statSlot(Messages.get(WndPet.class, "pets_lost"), Integer.toString(s == null ? 0 : s.petsLost));

		resize(WIDTH, (int) pos);
	}

	private void statSlot(String label, String value){
		RenderedTextBlock l = PixelScene.renderTextBlock(label, 8);
		l.setPos(0, pos);
		add(l);
		RenderedTextBlock v = PixelScene.renderTextBlock(value, 8);
		v.setPos(WIDTH * 0.6f, pos);
		PixelScene.align(v);
		add(v);
		pos += Math.max(l.height(), v.height()) + GAP;
	}

	//fork WndHero.feed: next to the hero, its own food; full health and the special ready next turn
	public static boolean feed(PET pet, Item item){
		if (pet == null || !pet.isAlive() || !Dungeon.level.mobs.contains(pet)) return false;
		if (!Dungeon.level.adjacent(pet.pos, Dungeon.hero().pos)){
			GLog.n(Messages.get(WndPet.class, "too_far"));
			return false;
		}
		if (!pet.eats(item)){
			GLog.n(Messages.get(WndPet.class, "rejects", item.name()));
			return false;
		}
		int effect = pet.HT - pet.HP;
		if (effect > 0){
			pet.HP = pet.HT;
			if (pet.sprite != null){
				pet.sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
				pet.sprite.showStatus(CharSprite.POSITIVE, "%+dHP", effect);
			}
		}
		pet.cooldown = 1;
		String name = item.name();
		item.detach(Dungeon.hero().belongings.backpack);
		GLog.n(Messages.get(WndPet.class, "eats", name));
		pet.remember();
		return true;
	}
}

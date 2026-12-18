// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Fork: items/KingGold.java (Time and Space Gold Ticket / rushgold coupon).
//The fork's BOSSRUSH_GOLD sprite, cell 9 of the pack sheet.
public class KingGold extends Item {

	{
		image = MagicLingBosses.SHEET.base + 9;
		stackable = true;
	}

	public KingGold() {
		this(1);
	}

	public KingGold(int value) {
		this.quantity = value;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		return new ArrayList<>();
	}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
		BossRush.rushGold += quantity;

		GameScene.pickUp(this, pos);
		hero.spendAndNext(pickupDelay());
		if (hero.sprite != null) {
			hero.sprite.showStatus(CharSprite.WARNING, Messages.get(this, "ling", quantity));
		}
		Sample.INSTANCE.play(Assets.Sounds.GOLD, 1, 1, Random.Float(0.9f, 1.1f));
		updateQuickslot();
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
